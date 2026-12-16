package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

data class SpecialCodeStats(
    val codeEntity: SpecialReferralCodeEntity,
    val totalRegistrations: Int,
    val verifiedReferrals: Int,
    val pendingReferrals: Int,
    val eligibleRewardPoints: Int,
    val history: List<ReferralEntity>
)

class SocialBoostRepository(
    private val db: AppDatabase,
    private val dao: SocialBoostDao,
    private val sessionManager: SessionManager
) {
    val loggedInUid: Flow<String?> = sessionManager.loggedInUid
    val notificationsEnabled: Flow<Boolean> = sessionManager.notificationsEnabled
    val emailAlertsEnabled: Flow<Boolean> = sessionManager.emailAlertsEnabled

    fun observeUser(uid: String): Flow<UserEntity?> = dao.observeUser(uid)
    fun observeAllUsers(): Flow<List<UserEntity>> = dao.observeAllUsers()
    fun observeAdminCount(): Flow<Int> = dao.observeAdminCount()
    fun observeWallet(uid: String): Flow<WalletEntity?> = dao.observeWallet(uid)
    fun observeAllWallets(): Flow<List<WalletEntity>> = dao.observeAllWallets()
    fun observeTransactions(uid: String): Flow<List<TransactionEntity>> = dao.observeTransactions(uid)
    fun observeAllTransactions(): Flow<List<TransactionEntity>> = dao.observeAllTransactions()
    fun observeReferralsByReferrer(uid: String): Flow<List<ReferralEntity>> = dao.observeReferralsByReferrer(uid)
    fun observeAllReferrals(): Flow<List<ReferralEntity>> = dao.observeAllReferrals()
    fun observeMarketplaceCampaigns(): Flow<List<CampaignEntity>> = dao.observeMarketplaceCampaigns()
    fun observeMyCampaigns(uid: String): Flow<List<CampaignEntity>> = dao.observeMyCampaigns(uid)
    fun observeAllCampaigns(): Flow<List<CampaignEntity>> = dao.observeAllCampaigns()
    fun observeCampaignById(id: String): Flow<CampaignEntity?> = dao.observeCampaignById(id)
    fun observeParticipantsForCampaign(campaignId: String): Flow<List<CampaignParticipantEntity>> =
        dao.observeParticipantsForCampaign(campaignId)
    fun observeAllParticipants(): Flow<List<CampaignParticipantEntity>> = dao.observeAllParticipants()
    fun observeNotifications(uid: String): Flow<List<NotificationEntity>> = dao.observeNotifications(uid)
    fun observeUnreadNotificationCount(uid: String): Flow<Int> = dao.observeUnreadNotificationCount(uid)
    fun observeRewardRules(): Flow<List<RewardRuleEntity>> = dao.observeRewardRules()
    fun observeAllReports(): Flow<List<ReportEntity>> = dao.observeAllReports()
    fun observeSocialAccounts(uid: String): Flow<List<SocialAccountEntity>> = dao.observeSocialAccounts(uid)
    fun observePlatformIntegrations(): Flow<List<PlatformIntegrationEntity>> = dao.observePlatformIntegrations()
    fun observeAppSettings(): Flow<List<AppSettingsEntity>> = dao.observeAppSettings()

    fun observeSpecialCodeStats(): Flow<List<SpecialCodeStats>> =
        combine(dao.observeSpecialCodes(), dao.observeAllReferrals()) { codes, referrals ->
            codes.map { codeEntity ->
                val history = referrals.filter { it.referrerCode.equals(codeEntity.code, ignoreCase = true) }
                val verified = history.count { it.status == ReferralStatus.VERIFIED.name }
                val pending = history.count { it.status == ReferralStatus.PENDING.name }
                val points = history
                    .filter { it.status == ReferralStatus.VERIFIED.name }
                    .sumOf { it.rewardPoints }
                SpecialCodeStats(
                    codeEntity = codeEntity,
                    totalRegistrations = history.size,
                    verifiedReferrals = verified,
                    pendingReferrals = pending,
                    eligibleRewardPoints = points,
                    history = history
                )
            }
        }

    suspend fun ensureSeeded() {
        AppDatabase.seedInitialConfiguration(dao)
    }

    suspend fun registerUser(
        fullName: String,
        email: String,
        password: String,
        referralCodeInput: String
    ): Result<UserEntity> = runCatching {
        ensureSeeded()
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanRefCode = referralCodeInput.trim().uppercase()

        require(cleanName.length in 2..60) { "Full name must be between 2 and 60 characters." }
        require(SecurityUtils.isValidEmail(cleanEmail)) { "Please enter a valid email address." }
        require(password.length >= 8) { "Password must be at least 8 characters." }
        require(dao.getUserByEmail(cleanEmail) == null) { "An account with this email already exists." }

        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(password, salt)
        val uid = SecurityUtils.generateId("usr")
        val verificationCode = SecurityUtils.generateVerificationCode()

        var personalCode = SecurityUtils.generatePersonalReferralCode(cleanName)
        while (dao.getUserByReferralCode(personalCode) != null || dao.getSpecialCode(personalCode) != null) {
            personalCode = SecurityUtils.generatePersonalReferralCode(cleanName)
        }

        // Validate optional referral code (cannot self-refer, must exist & be active)
        var matchedSpecial: SpecialReferralCodeEntity? = null
        var matchedReferrer: UserEntity? = null
        if (cleanRefCode.isNotEmpty()) {
            require(cleanRefCode != personalCode) { "Self-referral is not allowed." }
            matchedSpecial = dao.getSpecialCode(cleanRefCode)
            if (matchedSpecial != null) {
                require(matchedSpecial.isActive) { "This special team code is currently paused." }
            } else {
                matchedReferrer = dao.getUserByReferralCode(cleanRefCode)
                    ?: throw IllegalArgumentException("Referral code '$cleanRefCode' was not found.")
                require(!matchedReferrer.email.equals(cleanEmail, ignoreCase = true)) {
                    "Self-referral with the same email is not allowed."
                }
                require(matchedReferrer.accountStatus == AccountStatus.ACTIVE.name) {
                    "Referrer account is currently suspended."
                }
            }
            require(dao.countReferralsByEmail(cleanEmail) == 0) {
                "Duplicate referral claim blocked for this email."
            }
        }

        val now = System.currentTimeMillis()
        val newUser = UserEntity(
            uid = uid,
            fullName = cleanName,
            email = cleanEmail,
            passwordHash = hash,
            passwordSalt = salt,
            emailVerified = false,
            verificationCode = verificationCode,
            referralCode = personalCode,
            referredByCode = cleanRefCode,
            accountStatus = AccountStatus.ACTIVE.name,
            role = UserRole.CREATOR.name,
            createdAt = now,
            updatedAt = now
        )

        db.withTransaction {
            dao.insertUser(newUser)
            dao.upsertWallet(WalletEntity(userId = uid, updatedAt = now))

            if (cleanRefCode.isNotEmpty()) {
                val rulePoints = dao.getRewardRule("VERIFIED_REFERRAL_BONUS")?.takeIf { it.isEnabled }?.pointsValue ?: 10
                val specialPoints = matchedSpecial?.bonusPoints ?: rulePoints
                val referral = ReferralEntity(
                    id = SecurityUtils.generateId("ref"),
                    referrerUid = matchedReferrer?.uid ?: "TEAM_${cleanRefCode}",
                    referrerCode = cleanRefCode,
                    referredUid = uid,
                    referredName = cleanName,
                    referredEmail = cleanEmail,
                    status = ReferralStatus.PENDING.name,
                    rewardPoints = if (matchedSpecial != null) specialPoints else rulePoints,
                    isSpecialTeamCode = matchedSpecial != null,
                    deviceTag = "android_${uid.takeLast(6)}",
                    createdAt = now
                )
                dao.insertReferral(referral)

                if (matchedReferrer != null) {
                    val refWallet = dao.getWallet(matchedReferrer.uid) ?: WalletEntity(matchedReferrer.uid)
                    dao.upsertWallet(
                        refWallet.copy(
                            pendingPoints = refWallet.pendingPoints + rulePoints,
                            updatedAt = now
                        )
                    )
                    dao.insertNotification(
                        NotificationEntity(
                            id = SecurityUtils.generateId("ntf"),
                            userId = matchedReferrer.uid,
                            category = "REFERRAL",
                            title = "New Pending Referral",
                            message = "$cleanName joined with your code $cleanRefCode. $rulePoints pts unlock upon email verification.",
                            createdAt = now
                        )
                    )
                }
            }

            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = uid,
                    category = "REGISTRATION",
                    title = "Welcome to Sawan Social Boost!",
                    message = "Your personal code is $personalCode. Verify your email using code $verificationCode to unlock full rewards.",
                    createdAt = now
                )
            )
        }

        sessionManager.saveSession(uid)
        newUser
    }

    suspend fun login(email: String, password: String): Result<UserEntity> = runCatching {
        ensureSeeded()
        val cleanEmail = email.trim().lowercase()
        require(SecurityUtils.isValidEmail(cleanEmail)) { "Enter a valid email address." }
        require(password.isNotEmpty()) { "Enter your password." }

        val user = dao.getUserByEmail(cleanEmail)
            ?: throw IllegalArgumentException("No account found for $cleanEmail.")
        require(user.accountStatus == AccountStatus.ACTIVE.name) {
            "This account has been suspended by an administrator."
        }
        require(SecurityUtils.verifyPassword(password, user.passwordSalt, user.passwordHash)) {
            "Incorrect email or password."
        }
        sessionManager.saveSession(user.uid)
        user
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }

    suspend fun requestPasswordReset(email: String): Result<String> = runCatching {
        val cleanEmail = email.trim().lowercase()
        require(SecurityUtils.isValidEmail(cleanEmail)) { "Enter a valid email address." }
        val user = dao.getUserByEmail(cleanEmail)
            ?: throw IllegalArgumentException("No account registered with $cleanEmail.")
        val code = SecurityUtils.generateVerificationCode()
        val now = System.currentTimeMillis()
        db.withTransaction {
            dao.updateUser(user.copy(resetCode = code, updatedAt = now))
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = user.uid,
                    category = "SECURITY",
                    title = "Password Reset Code",
                    message = "Your 6-digit password reset code is $code.",
                    createdAt = now
                )
            )
        }
        code
    }

    suspend fun resetPasswordWithCode(email: String, code: String, newPassword: String): Result<Unit> = runCatching {
        val cleanEmail = email.trim().lowercase()
        require(newPassword.length >= 8) { "New password must be at least 8 characters." }
        val user = dao.getUserByEmail(cleanEmail)
            ?: throw IllegalArgumentException("Account not found.")
        require(user.resetCode.isNotBlank() && user.resetCode == code.trim()) {
            "Invalid or expired reset code."
        }
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(newPassword, salt)
        val now = System.currentTimeMillis()
        db.withTransaction {
            dao.updateUser(user.copy(passwordHash = hash, passwordSalt = salt, resetCode = "", updatedAt = now))
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = user.uid,
                    category = "SECURITY",
                    title = "Password Updated",
                    message = "Your account password was securely reset.",
                    createdAt = now
                )
            )
        }
    }

    suspend fun resendVerificationCode(uid: String): Result<String> = runCatching {
        val user = dao.getUserById(uid) ?: error("User not found.")
        val code = SecurityUtils.generateVerificationCode()
        val now = System.currentTimeMillis()
        db.withTransaction {
            dao.updateUser(user.copy(verificationCode = code, updatedAt = now))
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = uid,
                    category = "VERIFICATION",
                    title = "Email Verification Code",
                    message = "Use verification code $code to verify your email address.",
                    createdAt = now
                )
            )
        }
        code
    }

    suspend fun verifyEmail(uid: String, code: String): Result<Unit> = runCatching {
        val user = dao.getUserById(uid) ?: error("User not found.")
        require(!user.emailVerified) { "Email is already verified." }
        require(user.verificationCode.isNotBlank() && user.verificationCode == code.trim()) {
            "Verification code does not match. Check Notifications or tap Resend."
        }
        val now = System.currentTimeMillis()
        db.withTransaction {
            dao.updateUser(user.copy(emailVerified = true, verificationCode = "", updatedAt = now))
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = uid,
                    category = "VERIFICATION",
                    title = "Email Verified",
                    message = "Your account email is now verified.",
                    createdAt = now
                )
            )

            // Automatically verify pending referral and credit wallet securely inside transaction
            val pendingRef = dao.getReferralByReferredUid(uid)
            if (pendingRef != null && pendingRef.status == ReferralStatus.PENDING.name) {
                verifyReferralInternal(pendingRef, now)
            }
        }
    }

    private suspend fun verifyReferralInternal(referral: ReferralEntity, now: Long) {
        val refRulePoints = dao.getRewardRule("VERIFIED_REFERRAL_BONUS")?.takeIf { it.isEnabled }?.pointsValue ?: 10
        val teamRulePoints = dao.getRewardRule("SPECIAL_TEAM_WELCOME_BONUS")?.takeIf { it.isEnabled }?.pointsValue ?: 15

        if (referral.isSpecialTeamCode) {
            val special = dao.getSpecialCode(referral.referrerCode)
            val bonus = special?.bonusPoints ?: teamRulePoints
            dao.updateReferral(
                referral.copy(
                    status = ReferralStatus.VERIFIED.name,
                    rewardPoints = bonus,
                    verifiedAt = now
                )
            )
            // Credit welcome bonus to referred user for using an official special team code
            val userWallet = dao.getWallet(referral.referredUid) ?: WalletEntity(referral.referredUid)
            dao.upsertWallet(
                userWallet.copy(
                    totalPoints = userWallet.totalPoints + bonus,
                    availablePoints = userWallet.availablePoints + bonus,
                    earnedPoints = userWallet.earnedPoints + bonus,
                    updatedAt = now
                )
            )
            dao.insertTransaction(
                TransactionEntity(
                    id = SecurityUtils.generateId("tx"),
                    userId = referral.referredUid,
                    type = "REFERRAL_REWARD",
                    amount = bonus,
                    status = "COMPLETED",
                    referenceId = referral.id,
                    description = "Special Team Code ${referral.referrerCode} Verified Bonus",
                    createdAt = now
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = referral.referredUid,
                    category = "REWARD",
                    title = "+$bonus Points Credited!",
                    message = "Your ${referral.referrerCode} team referral was verified and credited to your wallet.",
                    createdAt = now
                )
            )
        } else {
            dao.updateReferral(
                referral.copy(
                    status = ReferralStatus.VERIFIED.name,
                    rewardPoints = refRulePoints,
                    verifiedAt = now
                )
            )
            val referrerWallet = dao.getWallet(referral.referrerUid) ?: WalletEntity(referral.referrerUid)
            val updatedPending = (referrerWallet.pendingPoints - referral.rewardPoints).coerceAtLeast(0)
            dao.upsertWallet(
                referrerWallet.copy(
                    totalPoints = referrerWallet.totalPoints + refRulePoints,
                    availablePoints = referrerWallet.availablePoints + refRulePoints,
                    pendingPoints = updatedPending,
                    earnedPoints = referrerWallet.earnedPoints + refRulePoints,
                    updatedAt = now
                )
            )
            dao.insertTransaction(
                TransactionEntity(
                    id = SecurityUtils.generateId("tx"),
                    userId = referral.referrerUid,
                    type = "REFERRAL_REWARD",
                    amount = refRulePoints,
                    status = "COMPLETED",
                    referenceId = referral.id,
                    description = "Verified referral: ${referral.referredName}",
                    createdAt = now
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = referral.referrerUid,
                    category = "REWARD",
                    title = "+$refRulePoints Referral Reward!",
                    message = "${referral.referredName} verified their email. $refRulePoints pts added to your available wallet.",
                    createdAt = now
                )
            )
        }
    }

    suspend fun updateProfile(uid: String, fullName: String, bio: String, profileImageUri: String?): Result<Unit> =
        runCatching {
            val cleanName = fullName.trim()
            val cleanBio = bio.trim()
            require(cleanName.length in 2..60) { "Full name must be 2-60 characters." }
            require(cleanBio.length <= 240) { "Bio must be under 240 characters." }
            val user = dao.getUserById(uid) ?: error("User not found.")
            dao.updateUser(
                user.copy(
                    fullName = cleanName,
                    bio = cleanBio,
                    profileImageUri = profileImageUri ?: user.profileImageUri,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

    suspend fun updateAnalyticsConsent(uid: String, consent: Boolean): Result<Unit> = runCatching {
        val user = dao.getUserById(uid) ?: error("User not found.")
        dao.updateUser(user.copy(analyticsConsent = consent, updatedAt = System.currentTimeMillis()))
    }

    suspend fun linkSocialAccount(uid: String, platform: SocialPlatform, handle: String, publicUrl: String): Result<Unit> =
        runCatching {
            val cleanHandle = handle.trim().removePrefix("@")
            require(cleanHandle.length in 2..50) { "Enter a valid public handle (2-50 chars)." }
            val urlError = SecurityUtils.validatePublicSocialUrl(platform, publicUrl)
            require(urlError == null) { urlError ?: "Invalid URL." }
            dao.insertSocialAccount(
                SocialAccountEntity(
                    id = SecurityUtils.generateId("soc"),
                    userId = uid,
                    platform = platform.name,
                    handle = "@$cleanHandle",
                    publicUrl = publicUrl.trim(),
                    isPublicVerified = true
                )
            )
        }

    suspend fun removeSocialAccount(uid: String, accountId: String): Result<Unit> = runCatching {
        dao.deleteSocialAccount(accountId, uid)
    }

    suspend fun createCampaign(
        ownerUid: String,
        title: String,
        platform: SocialPlatform,
        publicUrl: String,
        description: String,
        category: String,
        targetAudience: String,
        budgetPoints: Int,
        durationDays: Int,
        saveAsDraft: Boolean
    ): Result<CampaignEntity> = runCatching {
        val user = dao.getUserById(ownerUid) ?: error("User not found.")
        require(user.accountStatus == AccountStatus.ACTIVE.name) { "Suspended accounts cannot create campaigns." }
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        val cleanCat = category.trim()
        val cleanAud = targetAudience.trim()

        require(cleanTitle.length in 4..80) { "Campaign title must be 4-80 characters." }
        val urlErr = SecurityUtils.validatePublicSocialUrl(platform, publicUrl)
        require(urlErr == null) { urlErr ?: "Invalid public URL." }
        require(cleanDesc.length in 10..400) { "Description must be 10-400 characters." }
        require(cleanCat.isNotBlank()) { "Select a campaign category." }
        require(cleanAud.isNotBlank()) { "Specify a target audience." }
        require(budgetPoints >= 0) { "Budget cannot be negative." }
        require(durationDays in 1..90) { "Duration must be between 1 and 90 days." }

        val shareRule = dao.getRewardRule("CAMPAIGN_SHARE_REWARD")?.takeIf { it.isEnabled }?.pointsValue ?: 5
        val now = System.currentTimeMillis()
        val status = if (saveAsDraft) CampaignStatus.DRAFT.name else CampaignStatus.PENDING_REVIEW.name

        val campaign = CampaignEntity(
            id = SecurityUtils.generateId("cmp"),
            ownerUid = ownerUid,
            ownerName = user.fullName,
            title = cleanTitle,
            platform = platform.name,
            publicUrl = publicUrl.trim(),
            description = cleanDesc,
            category = cleanCat,
            targetAudience = cleanAud,
            budgetPoints = budgetPoints,
            durationDays = durationDays,
            status = status,
            rewardPerShare = shareRule,
            createdAt = now,
            updatedAt = now
        )

        db.withTransaction {
            if (!saveAsDraft && budgetPoints > 0) {
                val wallet = dao.getWallet(ownerUid) ?: WalletEntity(ownerUid)
                require(wallet.availablePoints >= budgetPoints) {
                    "Insufficient available points (${wallet.availablePoints} pts) for a $budgetPoints pt budget."
                }
                dao.upsertWallet(
                    wallet.copy(
                        availablePoints = wallet.availablePoints - budgetPoints,
                        totalPoints = wallet.totalPoints - budgetPoints,
                        redeemedPoints = wallet.redeemedPoints + budgetPoints,
                        updatedAt = now
                    )
                )
                dao.insertTransaction(
                    TransactionEntity(
                        id = SecurityUtils.generateId("tx"),
                        userId = ownerUid,
                        type = "CAMPAIGN_BUDGET_HOLD",
                        amount = -budgetPoints,
                        status = "COMPLETED",
                        referenceId = campaign.id,
                        description = "Campaign budget escrow: $cleanTitle",
                        createdAt = now
                    )
                )
            }
            dao.insertCampaign(campaign)
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = ownerUid,
                    category = "CAMPAIGN",
                    title = if (saveAsDraft) "Campaign Saved as Draft" else "Campaign Submitted for Review",
                    message = "\"$cleanTitle\" is now ${CampaignStatus.fromRaw(status).label}.",
                    createdAt = now
                )
            )
        }
        campaign
    }

    suspend fun submitDraftCampaign(ownerUid: String, campaignId: String): Result<Unit> = runCatching {
        val campaign = dao.getCampaignById(campaignId) ?: error("Campaign not found.")
        require(campaign.ownerUid == ownerUid) { "Only the owner can submit this campaign." }
        require(campaign.status == CampaignStatus.DRAFT.name) { "Only drafts can be submitted." }
        val now = System.currentTimeMillis()
        db.withTransaction {
            if (campaign.budgetPoints > 0) {
                val wallet = dao.getWallet(ownerUid) ?: WalletEntity(ownerUid)
                require(wallet.availablePoints >= campaign.budgetPoints) {
                    "Insufficient available points (${wallet.availablePoints} pts)."
                }
                dao.upsertWallet(
                    wallet.copy(
                        availablePoints = wallet.availablePoints - campaign.budgetPoints,
                        totalPoints = wallet.totalPoints - campaign.budgetPoints,
                        redeemedPoints = wallet.redeemedPoints + campaign.budgetPoints,
                        updatedAt = now
                    )
                )
                dao.insertTransaction(
                    TransactionEntity(
                        id = SecurityUtils.generateId("tx"),
                        userId = ownerUid,
                        type = "CAMPAIGN_BUDGET_HOLD",
                        amount = -campaign.budgetPoints,
                        status = "COMPLETED",
                        referenceId = campaign.id,
                        description = "Campaign budget escrow: ${campaign.title}",
                        createdAt = now
                    )
                )
            }
            dao.updateCampaign(campaign.copy(status = CampaignStatus.PENDING_REVIEW.name, updatedAt = now))
        }
    }

    suspend fun recordCampaignVisit(campaignId: String): Result<Unit> = runCatching {
        val campaign = dao.getCampaignById(campaignId) ?: return@runCatching
        dao.updateCampaign(
            campaign.copy(
                clicksCount = campaign.clicksCount + 1,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun participateInCampaign(
        campaignId: String,
        userId: String,
        actionType: String,
        note: String = ""
    ): Result<Int> = runCatching {
        val user = dao.getUserById(userId) ?: error("User not found.")
        val campaign = dao.getCampaignById(campaignId) ?: error("Campaign not found.")
        require(campaign.status in listOf(CampaignStatus.APPROVED.name, CampaignStatus.ACTIVE.name)) {
            "Campaign is not currently active."
        }
        require(campaign.ownerUid != userId) {
            "You cannot claim participation rewards on your own campaign."
        }
        val existing = dao.getParticipant(campaignId, userId)
        require(existing == null) {
            "Duplicate reward claim prevented: you already participated in this campaign."
        }

        val ruleKey = if (actionType == "COLLAB_REQUESTED") "CREATOR_COLLAB_BONUS" else "CAMPAIGN_SHARE_REWARD"
        val rulePoints = dao.getRewardRule(ruleKey)?.takeIf { it.isEnabled }?.pointsValue ?: campaign.rewardPerShare
        val now = System.currentTimeMillis()

        db.withTransaction {
            dao.insertParticipant(
                CampaignParticipantEntity(
                    id = SecurityUtils.generateId("prt"),
                    campaignId = campaignId,
                    userId = userId,
                    userName = user.fullName,
                    actionType = actionType,
                    note = note.trim(),
                    rewardCredited = rulePoints,
                    createdAt = now
                )
            )
            dao.updateCampaign(
                campaign.copy(
                    participantsCount = campaign.participantsCount + 1,
                    clicksCount = campaign.clicksCount + 1,
                    updatedAt = now
                )
            )
            val wallet = dao.getWallet(userId) ?: WalletEntity(userId)
            dao.upsertWallet(
                wallet.copy(
                    totalPoints = wallet.totalPoints + rulePoints,
                    availablePoints = wallet.availablePoints + rulePoints,
                    earnedPoints = wallet.earnedPoints + rulePoints,
                    updatedAt = now
                )
            )
            dao.insertTransaction(
                TransactionEntity(
                    id = SecurityUtils.generateId("tx"),
                    userId = userId,
                    type = "CAMPAIGN_REWARD",
                    amount = rulePoints,
                    status = "COMPLETED",
                    referenceId = campaignId,
                    description = "Voluntary promotion (${actionType.lowercase().replace('_', ' ')}): ${campaign.title}",
                    createdAt = now
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = userId,
                    category = "WALLET",
                    title = "+$rulePoints Points Earned!",
                    message = "Earned $rulePoints pts for genuine promotion on \"${campaign.title}\".",
                    createdAt = now
                )
            )
        }
        rulePoints
    }

    suspend fun redeemWalletPoints(uid: String, points: Int, rewardLabel: String): Result<Unit> = runCatching {
        val minRedeem = dao.getAppSetting("min_redeem_points")?.value?.toIntOrNull() ?: 50
        require(points >= minRedeem) { "Minimum redemption is $minRedeem points." }
        val now = System.currentTimeMillis()
        db.withTransaction {
            val wallet = dao.getWallet(uid) ?: error("Wallet not initialized.")
            require(wallet.availablePoints >= points) { "Insufficient available points." }
            dao.upsertWallet(
                wallet.copy(
                    totalPoints = wallet.totalPoints - points,
                    availablePoints = wallet.availablePoints - points,
                    redeemedPoints = wallet.redeemedPoints + points,
                    updatedAt = now
                )
            )
            dao.insertTransaction(
                TransactionEntity(
                    id = SecurityUtils.generateId("tx"),
                    userId = uid,
                    type = "REDEMPTION",
                    amount = -points,
                    status = "COMPLETED",
                    referenceId = SecurityUtils.generateId("rdm"),
                    description = "Redeemed $points pts for $rewardLabel",
                    createdAt = now
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = uid,
                    category = "WALLET",
                    title = "Redemption Confirmed",
                    message = "$points pts redeemed for $rewardLabel.",
                    createdAt = now
                )
            )
        }
    }

    suspend fun submitReport(
        reporterUid: String,
        targetType: String,
        targetId: String,
        reason: String,
        details: String
    ): Result<Unit> = runCatching {
        val user = dao.getUserById(reporterUid) ?: error("User not found.")
        require(reason.isNotBlank()) { "Please select or enter a reason." }
        require(details.trim().length >= 6) { "Please provide at least 6 characters of detail." }
        dao.insertReport(
            ReportEntity(
                id = SecurityUtils.generateId("rpt"),
                reporterUid = reporterUid,
                reporterName = user.fullName,
                targetType = targetType,
                targetId = targetId,
                reason = reason.trim(),
                details = details.trim(),
                status = "OPEN"
            )
        )
    }

    suspend fun markAllNotificationsRead(uid: String) {
        dao.markAllNotificationsRead(uid)
    }

    suspend fun markNotificationRead(id: String) {
        dao.markNotificationRead(id)
    }

    // --- ADMIN ACTIONS (Protected by strict ADMIN role verification) ---

    private suspend fun requireAdmin(adminUid: String): UserEntity {
        val admin = dao.getUserById(adminUid) ?: throw SecurityException("Admin user not found.")
        if (admin.role != UserRole.ADMIN.name || admin.accountStatus != AccountStatus.ACTIVE.name) {
            throw SecurityException("Unauthorized: Active ADMIN role required.")
        }
        return admin
    }

    suspend fun claimFirstAdminAccount(fullName: String, email: String, password: String): Result<UserEntity> =
        runCatching {
            ensureSeeded()
            require(dao.countAdmins() == 0) { "An administrator account already exists. Use Admin Login." }
            val cleanEmail = email.trim().lowercase()
            require(SecurityUtils.isValidEmail(cleanEmail)) { "Enter a valid admin email." }
            require(password.length >= 8) { "Admin password must be at least 8 characters." }

            val existing = dao.getUserByEmail(cleanEmail)
            val now = System.currentTimeMillis()
            val adminUser = if (existing != null) {
                require(SecurityUtils.verifyPassword(password, existing.passwordSalt, existing.passwordHash)) {
                    "Password does not match existing account for $cleanEmail."
                }
                existing.copy(role = UserRole.ADMIN.name, emailVerified = true, updatedAt = now).also {
                    dao.updateUser(it)
                }
            } else {
                val cleanName = fullName.trim().ifBlank { "Platform Admin" }
                val salt = SecurityUtils.generateSalt()
                val hash = SecurityUtils.hashPassword(password, salt)
                val uid = SecurityUtils.generateId("adm")
                var code = SecurityUtils.generatePersonalReferralCode(cleanName)
                while (dao.getUserByReferralCode(code) != null || dao.getSpecialCode(code) != null) {
                    code = SecurityUtils.generatePersonalReferralCode(cleanName)
                }
                val newAdmin = UserEntity(
                    uid = uid,
                    fullName = cleanName,
                    email = cleanEmail,
                    passwordHash = hash,
                    passwordSalt = salt,
                    emailVerified = true,
                    referralCode = code,
                    role = UserRole.ADMIN.name,
                    accountStatus = AccountStatus.ACTIVE.name,
                    createdAt = now,
                    updatedAt = now
                )
                db.withTransaction {
                    dao.insertUser(newAdmin)
                    dao.upsertWallet(WalletEntity(userId = uid, updatedAt = now))
                }
                newAdmin
            }
            sessionManager.saveSession(adminUser.uid)
            adminUser
        }

    suspend fun adminLogin(email: String, password: String): Result<UserEntity> = runCatching {
        val cleanEmail = email.trim().lowercase()
        val user = dao.getUserByEmail(cleanEmail) ?: throw IllegalArgumentException("Admin account not found.")
        require(user.role == UserRole.ADMIN.name) { "This account does not have Administrator privileges." }
        require(user.accountStatus == AccountStatus.ACTIVE.name) { "Admin account is suspended." }
        require(SecurityUtils.verifyPassword(password, user.passwordSalt, user.passwordHash)) {
            "Incorrect admin credentials."
        }
        sessionManager.saveSession(user.uid)
        user
    }

    suspend fun adminToggleUserSuspension(adminUid: String, targetUid: String): Result<Unit> = runCatching {
        requireAdmin(adminUid)
        require(adminUid != targetUid) { "You cannot suspend your own active admin session." }
        val target = dao.getUserById(targetUid) ?: error("User not found.")
        val nextStatus = if (target.accountStatus == AccountStatus.ACTIVE.name) {
            AccountStatus.SUSPENDED.name
        } else {
            AccountStatus.ACTIVE.name
        }
        val now = System.currentTimeMillis()
        db.withTransaction {
            dao.updateUser(target.copy(accountStatus = nextStatus, updatedAt = now))
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = targetUid,
                    category = "SECURITY",
                    title = if (nextStatus == AccountStatus.SUSPENDED.name) "Account Suspended" else "Account Restored",
                    message = "Your account status was updated to $nextStatus by an administrator.",
                    createdAt = now
                )
            )
        }
    }

    suspend fun adminToggleUserRole(adminUid: String, targetUid: String): Result<Unit> = runCatching {
        requireAdmin(adminUid)
        val target = dao.getUserById(targetUid) ?: error("User not found.")
        if (target.role == UserRole.ADMIN.name && dao.countAdmins() <= 1) {
            error("Cannot demote the last remaining administrator.")
        }
        val nextRole = if (target.role == UserRole.ADMIN.name) UserRole.CREATOR.name else UserRole.ADMIN.name
        dao.updateUser(target.copy(role = nextRole, updatedAt = System.currentTimeMillis()))
    }

    suspend fun adminUpdateCampaignStatus(
        adminUid: String,
        campaignId: String,
        newStatus: CampaignStatus,
        reason: String = ""
    ): Result<Unit> = runCatching {
        requireAdmin(adminUid)
        val campaign = dao.getCampaignById(campaignId) ?: error("Campaign not found.")
        val now = System.currentTimeMillis()
        db.withTransaction {
            // Refund escrowed budget if rejected from PENDING_REVIEW
            if (newStatus == CampaignStatus.REJECTED &&
                campaign.status == CampaignStatus.PENDING_REVIEW.name &&
                campaign.budgetPoints > 0
            ) {
                val wallet = dao.getWallet(campaign.ownerUid) ?: WalletEntity(campaign.ownerUid)
                dao.upsertWallet(
                    wallet.copy(
                        totalPoints = wallet.totalPoints + campaign.budgetPoints,
                        availablePoints = wallet.availablePoints + campaign.budgetPoints,
                        redeemedPoints = (wallet.redeemedPoints - campaign.budgetPoints).coerceAtLeast(0),
                        updatedAt = now
                    )
                )
                dao.insertTransaction(
                    TransactionEntity(
                        id = SecurityUtils.generateId("tx"),
                        userId = campaign.ownerUid,
                        type = "CAMPAIGN_REFUND",
                        amount = campaign.budgetPoints,
                        status = "COMPLETED",
                        referenceId = campaignId,
                        description = "Escrow refunded for rejected campaign: ${campaign.title}",
                        createdAt = now
                    )
                )
            }
            dao.updateCampaign(
                campaign.copy(
                    status = newStatus.name,
                    rejectionReason = if (newStatus == CampaignStatus.REJECTED) reason.trim() else "",
                    updatedAt = now
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    id = SecurityUtils.generateId("ntf"),
                    userId = campaign.ownerUid,
                    category = "CAMPAIGN",
                    title = "Campaign ${newStatus.label}",
                    message = if (reason.isNotBlank()) "\"${campaign.title}\" -> ${newStatus.label}: $reason"
                    else "\"${campaign.title}\" is now ${newStatus.label}.",
                    createdAt = now
                )
            )
        }
    }

    suspend fun adminResolveReferral(adminUid: String, referralId: String, approve: Boolean): Result<Unit> =
        runCatching {
            requireAdmin(adminUid)
            val referral = dao.getReferralById(referralId) ?: error("Referral not found.")
            require(referral.status == ReferralStatus.PENDING.name) { "Referral already finalized." }
            val now = System.currentTimeMillis()
            db.withTransaction {
                if (approve) {
                    verifyReferralInternal(referral, now)
                } else {
                    dao.updateReferral(referral.copy(status = ReferralStatus.REJECTED.name, verifiedAt = now))
                    if (!referral.isSpecialTeamCode) {
                        val refWallet = dao.getWallet(referral.referrerUid) ?: WalletEntity(referral.referrerUid)
                        dao.upsertWallet(
                            refWallet.copy(
                                pendingPoints = (refWallet.pendingPoints - referral.rewardPoints).coerceAtLeast(0),
                                updatedAt = now
                            )
                        )
                    }
                }
            }
        }

    suspend fun adminToggleSpecialCode(adminUid: String, code: String): Result<Unit> = runCatching {
        requireAdmin(adminUid)
        val item = dao.getSpecialCode(code) ?: error("Special code not found.")
        dao.updateSpecialCode(item.copy(isActive = !item.isActive))
    }

    suspend fun adminUpdateRewardRule(adminUid: String, ruleKey: String, newPoints: Int, enabled: Boolean): Result<Unit> =
        runCatching {
            requireAdmin(adminUid)
            require(newPoints in 0..1000) { "Points value must be 0-1000." }
            val rule = dao.getRewardRule(ruleKey) ?: error("Rule not found.")
            dao.updateRewardRule(rule.copy(pointsValue = newPoints, isEnabled = enabled, updatedAt = System.currentTimeMillis()))
        }

    suspend fun adminAdjustWallet(adminUid: String, targetUid: String, deltaPoints: Int, reason: String): Result<Unit> =
        runCatching {
            requireAdmin(adminUid)
            require(deltaPoints != 0) { "Adjustment cannot be zero." }
            require(reason.isNotBlank()) { "Provide an audit reason." }
            val now = System.currentTimeMillis()
            db.withTransaction {
                val wallet = dao.getWallet(targetUid) ?: WalletEntity(targetUid)
                val nextAvail = wallet.availablePoints + deltaPoints
                require(nextAvail >= 0) { "Wallet cannot drop below 0 available points." }
                dao.upsertWallet(
                    wallet.copy(
                        totalPoints = (wallet.totalPoints + deltaPoints).coerceAtLeast(0),
                        availablePoints = nextAvail,
                        earnedPoints = if (deltaPoints > 0) wallet.earnedPoints + deltaPoints else wallet.earnedPoints,
                        updatedAt = now
                    )
                )
                dao.insertTransaction(
                    TransactionEntity(
                        id = SecurityUtils.generateId("tx"),
                        userId = targetUid,
                        type = "ADMIN_ADJUSTMENT",
                        amount = deltaPoints,
                        status = "COMPLETED",
                        referenceId = adminUid,
                        description = "Admin adjustment: ${reason.trim()}",
                        createdAt = now
                    )
                )
                dao.insertNotification(
                    NotificationEntity(
                        id = SecurityUtils.generateId("ntf"),
                        userId = targetUid,
                        category = "WALLET",
                        title = "Wallet Updated by Admin",
                        message = "${if (deltaPoints > 0) "+$deltaPoints" else "$deltaPoints"} pts: ${reason.trim()}",
                        createdAt = now
                    )
                )
            }
        }

    suspend fun adminPostAnnouncement(adminUid: String, title: String, message: String): Result<Unit> = runCatching {
        requireAdmin(adminUid)
        require(title.isNotBlank() && message.isNotBlank()) { "Title and message are required." }
        val now = System.currentTimeMillis()
        val allUsers = dao.observeAllUsers().first()
        db.withTransaction {
            dao.upsertAppSetting(AppSettingsEntity("announcement_banner", "${title.trim()} — ${message.trim()}", now))
            allUsers.forEach { user ->
                dao.insertNotification(
                    NotificationEntity(
                        id = SecurityUtils.generateId("ntf"),
                        userId = user.uid,
                        category = "ANNOUNCEMENT",
                        title = title.trim(),
                        message = message.trim(),
                        createdAt = now
                    )
                )
            }
        }
    }

    suspend fun adminResolveReport(adminUid: String, reportId: String, nextStatus: String): Result<Unit> = runCatching {
        requireAdmin(adminUid)
        val reports = dao.observeAllReports().first()
        val report = reports.firstOrNull { it.id == reportId } ?: error("Report not found.")
        dao.updateReport(report.copy(status = nextStatus))
    }

    suspend fun updatePlatformIntegration(
        adminUid: String?,
        platform: String,
        oauthClientId: String,
        enabled: Boolean
    ): Result<Unit> = runCatching {
        if (adminUid != null) {
            val user = dao.getUserById(adminUid)
            if (user?.role != UserRole.ADMIN.name) {
                throw SecurityException("Only admins can modify global platform API credentials.")
            }
        }
        val list = dao.observePlatformIntegrations().first()
        val item = list.firstOrNull { it.platform == platform } ?: error("Integration not found.")
        val cleanId = oauthClientId.trim()
        dao.updatePlatformIntegration(
            item.copy(
                oauthClientId = cleanId,
                isEnabled = enabled && cleanId.isNotBlank(),
                statusLabel = if (enabled && cleanId.isNotBlank()) "Official Client ID Configured" else "Credentials Required",
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateNotificationsPref(enabled: Boolean) = sessionManager.setNotificationsEnabled(enabled)
    suspend fun updateEmailAlertsPref(enabled: Boolean) = sessionManager.setEmailAlertsEnabled(enabled)
}
