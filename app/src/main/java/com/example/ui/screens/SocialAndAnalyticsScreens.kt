package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.CampaignEntity
import com.example.data.PlatformIntegrationEntity
import com.example.data.ReferralEntity
import com.example.data.ReferralStatus
import com.example.data.SocialAccountEntity
import com.example.data.SocialPlatform
import com.example.ui.components.GoldAccentButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PlatformBadge
import com.example.ui.components.SawanBackground
import com.example.ui.components.SawanTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.openPublicUrl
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
fun SocialAccountsScreen(
    accounts: List<SocialAccountEntity>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onLinkAccount: (platform: SocialPlatform, handle: String, publicUrl: String, onSuccess: () -> Unit) -> Unit,
    onRemoveAccount: (String) -> Unit
) {
    val context = LocalContext.current
    var platform by rememberSaveable { mutableStateOf(SocialPlatform.INSTAGRAM) }
    var handle by rememberSaveable { mutableStateOf("") }
    var publicUrl by rememberSaveable { mutableStateOf("") }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Social Accounts", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    LuxuryCard(borderColor = EmeraldVerified.copy(alpha = 0.5f), containerColor = DeepPurpleContainer) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldVerified)
                            Spacer(Modifier.width(8.dp))
                            Text("Public URLs Only • Zero Passwords", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Sawan Social Boost never asks for your Instagram, YouTube, Facebook, TikTok, or Telegram passwords.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }

                item {
                    LuxuryCard {
                        Text("Link Public Profile", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SocialPlatform.entries) { p ->
                                FilterChip(
                                    selected = platform == p,
                                    onClick = { platform = p },
                                    label = { Text(p.displayName) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = handle,
                            onValueChange = { handle = it },
                            label = { Text("Public Handle (@username)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = publicUrl,
                            onValueChange = { publicUrl = it },
                            label = { Text("Public Profile URL (https://...)") },
                            placeholder = { Text(platform.domainHint) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        GoldAccentButton(
                            text = if (isBusy) "Linking..." else "Link Public Profile",
                            enabled = !isBusy,
                            onClick = {
                                onLinkAccount(platform, handle, publicUrl) {
                                    handle = ""
                                    publicUrl = ""
                                }
                            }
                        )
                    }
                }

                item {
                    Text("Linked Public Profiles (${accounts.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }

                if (accounts.isEmpty()) {
                    item {
                        LuxuryCard {
                            Text("No social profiles linked yet.", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                } else {
                    items(accounts, key = { it.id }) { acc ->
                        val p = SocialPlatform.fromRaw(acc.platform)
                        LuxuryCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    PlatformBadge(p)
                                    Spacer(Modifier.height(6.dp))
                                    Text(acc.handle, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    Text(acc.publicUrl, style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                                }
                                Row {
                                    IconButton(onClick = { openPublicUrl(context, acc.publicUrl) }) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = "Open profile", tint = BrightGold)
                                    }
                                    IconButton(onClick = { onRemoveAccount(acc.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove profile", tint = CrimsonAlert)
                                    }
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
fun AnalyticsDashboardScreen(
    referrals: List<ReferralEntity>,
    myCampaigns: List<CampaignEntity>,
    integrations: List<PlatformIntegrationEntity>,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val totalClicks = myCampaigns.sumOf { it.clicksCount }
    val totalParticipants = myCampaigns.sumOf { it.participantsCount }
    val verifiedRefs = referrals.count { it.status == ReferralStatus.VERIFIED.name }
    val pendingRefs = referrals.count { it.status == ReferralStatus.PENDING.name }

    val platformClicks = SocialPlatform.entries.map { p ->
        p.displayName to myCampaigns.filter { it.platform == p.name }.sumOf { it.clicksCount }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Analytics Dashboard", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    LuxuryCard(borderColor = LuxuryGold.copy(alpha = 0.5f)) {
                        Text("Genuine Performance Metrics", style = MaterialTheme.typography.titleLarge, color = BrightGold)
                        Text(
                            "Live counts of real referral registrations, verified conversions, and campaign profile visits. Follower/view metrics only appear when official APIs are configured.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LuxuryCard(modifier = Modifier.weight(1f)) {
                            Text("${referrals.size}", style = MaterialTheme.typography.headlineLarge, color = BrightGold)
                            Text("Referral Signups", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                        LuxuryCard(modifier = Modifier.weight(1f)) {
                            Text("$verifiedRefs", style = MaterialTheme.typography.headlineLarge, color = EmeraldVerified)
                            Text("Verified ($pendingRefs pending)", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LuxuryCard(modifier = Modifier.weight(1f)) {
                            Text("$totalClicks", style = MaterialTheme.typography.headlineLarge, color = CyanAccent)
                            Text("Campaign Visits", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                        LuxuryCard(modifier = Modifier.weight(1f)) {
                            Text("$totalParticipants", style = MaterialTheme.typography.headlineLarge, color = RoyalPurple)
                            Text("Voluntary Shares", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                }

                // Custom Canvas Bar Chart for Platform Traffic
                item {
                    LuxuryCard {
                        Text("Campaign Traffic by Platform", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Spacer(Modifier.height(14.dp))
                        val maxVal = (platformClicks.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            val barCount = platformClicks.size
                            val slotWidth = size.width / barCount
                            val barWidth = slotWidth * 0.52f
                            platformClicks.forEachIndexed { idx, (_, value) ->
                                val ratio = value.toFloat() / maxVal.toFloat()
                                val barHeight = (size.height * 0.85f * ratio).coerceAtLeast(8.dp.toPx())
                                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                                val top = size.height - barHeight
                                drawRoundRect(
                                    color = if (value > 0) LuxuryGold else RoyalPurple.copy(alpha = 0.35f),
                                    topLeft = Offset(left, top),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            platformClicks.forEach { (name, count) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(name.take(4), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                    Text(count.toString(), style = MaterialTheme.typography.labelMedium, color = BrightGold)
                                }
                            }
                        }
                    }
                }

                // Official API Integration Status
                item {
                    Text("Official Audience API Status", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                items(integrations, key = { it.platform }) { item ->
                    LuxuryCard(onClick = onOpenSettings) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.apiName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(item.documentationNote, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            }
                            StatusPill(
                                item.statusLabel,
                                if (item.isEnabled) EmeraldVerified else AmberPending
                            )
                        }
                    }
                }
            }
        }
    }
}
