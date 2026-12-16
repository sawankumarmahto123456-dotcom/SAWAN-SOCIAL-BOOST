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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.data.ReferralEntity
import com.example.data.ReferralStatus
import com.example.data.RewardRuleEntity
import com.example.data.SpecialCodeStats
import com.example.data.UserEntity
import com.example.ui.components.GoldAccentButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.ReferralCodeActionRow
import com.example.ui.components.SawanBackground
import com.example.ui.components.SawanTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepPurpleContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalPurple

@Composable
fun SpecialTeamCodesScreen(
    specialStats: List<SpecialCodeStats>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedCode by rememberSaveable { mutableStateOf("SAWAN2027") }
    val activeStats = specialStats.firstOrNull { it.codeEntity.code == selectedCode } ?: specialStats.firstOrNull()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Sawan Team Special Codes", onBack = onBack) }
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
                    LuxuryCard(borderColor = LuxuryGold, containerColor = DeepPurpleContainer) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Stars, contentDescription = null, tint = BrightGold, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("SAWAN TEAM SPECIAL CODES", style = MaterialTheme.typography.titleLarge, color = BrightGold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Four permanent official codes with dedicated tracking dashboards, anti-abuse protection, and automatic verification.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }

                // Selector Chips for the 4 permanent codes
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(specialStats, key = { it.codeEntity.code }) { stat ->
                            val code = stat.codeEntity.code
                            val isSelected = activeStats?.codeEntity?.code == code
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCode = code },
                                label = { Text(code) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LuxuryGold,
                                    selectedLabelColor = Color.Black
                                ),
                                modifier = Modifier.testTag("special_chip_$code")
                            )
                        }
                    }
                }

                // Separate tracking dashboard for the selected special code
                if (activeStats != null) {
                    val code = activeStats.codeEntity.code
                    item {
                        LuxuryCard(borderColor = LuxuryGold.copy(alpha = 0.7f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(code, style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                                    Text(
                                        "${activeStats.codeEntity.teamMemberName} • ${activeStats.codeEntity.badgeTitle}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSlate
                                    )
                                }
                                StatusPill(
                                    if (activeStats.codeEntity.isActive) "Permanent Active" else "Paused",
                                    if (activeStats.codeEntity.isActive) EmeraldVerified else AmberPending
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            ReferralCodeActionRow(
                                code = code,
                                context = context,
                                shareMessage = "Join Sawan Social Boost using official team code $code and earn ${activeStats.codeEntity.bonusPoints} bonus points upon verification!"
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                StatMiniBox("Total Reg.", activeStats.totalRegistrations.toString(), Color.White, Modifier.weight(1f))
                                StatMiniBox("Verified", activeStats.verifiedReferrals.toString(), EmeraldVerified, Modifier.weight(1f))
                                StatMiniBox("Pending", activeStats.pendingReferrals.toString(), AmberPending, Modifier.weight(1f))
                                StatMiniBox("Eligible Pts", activeStats.eligibleRewardPoints.toString(), BrightGold, Modifier.weight(1f))
                            }
                        }
                    }

                    item {
                        Text("Referral History for $code", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }

                    if (activeStats.history.isEmpty()) {
                        item {
                            LuxuryCard {
                                Text(
                                    "No registrations recorded under $code yet. Share this code to track registrations here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate
                                )
                            }
                        }
                    } else {
                        items(activeStats.history, key = { it.id }) { ref ->
                            ReferralHistoryRowCard(ref)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    LuxuryCard(modifier = modifier, borderColor = color.copy(alpha = 0.3f)) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
    }
}

@Composable
fun MyReferralCodeScreen(
    user: UserEntity?,
    rewardRules: List<RewardRuleEntity>,
    onBack: () -> Unit,
    onOpenSpecialCodes: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val context = LocalContext.current
    val referralRate = rewardRules.firstOrNull { it.ruleKey == "VERIFIED_REFERRAL_BONUS" }?.pointsValue ?: 10
    val code = user?.referralCode ?: "LOADING"

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("My Referral Code", onBack = onBack) }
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
                    LuxuryCard(borderColor = LuxuryGold, containerColor = DeepPurpleContainer) {
                        Text("Your Unique Creator Code", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Earn $referralRate reward points for every friend who registers with your code and verifies their email.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(14.dp))
                        ReferralCodeActionRow(
                            code = code,
                            context = context,
                            shareMessage = "Grow Together, Promote Together! Join Sawan Social Boost using my referral code $code."
                        )
                    }
                }

                item {
                    LuxuryCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = EmeraldVerified)
                            Spacer(Modifier.width(10.dp))
                            Text("Anti-Abuse & Fair Rewards", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "• Self-referrals and duplicate email/account claims are automatically blocked.\n" +
                                "• Rewards unlock only after genuine email verification.\n" +
                                "• Points are credited by secure transactional rules.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }

                item {
                    GoldAccentButton("Explore Sawan Team Special Codes", onClick = onOpenSpecialCodes)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = BrightGold)
                        Spacer(Modifier.width(8.dp))
                        Text("View My Referral History", color = BrightGold)
                    }
                }
            }
        }
    }
}

@Composable
fun ReferralDashboardScreen(
    user: UserEntity?,
    referrals: List<ReferralEntity>,
    specialStats: List<SpecialCodeStats>,
    rewardRules: List<RewardRuleEntity>,
    bottomBar: @Composable () -> Unit,
    onOpenMyCode: () -> Unit,
    onOpenSpecialCodes: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val verified = referrals.count { it.status == ReferralStatus.VERIFIED.name }
    val pending = referrals.count { it.status == ReferralStatus.PENDING.name }
    val rejected = referrals.count { it.status == ReferralStatus.REJECTED.name }
    val totalPoints = referrals.filter { it.status == ReferralStatus.VERIFIED.name }.sumOf { it.rewardPoints }
    val progress = if (referrals.isEmpty()) 0f else verified.toFloat() / referrals.size.toFloat()
    val rate = rewardRules.firstOrNull { it.ruleKey == "VERIFIED_REFERRAL_BONUS" }?.pointsValue ?: 10

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Referral Hub") },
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
                    LuxuryCard(borderColor = RoyalPurple) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("My Referral Earnings", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                                Text("$totalPoints PTS", style = MaterialTheme.typography.displayLarge, color = BrightGold)
                            }
                            StatusPill("$rate pts / verified", EmeraldVerified)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Verification Conversion: ${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = EmeraldVerified,
                            trackColor = Color.Black.copy(alpha = 0.4f)
                        )
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        StatMiniBox("Total", referrals.size.toString(), Color.White, Modifier.weight(1f))
                        StatMiniBox("Verified", verified.toString(), EmeraldVerified, Modifier.weight(1f))
                        StatMiniBox("Pending", pending.toString(), AmberPending, Modifier.weight(1f))
                        StatMiniBox("Rejected", rejected.toString(), CrimsonAlert, Modifier.weight(1f))
                    }
                }

                item {
                    PurpleGradientButton(
                        text = "My Referral Code (${user?.referralCode ?: ""})",
                        onClick = onOpenMyCode,
                        icon = Icons.Default.GroupAdd,
                        modifier = Modifier.testTag("referral_open_my_code")
                    )
                    Spacer(Modifier.height(10.dp))
                    GoldAccentButton(
                        text = "SAWAN TEAM SPECIAL CODES (4)",
                        onClick = onOpenSpecialCodes,
                        icon = Icons.Default.Stars,
                        modifier = Modifier.testTag("referral_open_special_codes")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = BrightGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Full Referral History", color = BrightGold)
                    }
                }

                item {
                    Text("Special Team Codes Snapshot", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }

                items(specialStats, key = { it.codeEntity.code }) { stat ->
                    LuxuryCard(onClick = onOpenSpecialCodes) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(stat.codeEntity.code, style = MaterialTheme.typography.titleMedium, color = BrightGold)
                                Text("${stat.totalRegistrations} registrations • ${stat.verifiedReferrals} verified", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            }
                            Text("${stat.eligibleRewardPoints} pts", style = MaterialTheme.typography.titleMedium, color = EmeraldVerified)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReferralHistoryScreen(
    referrals: List<ReferralEntity>,
    onBack: () -> Unit
) {
    var filter by remember { mutableStateOf("ALL") }
    val filtered = remember(referrals, filter) {
        if (filter == "ALL") referrals else referrals.filter { it.status == filter }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Referral History", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("ALL", "VERIFIED", "PENDING", "REJECTED")) { status ->
                            FilterChip(
                                selected = filter == status,
                                onClick = { filter = status },
                                label = { Text(status) }
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        LuxuryCard {
                            Text("No referrals match this filter yet.", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { ref ->
                        ReferralHistoryRowCard(ref)
                    }
                }
            }
        }
    }
}

@Composable
fun ReferralHistoryRowCard(ref: ReferralEntity) {
    val color = when (ReferralStatus.fromRaw(ref.status)) {
        ReferralStatus.VERIFIED -> EmeraldVerified
        ReferralStatus.PENDING -> AmberPending
        ReferralStatus.REJECTED -> CrimsonAlert
    }
    LuxuryCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(ref.referredName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text("${ref.referredEmail} • Code: ${ref.referrerCode}", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                Text(formatTimestamp(ref.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
            }
            Column(horizontalAlignment = Alignment.End) {
                StatusPill(ref.status, color)
                Spacer(Modifier.height(4.dp))
                Text("${ref.rewardPoints} pts", style = MaterialTheme.typography.labelLarge, color = BrightGold)
            }
        }
    }
}
