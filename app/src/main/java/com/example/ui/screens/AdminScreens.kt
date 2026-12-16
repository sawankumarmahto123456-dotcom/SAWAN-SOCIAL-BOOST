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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AccountStatus
import com.example.data.CampaignEntity
import com.example.data.CampaignStatus
import com.example.data.ReferralEntity
import com.example.data.ReferralStatus
import com.example.data.ReportEntity
import com.example.data.RewardRuleEntity
import com.example.data.SpecialCodeStats
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.data.WalletEntity
import com.example.ui.components.GoldAccentButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.SawanBackground
import com.example.ui.components.SawanTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DeepPurpleContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalPurple

@Composable
fun AdminLoginScreen(
    adminCount: Int,
    currentUser: UserEntity?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onClaimFirstAdmin: (fullName: String, email: String, password: String) -> Unit,
    onAdminLogin: (email: String, password: String) -> Unit,
    onEnterDashboardDirectly: () -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Admin Portal", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (currentUser?.role == UserRole.ADMIN.name) {
                    LuxuryCard(borderColor = EmeraldVerified) {
                        Text("Authenticated as Admin", style = MaterialTheme.typography.titleLarge, color = EmeraldVerified)
                        Text("${currentUser.fullName} (${currentUser.email})", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Spacer(Modifier.height(12.dp))
                        GoldAccentButton("Enter Admin Dashboard", onClick = onEnterDashboardDirectly)
                    }
                } else {
                    LuxuryCard(borderColor = LuxuryGold, containerColor = DeepPurpleContainer) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = BrightGold)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                if (adminCount == 0) "First-Run Admin Setup" else "Authorized Admin Sign In",
                                style = MaterialTheme.typography.titleLarge,
                                color = BrightGold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (adminCount == 0) {
                                "No administrator exists yet. Claim the primary admin account using a new email/password or your existing registered account credentials."
                            } else {
                                "Enter authorized administrator credentials to access user, referral, campaign, reward, and fraud controls."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }

                    if (adminCount == 0) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Admin Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("admin_claim_name")
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Admin Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_login_email")
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Admin Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_login_password")
                    )

                    GoldAccentButton(
                        text = if (isBusy) "Verifying..." else if (adminCount == 0) "Claim Admin Account" else "Sign In as Admin",
                        enabled = !isBusy,
                        onClick = {
                            if (adminCount == 0) onClaimFirstAdmin(fullName, email, password)
                            else onAdminLogin(email, password)
                        },
                        modifier = Modifier.testTag("admin_login_submit")
                    )
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    users: List<UserEntity>,
    referrals: List<ReferralEntity>,
    campaigns: List<CampaignEntity>,
    reports: List<ReportEntity>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onOpenUsers: () -> Unit,
    onOpenReferrals: () -> Unit,
    onOpenCampaigns: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenReports: () -> Unit,
    onPostAnnouncement: (title: String, message: String) -> Unit
) {
    var annTitle by rememberSaveable { mutableStateOf("") }
    var annMessage by rememberSaveable { mutableStateOf("") }
    val pendingCampaigns = campaigns.count { it.status == CampaignStatus.PENDING_REVIEW.name }
    val openReports = reports.count { it.status == "OPEN" }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Admin Dashboard", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LuxuryCard(modifier = Modifier.weight(1f)) {
                            Text("${users.size}", style = MaterialTheme.typography.headlineLarge, color = BrightGold)
                            Text("Total Users", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                        LuxuryCard(modifier = Modifier.weight(1f)) {
                            Text("${referrals.size}", style = MaterialTheme.typography.headlineLarge, color = EmeraldVerified)
                            Text("Referrals", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                        LuxuryCard(modifier = Modifier.weight(1f)) {
                            Text("$pendingCampaigns", style = MaterialTheme.typography.headlineLarge, color = AmberPending)
                            Text("Pending Ads", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                }

                item {
                    AdminMenuCard("User Management", "${users.size} creators • Suspend or promote roles", Icons.Default.Group, BrightGold, onOpenUsers)
                }
                item {
                    AdminMenuCard("Referral & Team Codes", "Verify referrals & manage SAWAN2027/ALOK2027/VEER2027/GOLU2027", Icons.Default.Share, EmeraldVerified, onOpenReferrals)
                }
                item {
                    AdminMenuCard("Campaign Moderation", "$pendingCampaigns awaiting approval", Icons.Default.Campaign, CyanAccent, onOpenCampaigns)
                }
                item {
                    AdminMenuCard("Reward Rules & Ledger", "Configure referral bonus points & audit wallets", Icons.Default.MonetizationOn, RoyalPurple, onOpenRewards)
                }
                item {
                    AdminMenuCard("Reports & Fraud Detection", "$openReports open reports & anti-abuse signals", Icons.Default.Report, CrimsonAlert, onOpenReports)
                }

                item {
                    LuxuryCard(borderColor = LuxuryGold.copy(alpha = 0.5f)) {
                        Text("Broadcast App Announcement", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = annTitle,
                            onValueChange = { annTitle = it },
                            label = { Text("Announcement Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = annMessage,
                            onValueChange = { annMessage = it },
                            label = { Text("Message to all creators") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        PurpleGradientButton(
                            text = if (isBusy) "Sending..." else "Publish Announcement",
                            enabled = !isBusy,
                            onClick = {
                                onPostAnnouncement(annTitle, annMessage)
                                annTitle = ""
                                annMessage = ""
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMenuCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    LuxuryCard(borderColor = accent.copy(alpha = 0.4f), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = accent)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
            }
            Text("Open", color = BrightGold, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun AdminUserManagementScreen(
    users: List<UserEntity>,
    currentAdminUid: String,
    onBack: () -> Unit,
    onToggleSuspend: (String) -> Unit,
    onToggleRole: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(users, query) {
        if (query.isBlank()) users else users.filter {
            it.fullName.contains(query, ignoreCase = true) || it.email.contains(query, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("User Management", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Search users by name or email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                items(filtered, key = { it.uid }) { u ->
                    val suspended = u.accountStatus == AccountStatus.SUSPENDED.name
                    LuxuryCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(u.fullName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(u.email, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                                Text("Code: ${u.referralCode} • Role: ${u.role}", style = MaterialTheme.typography.labelSmall, color = BrightGold)
                            }
                            StatusPill(u.accountStatus, if (suspended) CrimsonAlert else EmeraldVerified)
                        }
                        if (u.uid != currentAdminUid) {
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onToggleSuspend(u.uid) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(if (suspended) "Reactivate" else "Suspend", color = if (suspended) EmeraldVerified else CrimsonAlert)
                                }
                                OutlinedButton(
                                    onClick = { onToggleRole(u.uid) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(if (u.role == UserRole.ADMIN.name) "Make Creator" else "Make Admin", color = BrightGold)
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
fun AdminReferralManagementScreen(
    referrals: List<ReferralEntity>,
    specialStats: List<SpecialCodeStats>,
    onBack: () -> Unit,
    onResolveReferral: (referralId: String, approve: Boolean) -> Unit,
    onToggleSpecialCode: (code: String) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Referral Management", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("SAWAN TEAM SPECIAL CODES", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                }
                items(specialStats, key = { it.codeEntity.code }) { stat ->
                    LuxuryCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(stat.codeEntity.code, style = MaterialTheme.typography.titleMedium, color = BrightGold)
                                Text("${stat.totalRegistrations} total • ${stat.verifiedReferrals} verified • ${stat.eligibleRewardPoints} pts", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            }
                            Switch(
                                checked = stat.codeEntity.isActive,
                                onCheckedChange = { onToggleSpecialCode(stat.codeEntity.code) }
                            )
                        }
                    }
                }

                item {
                    Text("All Referral Records (${referrals.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                items(referrals, key = { it.id }) { ref ->
                    LuxuryCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text("${ref.referredName} -> ${ref.referrerCode}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text("${ref.referredEmail} • ${ref.rewardPoints} pts", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            }
                            StatusPill(
                                ref.status,
                                when (ReferralStatus.fromRaw(ref.status)) {
                                    ReferralStatus.VERIFIED -> EmeraldVerified
                                    ReferralStatus.PENDING -> AmberPending
                                    ReferralStatus.REJECTED -> CrimsonAlert
                                }
                            )
                        }
                        if (ref.status == ReferralStatus.PENDING.name) {
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onResolveReferral(ref.id, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Verify")
                                }
                                OutlinedButton(
                                    onClick = { onResolveReferral(ref.id, false) },
                                    border = BorderStroke(1.dp, CrimsonAlert),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = CrimsonAlert)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reject", color = CrimsonAlert)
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
fun AdminCampaignManagementScreen(
    campaigns: List<CampaignEntity>,
    onBack: () -> Unit,
    onUpdateStatus: (campaignId: String, status: CampaignStatus, reason: String) -> Unit
) {
    var rejectTargetId by remember { mutableStateOf<String?>(null) }
    var rejectReason by remember { mutableStateOf("Does not meet public profile guidelines") }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Campaign Moderation", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (campaigns.isEmpty()) {
                    item {
                        LuxuryCard { Text("No campaigns submitted yet.", color = MutedSlate) }
                    }
                } else {
                    items(campaigns, key = { it.id }) { cmp ->
                        LuxuryCard {
                            Text(cmp.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("${cmp.platform} • By ${cmp.ownerName} • Status: ${cmp.status}", style = MaterialTheme.typography.bodyMedium, color = BrightGold)
                            Text(cmp.publicUrl, style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (cmp.status == CampaignStatus.PENDING_REVIEW.name || cmp.status == CampaignStatus.DRAFT.name) {
                                    Button(
                                        onClick = { onUpdateStatus(cmp.id, CampaignStatus.ACTIVE, "") },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Approve & Activate") }
                                    OutlinedButton(
                                        onClick = { rejectTargetId = cmp.id },
                                        border = BorderStroke(1.dp, CrimsonAlert),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Reject", color = CrimsonAlert) }
                                } else if (cmp.status == CampaignStatus.ACTIVE.name || cmp.status == CampaignStatus.APPROVED.name) {
                                    OutlinedButton(
                                        onClick = { onUpdateStatus(cmp.id, CampaignStatus.COMPLETED, "") },
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) { Text("Mark Completed", color = BrightGold) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (rejectTargetId != null) {
        AlertDialog(
            onDismissRequest = { rejectTargetId = null },
            title = { Text("Reject Campaign") },
            text = {
                OutlinedTextField(
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    label = { Text("Rejection Reason") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateStatus(rejectTargetId!!, CampaignStatus.REJECTED, rejectReason)
                    rejectTargetId = null
                }) { Text("Reject") }
            },
            dismissButton = {
                TextButton(onClick = { rejectTargetId = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AdminRewardManagementScreen(
    rules: List<RewardRuleEntity>,
    wallets: List<WalletEntity>,
    transactions: List<TransactionEntity>,
    users: List<UserEntity>,
    onBack: () -> Unit,
    onUpdateRule: (ruleKey: String, newPoints: Int, enabled: Boolean) -> Unit,
    onAdjustWallet: (targetUid: String, deltaPoints: Int, reason: String) -> Unit
) {
    var editingRule by remember { mutableStateOf<RewardRuleEntity?>(null) }
    var rulePointsText by remember { mutableStateOf("10") }
    var ruleEnabled by remember { mutableStateOf(true) }

    var selectedUserUid by rememberSaveable { mutableStateOf(users.firstOrNull()?.uid ?: "") }
    var deltaText by rememberSaveable { mutableStateOf("25") }
    var adjustReason by rememberSaveable { mutableStateOf("Creator milestone bonus") }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Reward Management", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Configurable Reward Rules", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                }
                items(rules, key = { it.ruleKey }) { rule ->
                    LuxuryCard(
                        onClick = {
                            editingRule = rule
                            rulePointsText = rule.pointsValue.toString()
                            ruleEnabled = rule.isEnabled
                        }
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(rule.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(rule.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            }
                            StatusPill("${rule.pointsValue} pts", if (rule.isEnabled) EmeraldVerified else MutedSlate)
                        }
                    }
                }

                if (users.isNotEmpty()) {
                    item {
                        LuxuryCard(borderColor = RoyalPurple) {
                            Text("Admin Wallet Credit / Audit Adjustment", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            Text("Target User: ${users.firstOrNull { it.uid == selectedUserUid }?.email ?: users.first().email}", style = MaterialTheme.typography.bodyMedium, color = BrightGold)
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = deltaText,
                                onValueChange = { deltaText = it },
                                label = { Text("Points Delta (e.g. 25 or -10)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = adjustReason,
                                onValueChange = { adjustReason = it },
                                label = { Text("Audit Reason") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            GoldAccentButton(
                                text = "Apply Secure Ledger Adjustment",
                                onClick = {
                                    val uid = selectedUserUid.ifBlank { users.first().uid }
                                    onAdjustWallet(uid, deltaText.toIntOrNull() ?: 0, adjustReason)
                                }
                            )
                        }
                    }
                }

                item {
                    Text("Recent Global Transactions (${transactions.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                items(transactions.take(15), key = { it.id }) { tx ->
                    LuxuryCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(tx.description, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                Text("${tx.type} • ${formatTimestamp(tx.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            }
                            Text("${tx.amount} pts", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                        }
                    }
                }
            }
        }
    }

    if (editingRule != null) {
        AlertDialog(
            onDismissRequest = { editingRule = null },
            title = { Text("Edit ${editingRule!!.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rulePointsText,
                        onValueChange = { rulePointsText = it.filter(Char::isDigit) },
                        label = { Text("Points Value") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Rule Enabled")
                        Switch(checked = ruleEnabled, onCheckedChange = { ruleEnabled = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateRule(editingRule!!.ruleKey, rulePointsText.toIntOrNull() ?: 10, ruleEnabled)
                    editingRule = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingRule = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AdminReportsFraudScreen(
    reports: List<ReportEntity>,
    referrals: List<ReferralEntity>,
    onBack: () -> Unit,
    onResolveReport: (reportId: String, status: String) -> Unit
) {
    val unverifiedBurstCount = referrals.count { it.status == ReferralStatus.PENDING.name }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Reports & Fraud Monitor", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LuxuryCard(borderColor = AmberPending) {
                        Text("Automated Fraud Signals", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "• Self-referrals & duplicate emails: Automatically blocked.\n" +
                                "• Pending unverified referrals queued: $unverifiedBurstCount.\n" +
                                "• Duplicate campaign participation claims: Blocked by unique index.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }

                item {
                    Text("User Reports & Support Tickets (${reports.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }

                if (reports.isEmpty()) {
                    item {
                        LuxuryCard { Text("No reports filed yet.", color = MutedSlate) }
                    }
                } else {
                    items(reports, key = { it.id }) { r ->
                        LuxuryCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${r.targetType}: ${r.reason}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                StatusPill(r.status, if (r.status == "OPEN") CrimsonAlert else EmeraldVerified)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(r.details, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            Text("Reporter: ${r.reporterName} • ${formatTimestamp(r.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            if (r.status == "OPEN") {
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onResolveReport(r.id, "RESOLVED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Resolve") }
                                    OutlinedButton(
                                        onClick = { onResolveReport(r.id, "DISMISSED") },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Dismiss", color = MutedSlate) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
