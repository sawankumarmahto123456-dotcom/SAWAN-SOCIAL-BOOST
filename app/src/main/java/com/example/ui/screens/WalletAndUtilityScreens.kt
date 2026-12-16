package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DocumentationGuides
import com.example.data.NotificationEntity
import com.example.data.PlatformIntegrationEntity
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import com.example.data.WalletEntity
import com.example.ui.components.GoldAccentButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.SawanBackground
import com.example.ui.components.SawanTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DeepPurpleContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalPurple

@Composable
fun RewardWalletScreen(
    wallet: WalletEntity?,
    transactions: List<TransactionEntity>,
    isBusy: Boolean,
    bottomBar: @Composable () -> Unit,
    onRedeem: (points: Int, label: String) -> Unit,
    onOpenTransactionHistory: () -> Unit
) {
    val referralEarnings = transactions.filter { it.type == "REFERRAL_REWARD" && it.amount > 0 }.sumOf { it.amount }
    val campaignEarnings = transactions.filter { it.type == "CAMPAIGN_REWARD" && it.amount > 0 }.sumOf { it.amount }

    val redeemOptions = listOf(
        50 to "Featured Creator Spotlight (24h)",
        100 to "Priority Marketplace Boost Pass",
        250 to "Creator Studio Partner Voucher"
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Reward Wallet") },
        bottomBar = bottomBar
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    LuxuryCard(borderColor = LuxuryGold, containerColor = DeepPurpleContainer) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Available Balance", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                                Text("${wallet?.availablePoints ?: 0} PTS", style = MaterialTheme.typography.displayLarge, color = BrightGold)
                            }
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = BrightGold)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Total Points: ${wallet?.totalPoints ?: 0} • Pending: ${wallet?.pendingPoints ?: 0}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text("Total Earned: ${wallet?.earnedPoints ?: 0} • Redeemed: ${wallet?.redeemedPoints ?: 0}", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LuxuryCard(modifier = Modifier.weight(1f)) {
                            Text("$referralEarnings PTS", style = MaterialTheme.typography.headlineMedium, color = EmeraldVerified)
                            Text("Referral Rewards", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                        LuxuryCard(modifier = Modifier.weight(1f)) {
                            Text("$campaignEarnings PTS", style = MaterialTheme.typography.headlineMedium, color = CyanAccent)
                            Text("Campaign Rewards", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                }

                item {
                    Text("Redeem Eligible Rewards", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }

                items(redeemOptions) { (cost, label) ->
                    LuxuryCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(label, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text("Requires $cost available points", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            }
                            OutlinedButton(
                                onClick = { onRedeem(cost, label) },
                                enabled = !isBusy && (wallet?.availablePoints ?: 0) >= cost,
                                border = BorderStroke(1.dp, LuxuryGold),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Default.Redeem, contentDescription = null, tint = BrightGold)
                                Spacer(Modifier.width(6.dp))
                                Text("$cost pts", color = BrightGold)
                            }
                        }
                    }
                }

                item {
                    PurpleGradientButton(
                        text = "View Full Transaction History",
                        icon = Icons.Default.History,
                        onClick = onOpenTransactionHistory,
                        modifier = Modifier.testTag("wallet_open_transactions")
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionHistoryScreen(
    transactions: List<TransactionEntity>,
    onBack: () -> Unit
) {
    var filter by rememberSaveable { mutableStateOf("ALL") }
    val filtered = remember(transactions, filter) {
        if (filter == "ALL") transactions else transactions.filter { it.type == filter }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Transaction History", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("ALL", "REFERRAL_REWARD", "CAMPAIGN_REWARD", "REDEMPTION", "ADMIN_ADJUSTMENT")) { t ->
                            FilterChip(selected = filter == t, onClick = { filter = t }, label = { Text(t.replace('_', ' ')) })
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    item {
                        LuxuryCard {
                            Text("No wallet ledger entries found.", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { tx ->
                        LuxuryCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(tx.description, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    Text("${tx.type} • ${formatTimestamp(tx.createdAt)}", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        if (tx.amount >= 0) "+${tx.amount} pts" else "${tx.amount} pts",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (tx.amount >= 0) EmeraldVerified else AmberPending
                                    )
                                    StatusPill(tx.status, EmeraldVerified)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            SawanTopBar(
                title = "Notifications",
                onBack = onBack,
                actions = {
                    TextButton(onClick = onMarkAllRead) {
                        Icon(Icons.Default.DoneAll, contentDescription = "Mark all read", tint = BrightGold)
                        Spacer(Modifier.width(4.dp))
                        Text("Read All", color = BrightGold)
                    }
                }
            )
        }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (notifications.isEmpty()) {
                    item {
                        LuxuryCard {
                            Text("You have no notifications yet.", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                } else {
                    items(notifications, key = { it.id }) { n ->
                        LuxuryCard(
                            borderColor = if (n.isRead) BorderValue else LuxuryGold.copy(alpha = 0.7f),
                            onClick = { onMarkRead(n.id) }
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatusPill(n.category, if (n.isRead) MutedSlate else BrightGold)
                                Text(formatTimestamp(n.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(n.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(n.message, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                }
            }
        }
    }
}

private val BorderValue = Color(0xFF2B3459)

@Composable
fun SettingsScreen(
    notificationsEnabled: Boolean,
    emailAlertsEnabled: Boolean,
    integrations: List<PlatformIntegrationEntity>,
    onBack: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleEmailAlerts: (Boolean) -> Unit,
    onUpdateIntegration: (platform: String, clientId: String, enabled: Boolean) -> Unit,
    onOpenHelp: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    var editingPlatform by remember { mutableStateOf<PlatformIntegrationEntity?>(null) }
    var clientIdInput by remember { mutableStateOf("") }
    var integrationEnabled by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Settings & APIs", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LuxuryCard {
                        Text("Alert Preferences", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = BrightGold)
                                Spacer(Modifier.width(10.dp))
                                Text("In-App Push Notifications", color = Color.White)
                            }
                            Switch(checked = notificationsEnabled, onCheckedChange = onToggleNotifications)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Email Security & Referral Alerts", color = Color.White)
                            Switch(checked = emailAlertsEnabled, onCheckedChange = onToggleEmailAlerts)
                        }
                    }
                }

                item {
                    Text("Official Platform API Credentials", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        "Configure official OAuth Client IDs for audience analytics. Passwords or unauthorized scrapers are never used.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                }

                items(integrations, key = { it.platform }) { item ->
                    LuxuryCard(
                        onClick = {
                            editingPlatform = item
                            clientIdInput = item.oauthClientId
                            integrationEnabled = item.isEnabled
                        }
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Api, contentDescription = null, tint = CyanAccent)
                                    Spacer(Modifier.width(8.dp))
                                    Text(item.apiName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                }
                                Text(item.documentationNote, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            }
                            StatusPill(item.statusLabel, if (item.isEnabled) EmeraldVerified else AmberPending)
                        }
                    }
                }

                item {
                    OutlinedButton(onClick = onOpenHelp, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Default.Help, contentDescription = null, tint = BrightGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Help, Support & Deployment Guides", color = BrightGold)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onOpenPrivacy, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = BrightGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Privacy Policy & Consent Controls", color = BrightGold)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onOpenTerms, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Default.Gavel, contentDescription = null, tint = BrightGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Terms & Platform Policies", color = BrightGold)
                    }
                    Spacer(Modifier.height(8.dp))
                    GoldAccentButton("Open Admin Portal", icon = Icons.Default.AdminPanelSettings, onClick = onOpenAdmin)
                }
            }
        }
    }

    if (editingPlatform != null) {
        AlertDialog(
            onDismissRequest = { editingPlatform = null },
            title = { Text("Configure ${editingPlatform!!.apiName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(editingPlatform!!.documentationNote, style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = clientIdInput,
                        onValueChange = { clientIdInput = it },
                        label = { Text("Official OAuth Client ID / App ID") },
                        singleLine = true
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Enable Integration")
                        Switch(checked = integrationEnabled, onCheckedChange = { integrationEnabled = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateIntegration(editingPlatform!!.platform, clientIdInput, integrationEnabled)
                    editingPlatform = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingPlatform = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun HelpSupportScreen(
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitTicket: (reason: String, details: String) -> Unit
) {
    val context = LocalContext.current
    var subject by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var activeGuide by rememberSaveable { mutableStateOf("PACKAGING") }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Help, Support & Docs", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LuxuryCard {
                    Text("Contact Creator Support", style = MaterialTheme.typography.titleLarge, color = BrightGold)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Describe your question or issue") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    GoldAccentButton(
                        text = if (isBusy) "Sending..." else "Submit Support Ticket",
                        enabled = !isBusy,
                        onClick = {
                            onSubmitTicket(subject.ifBlank { "Support Inquiry" }, message)
                            subject = ""
                            message = ""
                        }
                    )
                }

                Text("Setup, Security & Packaging Guides", style = MaterialTheme.typography.titleMedium, color = Color.White)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(
                        listOf(
                            "PACKAGING" to "Android & Play Guide",
                            "RULES" to "Firestore Rules",
                            "FUNCTIONS" to "Cloud Functions"
                        )
                    ) { (key, label) ->
                        FilterChip(selected = activeGuide == key, onClick = { activeGuide = key }, label = { Text(label) })
                    }
                }

                val docText = when (activeGuide) {
                    "RULES" -> DocumentationGuides.firestoreRulesTemplate
                    "FUNCTIONS" -> DocumentationGuides.cloudFunctionsTemplate
                    else -> DocumentationGuides.androidBuildAndPlayGuide
                }
                LuxuryCard(borderColor = RoyalPurple.copy(alpha = 0.5f)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(activeGuide, style = MaterialTheme.typography.titleMedium, color = BrightGold)
                        TextButton(onClick = { copyToClipboard(context, activeGuide, docText) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy guide", tint = BrightGold)
                            Spacer(Modifier.width(4.dp))
                            Text("Copy", color = BrightGold)
                        }
                    }
                    Text(docText, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                }
            }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(
    user: UserEntity?,
    onBack: () -> Unit,
    onToggleConsent: (Boolean) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Privacy Policy", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LuxuryCard(borderColor = RoyalPurple) {
                    Text("Privacy & Data Protection", style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "• We only collect account details you provide (name, email, public social links) and local app activity.\n" +
                            "• Passwords are salted and hashed with PBKDF2-HMAC-SHA256.\n" +
                            "• We NEVER collect or store social media account passwords.\n" +
                            "• Profile photos are chosen using Android's zero-permission Photo Picker.\n" +
                            "• You control analytics consent below at any time.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }

                if (user != null) {
                    LuxuryCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Campaign & Referral Analytics Consent", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text("Allow genuine click and conversion tracking for your campaigns.", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            }
                            Switch(checked = user.analyticsConsent, onCheckedChange = onToggleConsent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TermsConditionsScreen(
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Terms & Platform Policy", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LuxuryCard(borderColor = LuxuryGold.copy(alpha = 0.6f)) {
                    Text("SAWAN SOCIAL BOOST — Genuine Growth Policy", style = MaterialTheme.typography.titleLarge, color = BrightGold)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "1. Zero Artificial Engagement: Buying, selling, or automating fake followers, fake likes, fake views, comments, or bot accounts is strictly prohibited.\n\n" +
                            "2. Platform Compliance: All campaigns must comply with Instagram, YouTube, Facebook, TikTok, Telegram, and Google Play Developer Program policies.\n\n" +
                            "3. Referral Integrity: Permanent special team codes (SAWAN2027, ALOK2027, VEER2027, GOLU2027) and creator referral codes may not be abused via self-referrals or duplicate accounts.\n\n" +
                            "4. Wallet Security: Reward balances are calculated strictly by verified rules and cannot be manually altered by users.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}
