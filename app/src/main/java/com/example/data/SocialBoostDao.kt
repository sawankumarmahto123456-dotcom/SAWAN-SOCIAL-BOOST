package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SocialBoostDao {
    // Users
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun observeUser(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserById(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE UPPER(referralCode) = UPPER(:code) LIMIT 1")
    suspend fun getUserByReferralCode(code: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    suspend fun countAdmins(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    fun observeAdminCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    // Special Referral Codes
    @Query("SELECT * FROM special_referral_codes ORDER BY code ASC")
    fun observeSpecialCodes(): Flow<List<SpecialReferralCodeEntity>>

    @Query("SELECT * FROM special_referral_codes WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun getSpecialCode(code: String): SpecialReferralCodeEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSpecialCodes(codes: List<SpecialReferralCodeEntity>)

    @Update
    suspend fun updateSpecialCode(code: SpecialReferralCodeEntity)

    // Referrals
    @Query("SELECT * FROM referrals WHERE referrerUid = :uid ORDER BY createdAt DESC")
    fun observeReferralsByReferrer(uid: String): Flow<List<ReferralEntity>>

    @Query("SELECT * FROM referrals WHERE UPPER(referrerCode) = UPPER(:code) ORDER BY createdAt DESC")
    fun observeReferralsByCode(code: String): Flow<List<ReferralEntity>>

    @Query("SELECT * FROM referrals ORDER BY createdAt DESC")
    fun observeAllReferrals(): Flow<List<ReferralEntity>>

    @Query("SELECT * FROM referrals WHERE referredUid = :referredUid LIMIT 1")
    suspend fun getReferralByReferredUid(referredUid: String): ReferralEntity?

    @Query("SELECT * FROM referrals WHERE id = :id LIMIT 1")
    suspend fun getReferralById(id: String): ReferralEntity?

    @Query("SELECT COUNT(*) FROM referrals WHERE LOWER(referredEmail) = LOWER(:email)")
    suspend fun countReferralsByEmail(email: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReferral(referral: ReferralEntity)

    @Update
    suspend fun updateReferral(referral: ReferralEntity)

    // Campaigns
    @Query("SELECT * FROM campaigns ORDER BY createdAt DESC")
    fun observeAllCampaigns(): Flow<List<CampaignEntity>>

    @Query("SELECT * FROM campaigns WHERE status IN ('APPROVED', 'ACTIVE') ORDER BY createdAt DESC")
    fun observeMarketplaceCampaigns(): Flow<List<CampaignEntity>>

    @Query("SELECT * FROM campaigns WHERE ownerUid = :uid ORDER BY createdAt DESC")
    fun observeMyCampaigns(uid: String): Flow<List<CampaignEntity>>

    @Query("SELECT * FROM campaigns WHERE id = :id LIMIT 1")
    fun observeCampaignById(id: String): Flow<CampaignEntity?>

    @Query("SELECT * FROM campaigns WHERE id = :id LIMIT 1")
    suspend fun getCampaignById(id: String): CampaignEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCampaign(campaign: CampaignEntity)

    @Update
    suspend fun updateCampaign(campaign: CampaignEntity)

    // Campaign Participants
    @Query("SELECT * FROM campaign_participants WHERE campaignId = :campaignId ORDER BY createdAt DESC")
    fun observeParticipantsForCampaign(campaignId: String): Flow<List<CampaignParticipantEntity>>

    @Query("SELECT * FROM campaign_participants WHERE campaignId = :campaignId AND userId = :userId LIMIT 1")
    suspend fun getParticipant(campaignId: String, userId: String): CampaignParticipantEntity?

    @Query("SELECT * FROM campaign_participants ORDER BY createdAt DESC")
    fun observeAllParticipants(): Flow<List<CampaignParticipantEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertParticipant(participant: CampaignParticipantEntity)

    // Wallets & Transactions
    @Query("SELECT * FROM wallets WHERE userId = :uid LIMIT 1")
    fun observeWallet(uid: String): Flow<WalletEntity?>

    @Query("SELECT * FROM wallets WHERE userId = :uid LIMIT 1")
    suspend fun getWallet(uid: String): WalletEntity?

    @Query("SELECT * FROM wallets ORDER BY totalPoints DESC")
    fun observeAllWallets(): Flow<List<WalletEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallet(wallet: WalletEntity)

    @Query("SELECT * FROM transactions WHERE userId = :uid ORDER BY createdAt DESC")
    fun observeTransactions(uid: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(tx: TransactionEntity)

    // Reward Rules
    @Query("SELECT * FROM reward_rules ORDER BY ruleKey ASC")
    fun observeRewardRules(): Flow<List<RewardRuleEntity>>

    @Query("SELECT * FROM reward_rules WHERE ruleKey = :key LIMIT 1")
    suspend fun getRewardRule(key: String): RewardRuleEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRewardRules(rules: List<RewardRuleEntity>)

    @Update
    suspend fun updateRewardRule(rule: RewardRuleEntity)

    // Notifications
    @Query("SELECT * FROM notifications WHERE userId = :uid ORDER BY createdAt DESC")
    fun observeNotifications(uid: String): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :uid AND isRead = 0")
    fun observeUnreadNotificationCount(uid: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :uid")
    suspend fun markAllNotificationsRead(uid: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    // Reports
    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    fun observeAllReports(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReport(report: ReportEntity)

    @Update
    suspend fun updateReport(report: ReportEntity)

    // Social Accounts
    @Query("SELECT * FROM social_accounts WHERE userId = :uid ORDER BY linkedAt DESC")
    fun observeSocialAccounts(uid: String): Flow<List<SocialAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSocialAccount(account: SocialAccountEntity)

    @Query("DELETE FROM social_accounts WHERE id = :id AND userId = :uid")
    suspend fun deleteSocialAccount(id: String, uid: String)

    // Platform Integrations
    @Query("SELECT * FROM platform_integrations ORDER BY platform ASC")
    fun observePlatformIntegrations(): Flow<List<PlatformIntegrationEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlatformIntegrations(items: List<PlatformIntegrationEntity>)

    @Update
    suspend fun updatePlatformIntegration(item: PlatformIntegrationEntity)

    // App Settings
    @Query("SELECT * FROM app_settings ORDER BY `key` ASC")
    fun observeAppSettings(): Flow<List<AppSettingsEntity>>

    @Query("SELECT * FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getAppSetting(key: String): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppSetting(setting: AppSettingsEntity)
}
