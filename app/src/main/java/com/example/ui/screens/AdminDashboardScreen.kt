package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.ui.theme.AdminPanelSettings
import com.example.ui.theme.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ArticleItem
import com.example.data.model.CommentItem
import com.example.data.model.CommunityPostItem
import com.example.data.model.EditorialConfig
import com.example.data.model.MatchOverrideItem
import com.example.data.model.PlayerStatOverrideItem
import com.example.data.model.PollItem
import com.example.data.model.ReportItem
import com.example.data.model.TransferItem
import com.example.data.repository.AiStreamState
import com.example.ui.components.DataUnavailableCard
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.ElectricCobalt
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    articlesState: UiState<List<ArticleItem>>,
    transfersState: UiState<List<TransferItem>>,
    pollsState: UiState<List<PollItem>>,
    postsState: UiState<List<CommunityPostItem>>,
    reportsState: UiState<List<ReportItem>>,
    activeCommentsState: UiState<List<CommentItem>>,
    adminDraftAiState: AiStreamState,
    editorialConfig: EditorialConfig,
    onGenerateAiDraft: (String, String) -> Unit,
    onClearAiDraft: () -> Unit,
    onSaveArticle: (String?, String, String, String, String?, String, Boolean, String, String?, () -> Unit) -> Unit,
    onDeleteArticle: (String) -> Unit,
    onSaveTransfer: (TransferItem, () -> Unit) -> Unit,
    onDeleteTransfer: (String) -> Unit,
    onCreatePoll: (String, List<String>, () -> Unit) -> Unit,
    onTogglePollActive: (PollItem) -> Unit,
    onInspectPostComments: (String) -> Unit,
    onModerateComment: (String, String, Boolean) -> Unit,
    onModeratePost: (String, Boolean) -> Unit,
    onDeletePost: (String) -> Unit,
    onResolveReport: (ReportItem, String, Boolean) -> Unit,
    onSaveEditorialConfig: (EditorialConfig, () -> Unit) -> Unit,
    onSaveMatchOverride: (MatchOverrideItem, () -> Unit) -> Unit,
    onSavePlayerOverride: (PlayerStatOverrideItem, () -> Unit) -> Unit,
    onPublishNotification: (String, String, String, String, () -> Unit) -> Unit,
    onSeedDemoContent: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("News", "Transfers", "Polls", "Moderation", "Match/Squad", "Alerts & Spotlight")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ElectricCobalt)
                    Text("ADMIN CONTROL ROOM", style = MaterialTheme.typography.headlineSmall)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        if (!isAdmin) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopCenter) {
                DataUnavailableCard(
                    title = "Administrator Access Required",
                    message = "Only authorized ONLYCFC administrators can publish news, manage transfers, create polls, or moderate supporter content."
                )
            }
            return
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = ChelseaRoyalBlue.copy(alpha = 0.22f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ElectricCobalt, MaterialTheme.shapes.medium)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Editorial Quick Bootstrap", style = MaterialTheme.typography.titleSmall)
                            Text("Populate Firestore with labelled demo news, transfers, polls & alerts.", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                        }
                        Button(
                            onClick = onSeedDemoContent,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt),
                            modifier = Modifier.testTag("admin_seed_demo_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                            Text(" Seed Demo")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChelseaRoyalBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (selectedTab) {
                    0 -> AdminNewsSection(
                        articlesState = articlesState,
                        adminDraftAiState = adminDraftAiState,
                        onGenerateAiDraft = onGenerateAiDraft,
                        onClearAiDraft = onClearAiDraft,
                        onSaveArticle = onSaveArticle,
                        onDeleteArticle = onDeleteArticle
                    )
                    1 -> AdminTransfersSection(transfersState, onSaveTransfer, onDeleteTransfer)
                    2 -> AdminPollsSection(pollsState, onCreatePoll, onTogglePollActive)
                    3 -> AdminModerationSection(
                        postsState = postsState,
                        reportsState = reportsState,
                        activeCommentsState = activeCommentsState,
                        onInspectPostComments = onInspectPostComments,
                        onModerateComment = onModerateComment,
                        onModeratePost = onModeratePost,
                        onDeletePost = onDeletePost,
                        onResolveReport = onResolveReport
                    )
                    4 -> AdminMatchAndSquadSection(onSaveMatchOverride, onSavePlayerOverride)
                    else -> AdminAlertsAndSpotlightSection(editorialConfig, onSaveEditorialConfig, onPublishNotification)
                }
            }
        }
    }
}
