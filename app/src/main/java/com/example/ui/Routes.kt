package com.example.ui

object Routes {
    // 1-6: Onboarding & Auth
    const val SPLASH = "route_splash"
    const val WELCOME = "route_welcome"
    const val REGISTER = "route_register"
    const val LOGIN = "route_login"
    const val FORGOT_PASSWORD = "route_forgot_password"
    const val EMAIL_VERIFICATION = "route_email_verification"

    // 7-12: Dashboard, Profile & Referrals
    const val HOME = "route_home"
    const val PROFILE = "route_profile"
    const val SPECIAL_TEAM_CODES = "route_special_team_codes"
    const val MY_REFERRAL_CODE = "route_my_referral_code"
    const val REFERRAL_DASHBOARD = "route_referral_dashboard"
    const val REFERRAL_HISTORY = "route_referral_history"

    // 13-18: Promotion Marketplace, Campaigns & Analytics
    const val MARKETPLACE = "route_marketplace"
    const val CREATE_CAMPAIGN = "route_create_campaign"
    const val CAMPAIGN_DETAILS = "route_campaign_details/{campaignId}"
    fun campaignDetails(campaignId: String) = "route_campaign_details/$campaignId"
    const val MY_CAMPAIGNS = "route_my_campaigns"
    const val SOCIAL_ACCOUNTS = "route_social_accounts"
    const val ANALYTICS = "route_analytics"

    // 19-25: Wallet, Notifications, Settings & Legal/Support
    const val WALLET = "route_wallet"
    const val TRANSACTIONS = "route_transactions"
    const val NOTIFICATIONS = "route_notifications"
    const val SETTINGS = "route_settings"
    const val HELP_SUPPORT = "route_help_support"
    const val PRIVACY_POLICY = "route_privacy_policy"
    const val TERMS_CONDITIONS = "route_terms_conditions"

    // 26-32: Admin Console
    const val ADMIN_LOGIN = "route_admin_login"
    const val ADMIN_DASHBOARD = "route_admin_dashboard"
    const val ADMIN_USERS = "route_admin_users"
    const val ADMIN_REFERRALS = "route_admin_referrals"
    const val ADMIN_CAMPAIGNS = "route_admin_campaigns"
    const val ADMIN_REWARDS = "route_admin_rewards"
    const val ADMIN_REPORTS = "route_admin_reports"
}
