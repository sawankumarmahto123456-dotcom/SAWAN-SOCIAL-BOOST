package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        SpecialReferralCodeEntity::class,
        ReferralEntity::class,
        CampaignEntity::class,
        CampaignParticipantEntity::class,
        WalletEntity::class,
        TransactionEntity::class,
        RewardRuleEntity::class,
        NotificationEntity::class,
        ReportEntity::class,
        SocialAccountEntity::class,
        PlatformIntegrationEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): SocialBoostDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "sawan_social_boost.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedInitialConfiguration(getInstance(context).dao())
                        }
                    }
                })
                .build()
        }

        suspend fun seedInitialConfiguration(dao: SocialBoostDao) {
            val now = System.currentTimeMillis()
            // Four permanent special referral codes (exact spelling & year as specified)
            dao.insertSpecialCodes(
                listOf(
                    SpecialReferralCodeEntity(
                        code = "SAWAN2027",
                        teamMemberName = "Sawan Team Lead",
                        badgeTitle = "Founder Official Code",
                        bonusPoints = 15,
                        isPermanent = true,
                        isActive = true,
                        createdAt = now
                    ),
                    SpecialReferralCodeEntity(
                        code = "ALOK2027",
                        teamMemberName = "Alok Team Partner",
                        badgeTitle = "Core Growth Lead",
                        bonusPoints = 15,
                        isPermanent = true,
                        isActive = true,
                        createdAt = now
                    ),
                    SpecialReferralCodeEntity(
                        code = "VEER2027",
                        teamMemberName = "Veer Team Partner",
                        badgeTitle = "Creator Ambassador",
                        bonusPoints = 15,
                        isPermanent = true,
                        isActive = true,
                        createdAt = now
                    ),
                    SpecialReferralCodeEntity(
                        code = "GOLU2027",
                        teamMemberName = "Golu Team Partner",
                        badgeTitle = "Community Strategist",
                        bonusPoints = 15,
                        isPermanent = true,
                        isActive = true,
                        createdAt = now
                    )
                )
            )

            dao.insertRewardRules(
                listOf(
                    RewardRuleEntity(
                        ruleKey = "VERIFIED_REFERRAL_BONUS",
                        title = "Verified Eligible Referral",
                        description = "Points awarded to the referrer once the referred user verifies their email.",
                        pointsValue = 10,
                        isEnabled = true,
                        updatedAt = now
                    ),
                    RewardRuleEntity(
                        ruleKey = "SPECIAL_TEAM_WELCOME_BONUS",
                        title = "Special Team Code Welcome Bonus",
                        description = "Welcome points unlocked after verifying an account created with SAWAN2027, ALOK2027, VEER2027, or GOLU2027.",
                        pointsValue = 15,
                        isEnabled = true,
                        updatedAt = now
                    ),
                    RewardRuleEntity(
                        ruleKey = "CAMPAIGN_SHARE_REWARD",
                        title = "Voluntary Campaign Share",
                        description = "Points awarded when a creator genuinely discovers and shares an approved active campaign.",
                        pointsValue = 5,
                        isEnabled = true,
                        updatedAt = now
                    ),
                    RewardRuleEntity(
                        ruleKey = "CREATOR_COLLAB_BONUS",
                        title = "Creator Collaboration Request",
                        description = "Bonus points for initiating a legitimate creator collaboration inquiry.",
                        pointsValue = 8,
                        isEnabled = true,
                        updatedAt = now
                    )
                )
            )

            dao.insertPlatformIntegrations(
                listOf(
                    PlatformIntegrationEntity(
                        platform = SocialPlatform.INSTAGRAM.name,
                        apiName = "Instagram Graph API (Official Meta)",
                        oauthClientId = "",
                        statusLabel = "Credentials Required",
                        isEnabled = false,
                        documentationNote = "Requires Meta Business App ID & Instagram Professional account OAuth token.",
                        updatedAt = now
                    ),
                    PlatformIntegrationEntity(
                        platform = SocialPlatform.YOUTUBE.name,
                        apiName = "YouTube Data API v3 (Google)",
                        oauthClientId = "",
                        statusLabel = "Credentials Required",
                        isEnabled = false,
                        documentationNote = "Configure Google Cloud OAuth 2.0 Client ID for read-only channel statistics.",
                        updatedAt = now
                    ),
                    PlatformIntegrationEntity(
                        platform = SocialPlatform.FACEBOOK.name,
                        apiName = "Facebook Graph API (Official Meta)",
                        oauthClientId = "",
                        statusLabel = "Credentials Required",
                        isEnabled = false,
                        documentationNote = "Requires Meta Page Public Content Access & App Review.",
                        updatedAt = now
                    ),
                    PlatformIntegrationEntity(
                        platform = SocialPlatform.TIKTOK.name,
                        apiName = "TikTok Display API v2",
                        oauthClientId = "",
                        statusLabel = "Credentials Required",
                        isEnabled = false,
                        documentationNote = "Requires approved TikTok Developer Portal Client Key.",
                        updatedAt = now
                    ),
                    PlatformIntegrationEntity(
                        platform = SocialPlatform.TELEGRAM.name,
                        apiName = "Telegram Bot API (Public Channels)",
                        oauthClientId = "",
                        statusLabel = "Credentials Required",
                        isEnabled = false,
                        documentationNote = "Uses public channel @username link verification without user passwords.",
                        updatedAt = now
                    )
                )
            )

            dao.upsertAppSetting(
                AppSettingsEntity("announcement_banner", "Welcome to Sawan Social Boost — Grow Together, Promote Together!", now)
            )
            dao.upsertAppSetting(
                AppSettingsEntity("maintenance_mode", "false", now)
            )
            dao.upsertAppSetting(
                AppSettingsEntity("min_redeem_points", "50", now)
            )
        }
    }
}
