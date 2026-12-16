package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CampaignEntity
import com.example.data.CampaignStatus
import com.example.data.ReferralEntity
import com.example.data.SocialPlatform
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.data.WalletEntity
import com.example.ui.components.GoldAccentButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PlatformBadge
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.ReferralCodeActionRow
import com.example.ui.components.SawanBackground
import com.example.ui.components.SawanTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BorderNavy
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardNavy
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DeepPurpleContainer
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalPurple

@Composable
fun HomeDashboardScreen(
    user: UserEntity?,
    wallet: WalletEntity?,
    referrals: List<ReferralEntity>,
    myCampaigns: List<CampaignEntity>,
    transactions: List<TransactionEntity>,
    unreadNotifications: Int,
    announcementBanner: String,
    bottomBar: @Composable () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVerifyEmail: () -> Unit,
    onOpenSpecialCodes: () -> Unit,
    onOpenCreateCampaign: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenSocialAccounts: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenMyCampaigns: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val context = LocalContext.current
    val activeCount = myCampaigns.count { it.status in listOf(CampaignStatus.APPROVED.name, CampaignStatus.ACTIVE.name) }
    val completedCount = myCampaigns.count { it.status == CampaignStatus.COMPLETED.name }
    val verifiedRefs = referrals.count { it.status == "VERIFIED" }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = bottomBar
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            UserAvatarImage(user?.profileImageUri, sizeDp = 48)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Welcome, ${user?.fullName ?: "Creator"}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "GROW TOGETHER, PROMOTE TOGETHER.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrightGold
                                )
                            }
                        }
                        Row {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("home_notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotifications > 0) {
                                            Badge(containerColor = LuxuryGold) {
                                                Text(unreadNotifications.toString(), color = Color.Black)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = BrightGold)
                                }
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("home_settings_button")
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = BrightGold)
                            }
                        }
                    }
                }

                if (announcementBanner.isNotBlank()) {
                    item {
                        LuxuryCard(
                            borderColor = LuxuryGold.copy(alpha = 0.5f),
                            containerColor = DeepPurpleContainer
                        ) {
                            Text("Platform Announcement", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                            Spacer(Modifier.height(4.dp))
                            Text(announcementBanner, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                    }
                }

                if (user != null && !user.emailVerified) {
                    item {
                        LuxuryCard(borderColor = AmberPending, onClick = onOpenVerifyEmail) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = AmberPending)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Email Verification Pending", style = MaterialTheme.typography.titleMedium, color = AmberPending)
                                    Text("Tap to enter code ${user.verificationCode} & unlock referral rewards.", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                                }
                            }
                        }
                    }
                }

                // Hero Wallet & Points Summary
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(RoyalPurple, ElectricViolet, Color(0xFF31105C))))
                            .border(1.dp, LuxuryGold.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Available Reward Balance", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                                    Text(
                                        "${wallet?.availablePoints ?: 0} PTS",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = BrightGold
                                    )
                                }
                                StatusPill("Pending: ${wallet?.pendingPoints ?: 0} pts", BrightGold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MiniMetricChip("Referrals", "${referrals.size} ($verifiedRefs verified)", Modifier.weight(1f))
                                MiniMetricChip("Active", "$activeCount campaigns", Modifier.weight(1f))
                                MiniMetricChip("Completed", "$completedCount done", Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Personal Referral Code Card
                if (user != null) {
                    item {
                        LuxuryCard(borderColor = LuxuryGold.copy(alpha = 0.45f)) {
                            Text("Your Personal Referral Code", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            ReferralCodeActionRow(
                                code = user.referralCode,
                                context = context,
                                shareMessage = "Join me on Sawan Social Boost! Use my referral code ${user.referralCode} when signing up. Grow Together, Promote Together!"
                            )
                        }
                    }
                }

                // Special Team Codes Highlight Banner
                item {
                    LuxuryCard(
                        borderColor = LuxuryGold,
                        containerColor = Color(0xFF1A142D),
                        onClick = onOpenSpecialCodes
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Stars, contentDescription = null, tint = BrightGold, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("SAWAN TEAM SPECIAL CODES", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                                Text(
                                    "SAWAN2027 • ALOK2027 • VEER2027 • GOLU2027",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                            Text("View", color = BrightGold, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Quick Actions Grid
                item {
                    Text("Creator Studio Actions", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickTile("New Campaign", Icons.Default.AddCircle, BrightGold, Modifier.weight(1f), onOpenCreateCampaign)
                        QuickTile("My Campaigns", Icons.Default.Campaign, CyanAccent, Modifier.weight(1f), onOpenMyCampaigns)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickTile("Analytics", Icons.Default.Analytics, EmeraldVerified, Modifier.weight(1f), onOpenAnalytics)
                        QuickTile("Social Links", Icons.Default.Groups, RoyalPurple, Modifier.weight(1f), onOpenSocialAccounts)
                    }
                }

                // Supported Social Platforms Strip
                item {
                    Text("Supported Platforms", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SocialPlatform.entries) { platform ->
                            PlatformBadge(platform = platform)
                        }
                    }
                }

                // Recent Transactions
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Wallet Activity", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        TextButton(onClick = onOpenTransactions) {
                            Text("See All", color = BrightGold)
                        }
                    }
                    if (transactions.isEmpty()) {
                        LuxuryCard {
                            Text("No transactions yet. Verify your email, refer creators, or share campaigns to earn points.", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                }

                items(transactions.take(3), key = { it.id }) { tx ->
                    LuxuryCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(tx.description, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                Text(formatTimestamp(tx.createdAt), style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            }
                            Text(
                                text = if (tx.amount >= 0) "+${tx.amount} pts" else "${tx.amount} pts",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (tx.amount >= 0) EmeraldVerified else AmberPending
                            )
                        }
                    }
                }

                // Admin Shortcut
                item {
                    OutlinedButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("home_admin_button"),
                        border = BorderStroke(1.dp, BorderNavy),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (user?.role == UserRole.ADMIN.name) "Open Admin Console" else "Admin Portal Login",
                            color = BrightGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniMetricChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.28f))
            .padding(10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
        Text(value, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
    }
}

@Composable
private fun QuickTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LuxuryCard(modifier = modifier, borderColor = accent.copy(alpha = 0.35f), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
    }
}

@Composable
fun UserAvatarImage(uriString: String?, sizeDp: Int) {
    if (!uriString.isNullOrBlank()) {
        AsyncImage(
            model = uriString,
            contentDescription = "Profile photo",
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .border(1.5.dp, LuxuryGold, CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.img_brand_emblem_1797417336658),
            contentDescription = "Default creator avatar",
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .border(1.5.dp, LuxuryGold, CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun MyProfileScreen(
    user: UserEntity?,
    isBusy: Boolean,
    bottomBar: @Composable () -> Unit,
    onUpdateProfile: (fullName: String, bio: String, photoUri: String?) -> Unit,
    onOpenEmailVerification: () -> Unit,
    onOpenSocialAccounts: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    var fullName by rememberSaveable(user?.uid) { mutableStateOf(user?.fullName ?: "") }
    var bio by rememberSaveable(user?.uid) { mutableStateOf(user?.bio ?: "") }
    var selectedPhotoUri by rememberSaveable(user?.uid) { mutableStateOf(user?.profileImageUri) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri.toString()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("My Profile") },
        bottomBar = bottomBar
    ) { padding ->
        SawanBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LuxuryCard(borderColor = LuxuryGold.copy(alpha = 0.5f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            UserAvatarImage(selectedPhotoUri, sizeDp = 72)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(user?.fullName ?: "", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text(user?.email ?: "", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(user?.accountStatus ?: "ACTIVE", EmeraldVerified)
                                StatusPill(
                                    if (user?.emailVerified == true) "Verified" else "Unverified",
                                    if (user?.emailVerified == true) EmeraldVerified else AmberPending
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = BrightGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Change Profile Photo (Android Photo Picker)", color = BrightGold)
                    }
                }

                if (user?.emailVerified == false) {
                    GoldAccentButton(
                        text = "Verify Email Address Now",
                        onClick = onOpenEmailVerification,
                        icon = Icons.Default.Verified
                    )
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Creator Bio & Niche") },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("profile_bio_input")
                )

                PurpleGradientButton(
                    text = if (isBusy) "Saving..." else "Save Profile Changes",
                    enabled = !isBusy,
                    onClick = { onUpdateProfile(fullName, bio, selectedPhotoUri) },
                    modifier = Modifier.testTag("profile_save_button")
                )

                LuxuryCard {
                    Text("Personal Referral Code: ${user?.referralCode ?: "-"}", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    if (!user?.referredByCode.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Referred By: ${user?.referredByCode}", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onOpenSocialAccounts,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Social Accounts", color = BrightGold)
                    }
                    OutlinedButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Settings", color = BrightGold)
                    }
                }

                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert.copy(alpha = 0.2f), contentColor = CrimsonAlert),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("profile_logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Secure Logout")
                }
            }
        }
    }
}
