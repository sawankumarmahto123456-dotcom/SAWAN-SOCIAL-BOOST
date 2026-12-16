package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class SocialPlatform(val displayName: String, val domainHint: String) {
    INSTAGRAM("Instagram", "https://instagram.com/yourhandle"),
    YOUTUBE("YouTube", "https://youtube.com/@yourchannel"),
    FACEBOOK("Facebook", "https://facebook.com/yourpage"),
    TIKTOK("TikTok", "https://tiktok.com/@yourhandle"),
    TELEGRAM("Telegram", "https://t.me/yourchannel");

    companion object {
        fun fromRaw(raw: String): SocialPlatform =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: INSTAGRAM
    }
}

enum class CampaignStatus(val label: String) {
    DRAFT("Draft"),
    PENDING_REVIEW("Pending Review"),
    APPROVED("Approved"),
    ACTIVE("Active"),
    COMPLETED("Completed"),
    REJECTED("Rejected");

    companion object {
        fun fromRaw(raw: String): CampaignStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DRAFT
    }
}

enum class UserRole {
    CREATOR,
    ADMIN;

    companion object {
        fun fromRaw(raw: String): UserRole =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CREATOR
    }
}

enum class AccountStatus {
    ACTIVE,
    SUSPENDED;

    companion object {
        fun fromRaw(raw: String): AccountStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

enum class ReferralStatus {
    PENDING,
    VERIFIED,
    REJECTED;

    companion object {
        fun fromRaw(raw: String): ReferralStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["referralCode"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey val uid: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val emailVerified: Boolean = false,
    val verificationCode: String = "",
    val resetCode: String = "",
    val profileImageUri: String = "",
    val bio: String = "",
    val referralCode: String,
    val referredByCode: String = "",
    val accountStatus: String = AccountStatus.ACTIVE.name,
    val role: String = UserRole.CREATOR.name,
    val analyticsConsent: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "special_referral_codes")
data class SpecialReferralCodeEntity(
    @PrimaryKey val code: String,
    val teamMemberName: String,
    val badgeTitle: String,
    val bonusPoints: Int = 10,
    val isPermanent: Boolean = true,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "referrals",
    indices = [
        Index(value = ["referredUid"], unique = true),
        Index(value = ["referrerCode"]),
        Index(value = ["referrerUid"])
    ]
)
data class ReferralEntity(
    @PrimaryKey val id: String,
    val referrerUid: String,
    val referrerCode: String,
    val referredUid: String,
    val referredName: String,
    val referredEmail: String,
    val status: String = ReferralStatus.PENDING.name,
    val rewardPoints: Int = 10,
    val isSpecialTeamCode: Boolean = false,
    val deviceTag: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val verifiedAt: Long? = null
)

@Entity(
    tableName = "campaigns",
    indices = [Index(value = ["ownerUid"]), Index(value = ["status"]), Index(value = ["platform"])]
)
data class CampaignEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val ownerName: String,
    val title: String,
    val platform: String,
    val publicUrl: String,
    val description: String,
    val category: String,
    val targetAudience: String,
    val budgetPoints: Int,
    val durationDays: Int,
    val status: String = CampaignStatus.PENDING_REVIEW.name,
    val clicksCount: Int = 0,
    val participantsCount: Int = 0,
    val rewardPerShare: Int = 5,
    val rejectionReason: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "campaign_participants",
    indices = [Index(value = ["campaignId", "userId"], unique = true)]
)
data class CampaignParticipantEntity(
    @PrimaryKey val id: String,
    val campaignId: String,
    val userId: String,
    val userName: String,
    val actionType: String, // DISCOVERED, SHARED, COLLAB_REQUESTED
    val note: String = "",
    val rewardCredited: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey val userId: String,
    val totalPoints: Int = 0,
    val availablePoints: Int = 0,
    val pendingPoints: Int = 0,
    val earnedPoints: Int = 0,
    val redeemedPoints: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transactions",
    indices = [Index(value = ["userId"])]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String, // REFERRAL_REWARD, CAMPAIGN_REWARD, CAMPAIGN_BUDGET_HOLD, CAMPAIGN_REFUND, REDEMPTION, ADMIN_ADJUSTMENT
    val amount: Int,
    val status: String, // COMPLETED, PENDING, REVERSED
    val referenceId: String = "",
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reward_rules")
data class RewardRuleEntity(
    @PrimaryKey val ruleKey: String,
    val title: String,
    val description: String,
    val pointsValue: Int,
    val isEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["userId"])]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val category: String, // REGISTRATION, VERIFICATION, REFERRAL, REWARD, CAMPAIGN, WALLET, SECURITY, ANNOUNCEMENT
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val reporterUid: String,
    val reporterName: String,
    val targetType: String, // CAMPAIGN, USER, REFERRAL, SUPPORT
    val targetId: String,
    val reason: String,
    val details: String,
    val status: String = "OPEN", // OPEN, REVIEWED, RESOLVED, DISMISSED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "social_accounts",
    indices = [Index(value = ["userId"])]
)
data class SocialAccountEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val platform: String,
    val handle: String,
    val publicUrl: String,
    val isPublicVerified: Boolean = true,
    val linkedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "platform_integrations")
data class PlatformIntegrationEntity(
    @PrimaryKey val platform: String,
    val apiName: String,
    val oauthClientId: String = "",
    val statusLabel: String = "Not Configured",
    val isEnabled: Boolean = false,
    val documentationNote: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)
