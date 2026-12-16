package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.Routes
import com.example.ui.SawanViewModel
import com.example.ui.screens.AdminCampaignManagementScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.AdminReferralManagementScreen
import com.example.ui.screens.AdminReportsFraudScreen
import com.example.ui.screens.AdminRewardManagementScreen
import com.example.ui.screens.AdminUserManagementScreen
import com.example.ui.screens.AnalyticsDashboardScreen
import com.example.ui.screens.CampaignDetailsScreen
import com.example.ui.screens.CreateCampaignScreen
import com.example.ui.screens.EmailVerificationScreen
import com.example.ui.screens.ForgotPasswordScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MyCampaignsScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.screens.MyReferralCodeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.PromotionMarketplaceScreen
import com.example.ui.screens.ReferralDashboardScreen
import com.example.ui.screens.ReferralHistoryScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.RewardWalletScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialAccountsScreen
import com.example.ui.screens.SpecialTeamCodesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TermsConditionsScreen
import com.example.ui.screens.TransactionHistoryScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardNavy
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepPurpleContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SawanSocialBoostTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SawanSocialBoostTheme {
                SawanAppRoot()
            }
        }
    }
}

@Composable
fun SawanAppRoot(vm: SawanViewModel = viewModel()) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val feedback by vm.feedback.collectAsStateWithLifecycle()
    val loggedInUid by vm.loggedInUid.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val currentWallet by vm.currentWallet.collectAsStateWithLifecycle()
    val transactions by vm.userTransactions.collectAsStateWithLifecycle()
    val userReferrals by vm.userReferrals.collectAsStateWithLifecycle()
    val notifications by vm.userNotifications.collectAsStateWithLifecycle()
    val unreadCount by vm.unreadNotificationsCount.collectAsStateWithLifecycle()
    val socialAccounts by vm.userSocialAccounts.collectAsStateWithLifecycle()
    val myCampaigns by vm.myCampaigns.collectAsStateWithLifecycle()
    val marketplaceCampaigns by vm.marketplaceCampaigns.collectAsStateWithLifecycle()
    val specialCodeStats by vm.specialCodeStats.collectAsStateWithLifecycle()
    val rewardRules by vm.rewardRules.collectAsStateWithLifecycle()
    val integrations by vm.platformIntegrations.collectAsStateWithLifecycle()
    val appSettings by vm.appSettings.collectAsStateWithLifecycle()
    val adminCount by vm.adminCount.collectAsStateWithLifecycle()
    val notificationsEnabled by vm.notificationsEnabled.collectAsStateWithLifecycle()
    val emailAlertsEnabled by vm.emailAlertsEnabled.collectAsStateWithLifecycle()

    // Admin streams
    val allUsers by vm.allUsers.collectAsStateWithLifecycle()
    val allReferrals by vm.allReferrals.collectAsStateWithLifecycle()
    val allCampaigns by vm.allCampaigns.collectAsStateWithLifecycle()
    val allWallets by vm.allWallets.collectAsStateWithLifecycle()
    val allTransactions by vm.allTransactions.collectAsStateWithLifecycle()
    val allReports by vm.allReports.collectAsStateWithLifecycle()

    val announcementBanner = appSettings.firstOrNull { it.key == "announcement_banner" }?.value ?: ""

    LaunchedEffect(feedback) {
        val item = feedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(item.message)
        vm.clearFeedback()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBar: @Composable () -> Unit = {
        SawanBottomNavBar(
            currentRoute = currentRoute,
            onNavigate = { route ->
                navController.navigate(route) {
                    popUpTo(Routes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
    }

    Scaffold(
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CardNavy,
                    contentColor = Color.White,
                    actionColor = BrightGold
                )
            }
        }
    ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                // 1. Splash
                composable(Routes.SPLASH) {
                    SplashScreen(
                        loggedInUid = loggedInUid,
                        onNavigateWelcome = {
                            navController.navigate(Routes.WELCOME) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        },
                        onNavigateHome = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                // 2. Welcome
                composable(Routes.WELCOME) {
                    WelcomeScreen(
                        onRegisterClick = { navController.navigate(Routes.REGISTER) },
                        onLoginClick = { navController.navigate(Routes.LOGIN) },
                        onAdminLoginClick = { navController.navigate(Routes.ADMIN_LOGIN) },
                        onViewTerms = { navController.navigate(Routes.TERMS_CONDITIONS) },
                        onViewPrivacy = { navController.navigate(Routes.PRIVACY_POLICY) }
                    )
                }

                // 3. Registration
                composable(Routes.REGISTER) {
                    RegisterScreen(
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onRegister = { name, email, pass, refCode ->
                            vm.register(name, email, pass, refCode) {
                                navController.navigate(Routes.EMAIL_VERIFICATION) {
                                    popUpTo(Routes.WELCOME) { inclusive = false }
                                }
                            }
                        },
                        onGoLogin = { navController.navigate(Routes.LOGIN) },
                        onOpenTerms = { navController.navigate(Routes.TERMS_CONDITIONS) }
                    )
                }

                // 4. Login
                composable(Routes.LOGIN) {
                    LoginScreen(
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onLogin = { email, pass ->
                            vm.login(email, pass) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.WELCOME) { inclusive = true }
                                }
                            }
                        },
                        onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                        onRegister = { navController.navigate(Routes.REGISTER) },
                        onAdminLogin = { navController.navigate(Routes.ADMIN_LOGIN) }
                    )
                }

                // 5. Forgot Password
                composable(Routes.FORGOT_PASSWORD) {
                    ForgotPasswordScreen(
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onRequestCode = { email, onSent -> vm.requestPasswordReset(email, onSent) },
                        onResetPassword = { email, code, newPass ->
                            vm.resetPassword(email, code, newPass) {
                                navController.popBackStack()
                            }
                        }
                    )
                }

                // 6. Email Verification
                composable(Routes.EMAIL_VERIFICATION) {
                    EmailVerificationScreen(
                        user = currentUser,
                        isBusy = isBusy,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Routes.HOME)
                            }
                        },
                        onVerify = { code ->
                            currentUser?.let { u ->
                                vm.verifyEmail(u.uid, code) {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                }
                            }
                        },
                        onResend = {
                            currentUser?.let { vm.resendVerification(it.uid) }
                        }
                    )
                }

                // 7. Home Dashboard
                composable(Routes.HOME) {
                    HomeDashboardScreen(
                        user = currentUser,
                        wallet = currentWallet,
                        referrals = userReferrals,
                        myCampaigns = myCampaigns,
                        transactions = transactions,
                        unreadNotifications = unreadCount,
                        announcementBanner = announcementBanner,
                        bottomBar = bottomBar,
                        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenVerifyEmail = { navController.navigate(Routes.EMAIL_VERIFICATION) },
                        onOpenSpecialCodes = { navController.navigate(Routes.SPECIAL_TEAM_CODES) },
                        onOpenCreateCampaign = { navController.navigate(Routes.CREATE_CAMPAIGN) },
                        onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) },
                        onOpenSocialAccounts = { navController.navigate(Routes.SOCIAL_ACCOUNTS) },
                        onOpenTransactions = { navController.navigate(Routes.TRANSACTIONS) },
                        onOpenMyCampaigns = { navController.navigate(Routes.MY_CAMPAIGNS) },
                        onOpenAdmin = { navController.navigate(Routes.ADMIN_LOGIN) }
                    )
                }

                // 8. My Profile
                composable(Routes.PROFILE) {
                    MyProfileScreen(
                        user = currentUser,
                        isBusy = isBusy,
                        bottomBar = bottomBar,
                        onUpdateProfile = { name, bio, photoUri ->
                            currentUser?.let { vm.updateProfile(it.uid, name, bio, photoUri) }
                        },
                        onOpenEmailVerification = { navController.navigate(Routes.EMAIL_VERIFICATION) },
                        onOpenSocialAccounts = { navController.navigate(Routes.SOCIAL_ACCOUNTS) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onLogout = {
                            vm.logout {
                                navController.navigate(Routes.WELCOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                // 9. Special Team Codes (SAWAN2027, ALOK2027, VEER2027, GOLU2027)
                composable(Routes.SPECIAL_TEAM_CODES) {
                    SpecialTeamCodesScreen(
                        specialStats = specialCodeStats,
                        onBack = { navController.popBackStack() }
                    )
                }

                // 10. My Referral Code
                composable(Routes.MY_REFERRAL_CODE) {
                    MyReferralCodeScreen(
                        user = currentUser,
                        rewardRules = rewardRules,
                        onBack = { navController.popBackStack() },
                        onOpenSpecialCodes = { navController.navigate(Routes.SPECIAL_TEAM_CODES) },
                        onOpenHistory = { navController.navigate(Routes.REFERRAL_HISTORY) }
                    )
                }

                // 11. Referral Dashboard
                composable(Routes.REFERRAL_DASHBOARD) {
                    ReferralDashboardScreen(
                        user = currentUser,
                        referrals = userReferrals,
                        specialStats = specialCodeStats,
                        rewardRules = rewardRules,
                        bottomBar = bottomBar,
                        onOpenMyCode = { navController.navigate(Routes.MY_REFERRAL_CODE) },
                        onOpenSpecialCodes = { navController.navigate(Routes.SPECIAL_TEAM_CODES) },
                        onOpenHistory = { navController.navigate(Routes.REFERRAL_HISTORY) }
                    )
                }

                // 12. Referral History
                composable(Routes.REFERRAL_HISTORY) {
                    ReferralHistoryScreen(
                        referrals = userReferrals,
                        onBack = { navController.popBackStack() }
                    )
                }

                // 13. Promotion Marketplace
                composable(Routes.MARKETPLACE) {
                    PromotionMarketplaceScreen(
                        campaigns = marketplaceCampaigns,
                        bottomBar = bottomBar,
                        onOpenCampaignDetails = { id -> navController.navigate(Routes.campaignDetails(id)) },
                        onCreateCampaign = { navController.navigate(Routes.CREATE_CAMPAIGN) }
                    )
                }

                // 14. Create Campaign
                composable(Routes.CREATE_CAMPAIGN) {
                    CreateCampaignScreen(
                        availablePoints = currentWallet?.availablePoints ?: 0,
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onCreate = { title, platform, url, desc, cat, aud, budget, days, isDraft ->
                            currentUser?.let { u ->
                                vm.createCampaign(u.uid, title, platform, url, desc, cat, aud, budget, days, isDraft) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    )
                }

                // 15. Campaign Details
                composable(
                    route = Routes.CAMPAIGN_DETAILS,
                    arguments = listOf(navArgument("campaignId") { type = NavType.StringType })
                ) { entry ->
                    val campaignId = entry.arguments?.getString("campaignId") ?: ""
                    val campaign by vm.observeCampaign(campaignId).collectAsStateWithLifecycle(null)
                    val participants by vm.observeCampaignParticipants(campaignId).collectAsStateWithLifecycle(emptyList())
                    CampaignDetailsScreen(
                        campaign = campaign,
                        participants = participants,
                        currentUser = currentUser,
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onRecordVisit = { vm.recordCampaignVisit(it) },
                        onParticipate = { id, action, note ->
                            currentUser?.let { vm.participateInCampaign(id, it.uid, action, note) }
                        },
                        onSubmitDraft = { id ->
                            currentUser?.let { vm.submitDraftCampaign(it.uid, id) }
                        },
                        onReportCampaign = { id, reason, details ->
                            currentUser?.let { vm.submitReport(it.uid, "CAMPAIGN", id, reason, details) }
                        }
                    )
                }

                // 16. My Campaigns
                composable(Routes.MY_CAMPAIGNS) {
                    MyCampaignsScreen(
                        campaigns = myCampaigns,
                        onBack = { navController.popBackStack() },
                        onCreateCampaign = { navController.navigate(Routes.CREATE_CAMPAIGN) },
                        onOpenDetails = { id -> navController.navigate(Routes.campaignDetails(id)) }
                    )
                }

                // 17. Social Accounts
                composable(Routes.SOCIAL_ACCOUNTS) {
                    SocialAccountsScreen(
                        accounts = socialAccounts,
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onLinkAccount = { platform, handle, url, onSuccess ->
                            currentUser?.let { vm.linkSocialAccount(it.uid, platform, handle, url, onSuccess) }
                        },
                        onRemoveAccount = { id ->
                            currentUser?.let { vm.removeSocialAccount(it.uid, id) }
                        }
                    )
                }

                // 18. Analytics Dashboard
                composable(Routes.ANALYTICS) {
                    AnalyticsDashboardScreen(
                        referrals = userReferrals,
                        myCampaigns = myCampaigns,
                        integrations = integrations,
                        onBack = { navController.popBackStack() },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                    )
                }

                // 19. Reward Wallet
                composable(Routes.WALLET) {
                    RewardWalletScreen(
                        wallet = currentWallet,
                        transactions = transactions,
                        isBusy = isBusy,
                        bottomBar = bottomBar,
                        onRedeem = { pts, label ->
                            currentUser?.let { vm.redeemWalletPoints(it.uid, pts, label) }
                        },
                        onOpenTransactionHistory = { navController.navigate(Routes.TRANSACTIONS) }
                    )
                }

                // 20. Transaction History
                composable(Routes.TRANSACTIONS) {
                    TransactionHistoryScreen(
                        transactions = transactions,
                        onBack = { navController.popBackStack() }
                    )
                }

                // 21. Notifications
                composable(Routes.NOTIFICATIONS) {
                    NotificationsScreen(
                        notifications = notifications,
                        onBack = { navController.popBackStack() },
                        onMarkAllRead = { currentUser?.let { vm.markAllNotificationsRead(it.uid) } },
                        onMarkRead = { id -> vm.markNotificationRead(id) }
                    )
                }

                // 22. Settings
                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        notificationsEnabled = notificationsEnabled,
                        emailAlertsEnabled = emailAlertsEnabled,
                        integrations = integrations,
                        onBack = { navController.popBackStack() },
                        onToggleNotifications = { vm.setNotificationsPref(it) },
                        onToggleEmailAlerts = { vm.setEmailAlertsPref(it) },
                        onUpdateIntegration = { platform, clientId, enabled ->
                            vm.updatePlatformIntegration(currentUser?.uid, platform, clientId, enabled)
                        },
                        onOpenHelp = { navController.navigate(Routes.HELP_SUPPORT) },
                        onOpenPrivacy = { navController.navigate(Routes.PRIVACY_POLICY) },
                        onOpenTerms = { navController.navigate(Routes.TERMS_CONDITIONS) },
                        onOpenAdmin = { navController.navigate(Routes.ADMIN_LOGIN) }
                    )
                }

                // 23. Help & Support
                composable(Routes.HELP_SUPPORT) {
                    HelpSupportScreen(
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onSubmitTicket = { reason, details ->
                            currentUser?.let {
                                vm.submitReport(it.uid, "SUPPORT", "help_desk", reason, details)
                            }
                        }
                    )
                }

                // 24. Privacy Policy
                composable(Routes.PRIVACY_POLICY) {
                    PrivacyPolicyScreen(
                        user = currentUser,
                        onBack = { navController.popBackStack() },
                        onToggleConsent = { consent ->
                            currentUser?.let { vm.updateAnalyticsConsent(it.uid, consent) }
                        }
                    )
                }

                // 25. Terms & Conditions
                composable(Routes.TERMS_CONDITIONS) {
                    TermsConditionsScreen(onBack = { navController.popBackStack() })
                }

                // 26. Admin Login
                composable(Routes.ADMIN_LOGIN) {
                    AdminLoginScreen(
                        adminCount = adminCount,
                        currentUser = currentUser,
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onClaimFirstAdmin = { name, email, pass ->
                            vm.claimFirstAdmin(name, email, pass) {
                                navController.navigate(Routes.ADMIN_DASHBOARD) {
                                    popUpTo(Routes.ADMIN_LOGIN) { inclusive = true }
                                }
                            }
                        },
                        onAdminLogin = { email, pass ->
                            vm.adminLogin(email, pass) {
                                navController.navigate(Routes.ADMIN_DASHBOARD) {
                                    popUpTo(Routes.ADMIN_LOGIN) { inclusive = true }
                                }
                            }
                        },
                        onEnterDashboardDirectly = {
                            navController.navigate(Routes.ADMIN_DASHBOARD) {
                                popUpTo(Routes.ADMIN_LOGIN) { inclusive = true }
                            }
                        }
                    )
                }

                // 27. Admin Dashboard
                composable(Routes.ADMIN_DASHBOARD) {
                    AdminDashboardScreen(
                        users = allUsers,
                        referrals = allReferrals,
                        campaigns = allCampaigns,
                        reports = allReports,
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onOpenUsers = { navController.navigate(Routes.ADMIN_USERS) },
                        onOpenReferrals = { navController.navigate(Routes.ADMIN_REFERRALS) },
                        onOpenCampaigns = { navController.navigate(Routes.ADMIN_CAMPAIGNS) },
                        onOpenRewards = { navController.navigate(Routes.ADMIN_REWARDS) },
                        onOpenReports = { navController.navigate(Routes.ADMIN_REPORTS) },
                        onPostAnnouncement = { title, msg ->
                            currentUser?.let { vm.adminPostAnnouncement(it.uid, title, msg) }
                        }
                    )
                }

                // 28. Admin User Management
                composable(Routes.ADMIN_USERS) {
                    AdminUserManagementScreen(
                        users = allUsers,
                        currentAdminUid = currentUser?.uid ?: "",
                        onBack = { navController.popBackStack() },
                        onToggleSuspend = { targetUid ->
                            currentUser?.let { vm.adminToggleUserSuspension(it.uid, targetUid) }
                        },
                        onToggleRole = { targetUid ->
                            currentUser?.let { vm.adminToggleUserRole(it.uid, targetUid) }
                        }
                    )
                }

                // 29. Admin Referral Management
                composable(Routes.ADMIN_REFERRALS) {
                    AdminReferralManagementScreen(
                        referrals = allReferrals,
                        specialStats = specialCodeStats,
                        onBack = { navController.popBackStack() },
                        onResolveReferral = { id, approve ->
                            currentUser?.let { vm.adminResolveReferral(it.uid, id, approve) }
                        },
                        onToggleSpecialCode = { code ->
                            currentUser?.let { vm.adminToggleSpecialCode(it.uid, code) }
                        }
                    )
                }

                // 30. Admin Campaign Management
                composable(Routes.ADMIN_CAMPAIGNS) {
                    AdminCampaignManagementScreen(
                        campaigns = allCampaigns,
                        onBack = { navController.popBackStack() },
                        onUpdateStatus = { id, status, reason ->
                            currentUser?.let { vm.adminUpdateCampaignStatus(it.uid, id, status, reason) }
                        }
                    )
                }

                // 31. Admin Reward Management
                composable(Routes.ADMIN_REWARDS) {
                    AdminRewardManagementScreen(
                        rules = rewardRules,
                        wallets = allWallets,
                        transactions = allTransactions,
                        users = allUsers,
                        onBack = { navController.popBackStack() },
                        onUpdateRule = { key, pts, enabled ->
                            currentUser?.let { vm.adminUpdateRewardRule(it.uid, key, pts, enabled) }
                        },
                        onAdjustWallet = { targetUid, delta, reason ->
                            currentUser?.let { vm.adminAdjustWallet(it.uid, targetUid, delta, reason) }
                        }
                    )
                }

                // 32. Admin Reports & Fraud Detection
                composable(Routes.ADMIN_REPORTS) {
                    AdminReportsFraudScreen(
                        reports = allReports,
                        referrals = allReferrals,
                        onBack = { navController.popBackStack() },
                        onResolveReport = { id, status ->
                            currentUser?.let { vm.adminResolveReport(it.uid, id, status) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SawanBottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Triple(Routes.HOME, "Home", Icons.Default.Home),
        Triple(Routes.MARKETPLACE, "Promote", Icons.Default.Campaign),
        Triple(Routes.REFERRAL_DASHBOARD, "Referrals", Icons.Default.GroupAdd),
        Triple(Routes.WALLET, "Wallet", Icons.Default.AccountBalanceWallet),
        Triple(Routes.PROFILE, "Profile", Icons.Default.Person)
    )
    NavigationBar(
        containerColor = CardNavy,
        windowInsets = WindowInsets.navigationBars
    ) {
        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = { onNavigate(route) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BrightGold,
                    selectedTextColor = BrightGold,
                    indicatorColor = DeepPurpleContainer,
                    unselectedIconColor = MutedSlate,
                    unselectedTextColor = MutedSlate
                )
            )
        }
    }
}
