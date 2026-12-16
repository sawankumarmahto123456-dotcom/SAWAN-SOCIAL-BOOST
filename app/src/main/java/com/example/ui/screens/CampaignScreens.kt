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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CampaignEntity
import com.example.data.CampaignParticipantEntity
import com.example.data.CampaignStatus
import com.example.data.SocialPlatform
import com.example.data.UserEntity
import com.example.ui.components.GoldAccentButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PlatformBadge
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.SawanBackground
import com.example.ui.components.SawanTopBar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTimestamp
import com.example.ui.components.openPublicUrl
import com.example.ui.components.shareText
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
fun PromotionMarketplaceScreen(
    campaigns: List<CampaignEntity>,
    bottomBar: @Composable () -> Unit,
    onOpenCampaignDetails: (String) -> Unit,
    onCreateCampaign: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedPlatform by rememberSaveable { mutableStateOf<String>("ALL") }

    val filtered = remember(campaigns, searchQuery, selectedPlatform) {
        campaigns.filter { cmp ->
            val matchesPlatform = selectedPlatform == "ALL" || cmp.platform == selectedPlatform
            val matchesQuery = searchQuery.isBlank() ||
                cmp.title.contains(searchQuery, ignoreCase = true) ||
                cmp.category.contains(searchQuery, ignoreCase = true) ||
                cmp.ownerName.contains(searchQuery, ignoreCase = true)
            matchesPlatform && matchesQuery
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Promotion Marketplace") },
        bottomBar = bottomBar,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateCampaign,
                containerColor = LuxuryGold,
                contentColor = Color.Black,
                modifier = Modifier.testTag("marketplace_fab_create")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Campaign")
            }
        }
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
                    LuxuryCard(borderColor = RoyalPurple.copy(alpha = 0.5f), containerColor = DeepPurpleContainer) {
                        Text("Genuine Creator Discovery", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                        Text(
                            "Discover verified creators, share public links voluntarily, and collaborate—never fake likes or bots.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search campaigns or creators") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("marketplace_search_input")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedPlatform == "ALL",
                                onClick = { selectedPlatform = "ALL" },
                                label = { Text("All Platforms") }
                            )
                        }
                        items(SocialPlatform.entries) { p ->
                            FilterChip(
                                selected = selectedPlatform == p.name,
                                onClick = { selectedPlatform = p.name },
                                label = { Text(p.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalPurple,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        LuxuryCard {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.Campaign, contentDescription = null, tint = BrightGold, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No Active Campaigns Found", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(
                                    "Create a campaign and approve it in Admin Console (or discover creators once published).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate
                                )
                                Spacer(Modifier.height(10.dp))
                                GoldAccentButton("Create First Campaign", onClick = onCreateCampaign)
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { cmp ->
                        CampaignCardItem(cmp, onClick = { onOpenCampaignDetails(cmp.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun CampaignCardItem(campaign: CampaignEntity, onClick: () -> Unit) {
    val platform = SocialPlatform.fromRaw(campaign.platform)
    val status = CampaignStatus.fromRaw(campaign.status)
    val statusColor = when (status) {
        CampaignStatus.APPROVED, CampaignStatus.ACTIVE -> EmeraldVerified
        CampaignStatus.PENDING_REVIEW -> AmberPending
        CampaignStatus.COMPLETED -> CyanAccent
        CampaignStatus.REJECTED -> CrimsonAlert
        CampaignStatus.DRAFT -> MutedSlate
    }
    LuxuryCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlatformBadge(platform)
            StatusPill(status.label, statusColor)
        }
        Spacer(Modifier.height(10.dp))
        Text(campaign.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
        Spacer(Modifier.height(4.dp))
        Text(campaign.description, style = MaterialTheme.typography.bodyMedium, color = MutedSlate, maxLines = 2)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("By ${campaign.ownerName}", style = MaterialTheme.typography.labelMedium, color = BrightGold)
            Text("${campaign.clicksCount} visits • ${campaign.participantsCount} shares", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
        }
    }
}

@Composable
fun CreateCampaignScreen(
    availablePoints: Int,
    isBusy: Boolean,
    onBack: () -> Unit,
    onCreate: (
        title: String,
        platform: SocialPlatform,
        publicUrl: String,
        description: String,
        category: String,
        targetAudience: String,
        budgetPoints: Int,
        durationDays: Int,
        saveAsDraft: Boolean
    ) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var platform by rememberSaveable { mutableStateOf(SocialPlatform.INSTAGRAM) }
    var publicUrl by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Creator Collaboration") }
    var targetAudience by rememberSaveable { mutableStateOf("Tech & Lifestyle Creators") }
    var budgetText by rememberSaveable { mutableStateOf("0") }
    var durationText by rememberSaveable { mutableStateOf("14") }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Create Campaign", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LuxuryCard(borderColor = LuxuryGold.copy(alpha = 0.5f)) {
                    Text("Available Wallet: $availablePoints PTS", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                    Text(
                        "Use 0 pts for community creator discovery, or allocate points from your wallet. Never request fake likes or followers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                }

                Text("Select Platform", style = MaterialTheme.typography.titleMedium, color = Color.White)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SocialPlatform.entries) { p ->
                        FilterChip(
                            selected = platform == p,
                            onClick = { platform = p },
                            label = { Text(p.displayName) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Campaign Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("campaign_title_input")
                )

                OutlinedTextField(
                    value = publicUrl,
                    onValueChange = { publicUrl = it },
                    label = { Text("Public ${platform.displayName} URL (https://...)") },
                    placeholder = { Text(platform.domainHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("campaign_url_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Campaign Description & Collab Details") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("campaign_desc_input")
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Education, Gaming, Music)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = targetAudience,
                    onValueChange = { targetAudience = it },
                    label = { Text("Target Audience") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it.filter(Char::isDigit) },
                        label = { Text("Budget (PTS)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit) },
                        label = { Text("Duration (Days)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                GoldAccentButton(
                    text = if (isBusy) "Submitting..." else "Submit for Review",
                    enabled = !isBusy,
                    onClick = {
                        onCreate(
                            title, platform, publicUrl, description, category, targetAudience,
                            budgetText.toIntOrNull() ?: 0,
                            durationText.toIntOrNull() ?: 14,
                            false
                        )
                    },
                    modifier = Modifier.testTag("campaign_submit_button")
                )

                OutlinedButton(
                    onClick = {
                        onCreate(
                            title, platform, publicUrl, description, category, targetAudience,
                            budgetText.toIntOrNull() ?: 0,
                            durationText.toIntOrNull() ?: 14,
                            true
                        )
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Save as Draft", color = BrightGold)
                }
            }
        }
    }
}

@Composable
fun CampaignDetailsScreen(
    campaign: CampaignEntity?,
    participants: List<CampaignParticipantEntity>,
    currentUser: UserEntity?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onRecordVisit: (String) -> Unit,
    onParticipate: (campaignId: String, actionType: String, note: String) -> Unit,
    onSubmitDraft: (String) -> Unit,
    onReportCampaign: (campaignId: String, reason: String, details: String) -> Unit
) {
    val context = LocalContext.current
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("Suspicious or Non-Genuine Link") }
    var reportDetails by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Campaign Details", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            if (campaign == null) {
                Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
                    Text("Campaign not found.", color = MutedSlate)
                }
            } else {
                val platform = SocialPlatform.fromRaw(campaign.platform)
                val status = CampaignStatus.fromRaw(campaign.status)
                val isOwner = currentUser?.uid == campaign.ownerUid

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        LuxuryCard(borderColor = LuxuryGold.copy(alpha = 0.55f)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                PlatformBadge(platform)
                                StatusPill(status.label, BrightGold)
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(campaign.title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            Spacer(Modifier.height(6.dp))
                            Text(campaign.description, style = MaterialTheme.typography.bodyLarge, color = MutedSlate)
                            Spacer(Modifier.height(12.dp))
                            Text("Creator: ${campaign.ownerName}", style = MaterialTheme.typography.labelLarge, color = BrightGold)
                            Text("Category: ${campaign.category} • Audience: ${campaign.targetAudience}", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            Text("Budget: ${campaign.budgetPoints} pts • Duration: ${campaign.durationDays} days", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            Text("URL: ${campaign.publicUrl}", style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            LuxuryCard(modifier = Modifier.weight(1f)) {
                                Text(campaign.clicksCount.toString(), style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                                Text("Profile Visits", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                            }
                            LuxuryCard(modifier = Modifier.weight(1f)) {
                                Text(campaign.participantsCount.toString(), style = MaterialTheme.typography.headlineMedium, color = EmeraldVerified)
                                Text("Voluntary Shares", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                            }
                        }
                    }

                    item {
                        PurpleGradientButton(
                            text = "Open Public ${platform.displayName} Profile",
                            icon = Icons.Default.OpenInNew,
                            onClick = {
                                onRecordVisit(campaign.id)
                                openPublicUrl(context, campaign.publicUrl)
                            }
                        )
                        Spacer(Modifier.height(10.dp))

                        if (isOwner && status == CampaignStatus.DRAFT) {
                            GoldAccentButton(
                                text = "Submit Draft for Admin Review",
                                enabled = !isBusy,
                                onClick = { onSubmitDraft(campaign.id) }
                            )
                        } else if (!isOwner && status in listOf(CampaignStatus.APPROVED, CampaignStatus.ACTIVE)) {
                            GoldAccentButton(
                                text = "Share Campaign Link (+${campaign.rewardPerShare} pts)",
                                icon = Icons.Default.Share,
                                enabled = !isBusy,
                                onClick = {
                                    shareText(context, "Check out ${campaign.title} on ${platform.displayName}: ${campaign.publicUrl}")
                                    onParticipate(campaign.id, "SHARED", "Shared campaign link")
                                }
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onParticipate(campaign.id, "COLLAB_REQUESTED", "Interested in creator collaboration") },
                                enabled = !isBusy,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Default.Handshake, contentDescription = null, tint = BrightGold)
                                Spacer(Modifier.width(8.dp))
                                Text("Request Creator Collaboration", color = BrightGold)
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showReportDialog = true },
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Flag, contentDescription = null, tint = CrimsonAlert)
                            Spacer(Modifier.width(8.dp))
                            Text("Report Campaign", color = CrimsonAlert)
                        }
                    }

                    item {
                        Text("Recent Voluntary Participants (${participants.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    items(participants, key = { it.id }) { p ->
                        LuxuryCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(p.userName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    Text("${p.actionType} • ${formatTimestamp(p.createdAt)}", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                                }
                                Text("+${p.rewardCredited} pts", style = MaterialTheme.typography.labelLarge, color = EmeraldVerified)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog && campaign != null) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report Campaign") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text("Reason") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = reportDetails,
                        onValueChange = { reportDetails = it },
                        label = { Text("Details") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onReportCampaign(campaign.id, reportReason, reportDetails)
                    showReportDialog = false
                    reportDetails = ""
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun MyCampaignsScreen(
    campaigns: List<CampaignEntity>,
    onBack: () -> Unit,
    onCreateCampaign: () -> Unit,
    onOpenDetails: (String) -> Unit
) {
    var statusFilter by rememberSaveable { mutableStateOf("ALL") }
    val filtered = remember(campaigns, statusFilter) {
        if (statusFilter == "ALL") campaigns else campaigns.filter { it.status == statusFilter }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("My Campaigns", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateCampaign, containerColor = LuxuryGold, contentColor = Color.Black) {
                Icon(Icons.Default.Add, contentDescription = "Create Campaign")
            }
        }
    ) { padding ->
        SawanBackground {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(selected = statusFilter == "ALL", onClick = { statusFilter = "ALL" }, label = { Text("All") })
                        }
                        items(CampaignStatus.entries) { st ->
                            FilterChip(
                                selected = statusFilter == st.name,
                                onClick = { statusFilter = st.name },
                                label = { Text(st.label) }
                            )
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    item {
                        LuxuryCard {
                            Text("No campaigns in this status yet.", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { cmp ->
                        CampaignCardItem(cmp, onClick = { onOpenDetails(cmp.id) })
                    }
                }
            }
        }
    }
}
