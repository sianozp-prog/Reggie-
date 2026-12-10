package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.DataFeedState
import com.example.data.model.MatchPredictionItem
import com.example.data.model.MatchSummary
import com.example.data.model.PlayerRatingItem
import com.example.data.model.SquadPlayer
import com.example.data.repository.AiStreamState
import com.example.ui.components.BroadcastBadge
import com.example.ui.components.DataUnavailableCard
import com.example.ui.components.LineupCard
import com.example.ui.components.MatchAiTacticalBriefCard
import com.example.ui.components.MatchPhotoBanner
import com.example.ui.components.PlayerRatingsBox
import com.example.ui.components.PredictionBox
import com.example.ui.components.SkeletonCard
import com.example.ui.components.StatisticsComparisonCard
import com.example.ui.components.TeamCrestBadge
import com.example.ui.components.formatMatchKickoff
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldTint
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldTint
import com.example.ui.theme.ScoreCondensedStyle
import com.example.ui.theme.TabularNumberStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    matchId: String,
    matchState: DataFeedState<MatchSummary>,
    squadPlayers: List<SquadPlayer>,
    predictions: List<MatchPredictionItem>,
    playerRatings: List<PlayerRatingItem>,
    aiBriefState: AiStreamState,
    currentUserId: String,
    onLoadMatch: (String) -> Unit,
    onGenerateAiBrief: (MatchSummary) -> Unit,
    onSavePrediction: (String, Int, Int) -> Unit,
    onSavePlayerRating: (String, String, String, Int) -> Unit,
    onBack: () -> Unit,
    galleryPhotos: List<String> = emptyList()
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(matchId) {
        onLoadMatch(matchId)
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val subTabs = listOf("Overview", "Lineups", "Statistics", "Commentary", "Ratings")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text("MATCH DETAIL", style = MaterialTheme.typography.headlineSmall) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("match_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when (matchState) {
                is DataFeedState.Loading -> {
                    Column(
                        modifier = Modifier.widthIn(max = 860.dp).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SkeletonCard(height = 170.dp)
                        SkeletonCard(height = 240.dp)
                    }
                }
                is DataFeedState.Unavailable -> {
                    Box(modifier = Modifier.widthIn(max = 860.dp).padding(16.dp)) {
                        DataUnavailableCard(
                            title = "Match Detail Unavailable",
                            message = matchState.reason,
                            onRetry = { onLoadMatch(matchId) }
                        )
                    }
                }
                is DataFeedState.Ready -> {
                    val match = matchState.data
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                            .testTag("match_detail_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            MatchDetailHeaderCard(
                                match = match,
                                fallbackGalleryUrl = galleryPhotos.firstOrNull()
                            )
                        }

                        if (!matchState.notice.isNullOrBlank()) {
                            item {
                                Surface(
                                    color = AmberGoldTint,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = matchState.notice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AmberGold,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                subTabs.forEachIndexed { idx, title ->
                                    FilterChip(
                                        selected = selectedTab == idx,
                                        onClick = { selectedTab = idx },
                                        label = { Text(title, style = MaterialTheme.typography.labelMedium) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ChelseaRoyalBlue,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("match_detail_tab_${title.lowercase()}")
                                    )
                                }
                            }
                        }

                        when (selectedTab) {
                            0 -> {
                                item {
                                    MatchOverviewSummaryCard(match)
                                }
                                item {
                                    MatchAiTacticalBriefCard(
                                        match = match,
                                        aiBriefState = aiBriefState,
                                        onGenerateBrief = { onGenerateAiBrief(match) }
                                    )
                                }
                                item {
                                    PredictionBox(
                                        match = match,
                                        predictions = predictions.filter { it.matchId == match.id },
                                        currentUserId = currentUserId,
                                        onSavePrediction = { h, a -> onSavePrediction(match.id, h, a) }
                                    )
                                }
                            }
                            1 -> {
                                if (match.homeLineup.isEmpty() && match.awayLineup.isEmpty()) {
                                    item {
                                        if (!match.overrideNote.isNullOrBlank()) {
                                            OverrideSummaryCard("Admin Lineup & Formation Notes", match.overrideNote)
                                        } else {
                                            DataUnavailableCard(
                                                title = "Starting XI & Formations Unavailable",
                                                message = "Official Starting XI, bench, and tactical formations are not exposed for this match on the current Football-Data.org tier."
                                            )
                                        }
                                    }
                                } else {
                                    item {
                                        LineupCard(
                                            teamTitle = match.homeTeamName,
                                            formation = match.formationHome,
                                            starters = match.homeLineup,
                                            bench = match.homeBench,
                                            squadPlayers = squadPlayers
                                        )
                                    }
                                    item {
                                        LineupCard(
                                            teamTitle = match.awayTeamName,
                                            formation = match.formationAway,
                                            starters = match.awayLineup,
                                            bench = match.awayBench,
                                            squadPlayers = squadPlayers
                                        )
                                    }
                                }
                            }
                            2 -> {
                                if (match.stats.isEmpty()) {
                                    item {
                                        DataUnavailableCard(
                                            title = "Match Statistics Unavailable",
                                            message = "Possession, shots, corners, and discipline metrics are unavailable on the current Football-Data.org response."
                                        )
                                    }
                                } else {
                                    item {
                                        StatisticsComparisonCard(
                                            homeTla = match.homeTla,
                                            awayTla = match.awayTla,
                                            stats = match.stats
                                        )
                                    }
                                }
                            }
                            3 -> {
                                if (!match.overrideNote.isNullOrBlank()) {
                                    item {
                                        OverrideSummaryCard("ONLYCFC Match Commentary Notes", match.overrideNote)
                                    }
                                }
                                if (match.events.isEmpty()) {
                                    if (match.overrideNote.isNullOrBlank()) {
                                        item {
                                            DataUnavailableCard(
                                                title = "Live Commentary & Timeline Unavailable",
                                                message = "Goals, assists, cards, substitutions, and minute-by-minute commentary are unavailable before kickoff or on this API tier."
                                            )
                                        }
                                    }
                                } else {
                                    items(match.events) { ev ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = MaterialTheme.shapes.medium,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Text(
                                                    text = ev.minuteLabel,
                                                    style = MaterialTheme.typography.titleSmall.merge(TabularNumberStyle),
                                                    color = ElectricCobalt
                                                )
                                                BroadcastBadge(
                                                    text = ev.type,
                                                    containerColor = when {
                                                        "GOAL" in ev.type -> PitchEmeraldTint
                                                        "RED" in ev.type -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                                        "YELLOW" in ev.type -> AmberGoldTint
                                                        else -> ChelseaRoyalBlue.copy(alpha = 0.25f)
                                                    },
                                                    contentColor = when {
                                                        "GOAL" in ev.type -> PitchEmerald
                                                        "RED" in ev.type -> CrimsonRed
                                                        "YELLOW" in ev.type -> AmberGold
                                                        else -> ElectricCobalt
                                                    }
                                                )
                                                Column {
                                                    Text(ev.primaryText, style = MaterialTheme.typography.titleSmall)
                                                    val sub = listOfNotNull(ev.secondaryText, ev.teamName.takeIf { it.isNotBlank() }).joinToString(" • ")
                                                    if (sub.isNotBlank()) {
                                                        Text(sub, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            else -> {
                                item {
                                    PlayerRatingsBox(
                                        squadPlayers = squadPlayers,
                                        ratings = playerRatings.filter { it.matchId == match.id },
                                        currentUserId = currentUserId,
                                        onRatePlayer = { pId, pName, score -> onSavePlayerRating(match.id, pId, pName, score) }
                                    )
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
private fun MatchDetailHeaderCard(
    match: MatchSummary,
    fallbackGalleryUrl: String? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                MatchPhotoBanner(
                    photoUrl = match.photoUrl ?: fallbackGalleryUrl,
                    contentDescription = "${match.homeTeamName} vs ${match.awayTeamName} match photo",
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(match.competitionName, style = MaterialTheme.typography.labelLarge, color = Color.White)
                    BroadcastBadge(match.status, ChelseaRoyalBlue, Color.White)
                }
            }
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        TeamCrestBadge(match.homeCrestUrl, match.homeTla, match.homeTeamId == 61, size = 50.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(match.homeTeamName, style = MaterialTheme.typography.titleMedium)
                        match.formationHome?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = CoolSlate) }
                    }
                    Text(
                        text = if (match.homeScore != null && match.awayScore != null) {
                            "${match.homeScore} : ${match.awayScore}"
                        } else "VS",
                        style = MaterialTheme.typography.displayMedium.merge(ScoreCondensedStyle),
                        color = ElectricCobalt
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        TeamCrestBadge(match.awayCrestUrl, match.awayTla, match.awayTeamId == 61, size = 50.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(match.awayTeamName, style = MaterialTheme.typography.titleMedium)
                        match.formationAway?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = CoolSlate) }
                    }
                }
                Text("${formatMatchKickoff(match.utcDateIso)} • ${match.venue}", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
            }
        }
    }
}

@Composable
private fun MatchOverviewSummaryCard(match: MatchSummary) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("FIXTURE OVERVIEW", style = MaterialTheme.typography.titleMedium)
            Text("Competition: ${match.competitionName}${match.matchday?.let { " • Matchday $it" } ?: ""}", style = MaterialTheme.typography.bodyMedium, color = CoolSlate)
            Text("Kickoff: ${formatMatchKickoff(match.utcDateIso)} • Stadium: ${match.venue}", style = MaterialTheme.typography.bodyMedium, color = CoolSlate)
            if (!match.overrideNote.isNullOrBlank()) {
                Text(match.overrideNote, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun OverrideSummaryCard(title: String, body: String) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = CoolSlate)
        }
    }
}
