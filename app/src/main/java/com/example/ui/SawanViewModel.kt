package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppSettingsEntity
import com.example.data.CampaignEntity
import com.example.data.CampaignParticipantEntity
import com.example.data.CampaignStatus
import com.example.data.NotificationEntity
import com.example.data.PlatformIntegrationEntity
import com.example.data.ReferralEntity
import com.example.data.ReportEntity
import com.example.data.RewardRuleEntity
import com.example.data.SessionManager
import com.example.data.SocialAccountEntity
import com.example.data.SocialBoostRepository
import com.example.data.SocialPlatform
import com.example.data.SpecialCodeStats
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import com.example.data.WalletEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActionFeedback(
    val isSuccess: Boolean,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalCoroutinesApi::class)
class SawanViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository: SocialBoostRepository

    init {
        val db = AppDatabase.getInstance(application)
        val session = SessionManager(application)
        repository = SocialBoostRepository(db, db.dao(), session)
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedback = MutableStateFlow<ActionFeedback?>(null)
    val feedback: StateFlow<ActionFeedback?> = _feedback.asStateFlow()

    val loggedInUid: StateFlow<String?> = repository.loggedInUid
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentUser: StateFlow<UserEntity?> = loggedInUid
        .flatMapLatest { uid -> if (uid == null) flowOf(null) else repository.observeUser(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentWallet: StateFlow<WalletEntity?> = loggedInUid
        .flatMapLatest { uid -> if (uid == null) flowOf(null) else repository.observeWallet(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val userTransactions: StateFlow<List<TransactionEntity>> = loggedInUid
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeTransactions(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userReferrals: StateFlow<List<ReferralEntity>> = loggedInUid
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeReferralsByReferrer(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userNotifications: StateFlow<List<NotificationEntity>> = loggedInUid
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeNotifications(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = loggedInUid
        .flatMapLatest { uid -> if (uid == null) flowOf(0) else repository.observeUnreadNotificationCount(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val userSocialAccounts: StateFlow<List<SocialAccountEntity>> = loggedInUid
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeSocialAccounts(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myCampaigns: StateFlow<List<CampaignEntity>> = loggedInUid
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeMyCampaigns(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val marketplaceCampaigns: StateFlow<List<CampaignEntity>> = repository.observeMarketplaceCampaigns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val specialCodeStats: StateFlow<List<SpecialCodeStats>> = repository.observeSpecialCodeStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rewardRules: StateFlow<List<RewardRuleEntity>> = repository.observeRewardRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val platformIntegrations: StateFlow<List<PlatformIntegrationEntity>> = repository.observePlatformIntegrations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appSettings: StateFlow<List<AppSettingsEntity>> = repository.observeAppSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminCount: StateFlow<Int> = repository.observeAdminCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val notificationsEnabled: StateFlow<Boolean> = repository.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val emailAlertsEnabled: StateFlow<Boolean> = repository.emailAlertsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // Admin & Global streams
    val allUsers: StateFlow<List<UserEntity>> = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReferrals: StateFlow<List<ReferralEntity>> = repository.observeAllReferrals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCampaigns: StateFlow<List<CampaignEntity>> = repository.observeAllCampaigns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allParticipants: StateFlow<List<CampaignParticipantEntity>> = repository.observeAllParticipants()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWallets: StateFlow<List<WalletEntity>> = repository.observeAllWallets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<TransactionEntity>> = repository.observeAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReports: StateFlow<List<ReportEntity>> = repository.observeAllReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeCampaign(id: String) = repository.observeCampaignById(id)
    fun observeCampaignParticipants(id: String) = repository.observeParticipantsForCampaign(id)

    fun clearFeedback() {
        _feedback.value = null
    }

    private fun runAction(
        successMessage: String? = null,
        onSuccess: (() -> Unit)? = null,
        block: suspend () -> Result<Any?>
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result.onSuccess {
                if (successMessage != null) {
                    _feedback.value = ActionFeedback(true, successMessage)
                }
                onSuccess?.invoke()
            }.onFailure { err ->
                _feedback.value = ActionFeedback(false, err.message ?: "Operation failed.")
            }
        }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        referralCode: String,
        onComplete: (UserEntity) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.registerUser(fullName, email, password, referralCode)
            _isBusy.value = false
            res.onSuccess { user ->
                _feedback.value = ActionFeedback(
                    true,
                    "Account created! Verification code ${user.verificationCode} sent to Notifications."
                )
                onComplete(user)
            }.onFailure { err ->
                _feedback.value = ActionFeedback(false, err.message ?: "Registration failed.")
            }
        }
    }

    fun login(email: String, password: String, onSuccess: (UserEntity) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.login(email, password)
            _isBusy.value = false
            res.onSuccess { user ->
                _feedback.value = ActionFeedback(true, "Welcome back, ${user.fullName}!")
                onSuccess(user)
            }.onFailure { err ->
                _feedback.value = ActionFeedback(false, err.message ?: "Login failed.")
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            _feedback.value = ActionFeedback(true, "Logged out securely.")
            onComplete()
        }
    }

    fun requestPasswordReset(email: String, onCodeSent: (String) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.requestPasswordReset(email)
            _isBusy.value = false
            res.onSuccess { code ->
                _feedback.value = ActionFeedback(true, "Reset code generated: $code (also saved in Notifications).")
                onCodeSent(code)
            }.onFailure { err ->
                _feedback.value = ActionFeedback(false, err.message ?: "Reset request failed.")
            }
        }
    }

    fun resetPassword(email: String, code: String, newPassword: String, onSuccess: () -> Unit) {
        runAction("Password updated successfully. You can now sign in.", onSuccess) {
            repository.resetPasswordWithCode(email, code, newPassword)
        }
    }

    fun resendVerification(uid: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.resendVerificationCode(uid)
            _isBusy.value = false
            res.onSuccess { code ->
                _feedback.value = ActionFeedback(true, "New verification code: $code (saved in Notifications).")
            }.onFailure { err ->
                _feedback.value = ActionFeedback(false, err.message ?: "Could not resend code.")
            }
        }
    }

    fun verifyEmail(uid: String, code: String, onSuccess: () -> Unit) {
        runAction("Email verified! Eligible referral rewards processed.", onSuccess) {
            repository.verifyEmail(uid, code)
        }
    }

    fun updateProfile(uid: String, fullName: String, bio: String, profileImageUri: String?) {
        runAction("Profile updated.") {
            repository.updateProfile(uid, fullName, bio, profileImageUri)
        }
    }

    fun updateAnalyticsConsent(uid: String, consent: Boolean) {
        runAction("Privacy preference saved.") {
            repository.updateAnalyticsConsent(uid, consent)
        }
    }

    fun linkSocialAccount(uid: String, platform: SocialPlatform, handle: String, publicUrl: String, onSuccess: () -> Unit) {
        runAction("${platform.displayName} profile linked.", onSuccess) {
            repository.linkSocialAccount(uid, platform, handle, publicUrl)
        }
    }

    fun removeSocialAccount(uid: String, accountId: String) {
        runAction("Social profile removed.") {
            repository.removeSocialAccount(uid, accountId)
        }
    }

    fun createCampaign(
        ownerUid: String,
        title: String,
        platform: SocialPlatform,
        publicUrl: String,
        description: String,
        category: String,
        targetAudience: String,
        budgetPoints: Int,
        durationDays: Int,
        saveAsDraft: Boolean,
        onSuccess: () -> Unit
    ) {
        runAction(
            if (saveAsDraft) "Campaign saved as Draft." else "Campaign submitted for Admin Review!",
            onSuccess
        ) {
            repository.createCampaign(
                ownerUid, title, platform, publicUrl, description, category, targetAudience,
                budgetPoints, durationDays, saveAsDraft
            )
        }
    }

    fun submitDraftCampaign(ownerUid: String, campaignId: String) {
        runAction("Draft submitted for Admin Review!") {
            repository.submitDraftCampaign(ownerUid, campaignId)
        }
    }

    fun recordCampaignVisit(campaignId: String) {
        viewModelScope.launch { repository.recordCampaignVisit(campaignId) }
    }

    fun participateInCampaign(campaignId: String, userId: String, actionType: String, note: String = "") {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.participateInCampaign(campaignId, userId, actionType, note)
            _isBusy.value = false
            res.onSuccess { pts ->
                _feedback.value = ActionFeedback(true, "+$pts pts credited for voluntary campaign promotion!")
            }.onFailure { err ->
                _feedback.value = ActionFeedback(false, err.message ?: "Action failed.")
            }
        }
    }

    fun redeemWalletPoints(uid: String, points: Int, rewardLabel: String) {
        runAction("Redeemed $points pts for $rewardLabel!") {
            repository.redeemWalletPoints(uid, points, rewardLabel)
        }
    }

    fun submitReport(reporterUid: String, targetType: String, targetId: String, reason: String, details: String, onSuccess: () -> Unit = {}) {
        runAction("Report submitted for safety review.", onSuccess) {
            repository.submitReport(reporterUid, targetType, targetId, reason, details)
        }
    }

    fun markAllNotificationsRead(uid: String) {
        viewModelScope.launch { repository.markAllNotificationsRead(uid) }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun setNotificationsPref(enabled: Boolean) {
        viewModelScope.launch { repository.updateNotificationsPref(enabled) }
    }

    fun setEmailAlertsPref(enabled: Boolean) {
        viewModelScope.launch { repository.updateEmailAlertsPref(enabled) }
    }

    // Admin actions
    fun claimFirstAdmin(fullName: String, email: String, password: String, onSuccess: () -> Unit) {
        runAction("Administrator account claimed!", onSuccess) {
            repository.claimFirstAdminAccount(fullName, email, password)
        }
    }

    fun adminLogin(email: String, password: String, onSuccess: () -> Unit) {
        runAction("Admin session authenticated.", onSuccess) {
            repository.adminLogin(email, password)
        }
    }

    fun adminToggleUserSuspension(adminUid: String, targetUid: String) {
        runAction("User account status updated.") {
            repository.adminToggleUserSuspension(adminUid, targetUid)
        }
    }

    fun adminToggleUserRole(adminUid: String, targetUid: String) {
        runAction("User role updated.") {
            repository.adminToggleUserRole(adminUid, targetUid)
        }
    }

    fun adminUpdateCampaignStatus(adminUid: String, campaignId: String, status: CampaignStatus, reason: String = "") {
        runAction("Campaign updated to ${status.label}.") {
            repository.adminUpdateCampaignStatus(adminUid, campaignId, status, reason)
        }
    }

    fun adminResolveReferral(adminUid: String, referralId: String, approve: Boolean) {
        runAction(if (approve) "Referral verified & wallet credited." else "Referral rejected.") {
            repository.adminResolveReferral(adminUid, referralId, approve)
        }
    }

    fun adminToggleSpecialCode(adminUid: String, code: String) {
        runAction("Special team code $code status updated.") {
            repository.adminToggleSpecialCode(adminUid, code)
        }
    }

    fun adminUpdateRewardRule(adminUid: String, ruleKey: String, newPoints: Int, enabled: Boolean) {
        runAction("Reward rule updated.") {
            repository.adminUpdateRewardRule(adminUid, ruleKey, newPoints, enabled)
        }
    }

    fun adminAdjustWallet(adminUid: String, targetUid: String, deltaPoints: Int, reason: String) {
        runAction("Wallet adjusted by $deltaPoints pts.") {
            repository.adminAdjustWallet(adminUid, targetUid, deltaPoints, reason)
        }
    }

    fun adminPostAnnouncement(adminUid: String, title: String, message: String) {
        runAction("Announcement broadcasted to all users.") {
            repository.adminPostAnnouncement(adminUid, title, message)
        }
    }

    fun adminResolveReport(adminUid: String, reportId: String, status: String) {
        runAction("Report marked $status.") {
            repository.adminResolveReport(adminUid, reportId, status)
        }
    }

    fun updatePlatformIntegration(adminUid: String?, platform: String, clientId: String, enabled: Boolean) {
        runAction("$platform API integration updated.") {
            repository.updatePlatformIntegration(adminUid, platform, clientId, enabled)
        }
    }
}
