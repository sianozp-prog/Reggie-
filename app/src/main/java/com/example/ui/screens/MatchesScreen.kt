package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DataFeedState
import com.example.data.model.MatchSummary
import com.example.data.model.SupportedCompetition
import com.example.ui.components.BroadcastBadge
import com.example.ui.components.DataUnavailableCard
import com.example.ui.components.SkeletonCard
import com.example.ui.components.TeamCrestBadge
import com.example.ui.components.formatCountdown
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
import kotlinx.coroutines.delay

@Composable
fun MatchesScreen(
    matchesState: DataFeedState<List<MatchSummary>>,
    onOpenMatch: (String) -> Unit,
    onRetry: () -> Unit,
    galleryPhotos: List<String> = emptyList()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedComp by remember { mutableStateOf("ALL") }
    var visibleCount by remember(selectedTab, selectedComp) { mutableIntStateOf(12) }
    val tabs = listOf("Upcoming", "Results", "Live")

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("CHELSEA MATCH CENTRE", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Local kickoff times, countdowns, live scores, stats & lineups",
                style = MaterialTheme.typography.bodySmall,
                color = CoolSlate
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEachIndexed { index, label ->
                    FilterChip(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChelseaRoyalBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("matches_tab_${label.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedComp == "ALL",
                    onClick = { selectedComp = "ALL" },
                    label = { Text("All Competitions") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        selectedLabelColor = ElectricCobalt
                    ),
                    modifier = Modifier.testTag("matches_comp_all")
                )
                SupportedCompetition.entries.forEach { comp ->
                    FilterChip(
                        selected = selectedComp == comp.code,
                        onClick = { selectedComp = comp.code },
                        label = { Text(comp.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            selectedLabelColor = ElectricCobalt
                        ),
                        modifier = Modifier.testTag("matches_comp_${comp.code.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (matchesState) {
                is DataFeedState.Loading -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(4) { SkeletonCard(height = 104.dp) }
                    }
                }
                is DataFeedState.Unavailable -> {
                    DataUnavailableCard(
                        title = "Match Centre Feed Unavailable",
                        message = matchesState.reason,
                        onRetry = onRetry
                    )
                }
                is DataFeedState.Ready -> {
                    val filtered = remember(matchesState.data, selectedTab, selectedComp) {
                        val compMatches = matchesState.data.filter { it.matchesCompetitionCode(selectedComp) }
                        when (selectedTab) {
                            0 -> compMatches.filter { it.isUpcoming }.sortedBy { it.utcDateIso }
                            1 -> compMatches.filter { it.isFinished }.sortedByDescending { it.utcDateIso }
                            else -> compMatches.filter { it.isLive }
                        }
                    }
                    val paged = filtered.take(visibleCount)

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!matchesState.notice.isNullOrBlank()) {
                            item {
                                Surface(
                                    color = AmberGoldTint,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = matchesState.notice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AmberGold,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        if (paged.isEmpty()) {
                            item {
                                DataUnavailableCard(
                                    title = when (selectedTab) {
                                        2 -> "No Live Chelsea Match"
                                        0 -> "No Upcoming Fixtures Found"
                                        else -> "No Completed Matches Found"
                                    },
                                    message = when (selectedTab) {
                                        2 -> "Chelsea FC does not currently have a live fixture in play."
                                        else -> "No fixtures match the selected competition or schedule filter."
                                    },
                                    onRetry = onRetry
                                )
                            }
                        } else {
                            itemsIndexed(paged, key = { _, m -> m.id }) { _, match ->
                                MatchFixtureCard(
                                    match = match,
                                    nowMillis = nowMillis,
                                    onClick = { onOpenMatch(match.id) }
                                )
                            }
                            if (filtered.size > paged.size) {
                                item {
                                    OutlinedButton(
                                        onClick = { visibleCount += 10 },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("matches_load_more")
                                    ) {
                                        Text("Load More Fixtures (${filtered.size - paged.size} remaining)")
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
private fun MatchFixtureCard(
    match: MatchSummary,
    nowMillis: Long,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (match.isLive) CrimsonRed else MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.large
            )
            .clickable(onClick = onClick)
            .testTag("match_card_${match.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${match.competitionName}${match.matchday?.let { " • MD $it" } ?: ""}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CoolSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (match.isOverride) {
                        BroadcastBadge("ADMIN SHEET", AmberGoldTint, AmberGold)
                    }
                    when {
                        match.isLive -> BroadcastBadge("LIVE ${match.liveMinute ?: ""}'", CrimsonRed, Color.White)
                        match.isFinished -> BroadcastBadge("FT", PitchEmeraldTint, PitchEmerald)
                        else -> BroadcastBadge(formatCountdown(match.utcDateIso, nowMillis), ChelseaRoyalBlue, Color.White)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TeamCrestBadge(match.homeCrestUrl, match.homeTla, match.homeTeamId == 61, size = 34.dp)
                    Text(
                        match.homeTeamName,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (match.homeTeamId == 61) MaterialTheme.colorScheme.onSurface else CoolSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = if (match.homeScore != null && match.awayScore != null) {
                            "${match.homeScore} - ${match.awayScore}"
                        } else {
                            "VS"
                        },
                        style = MaterialTheme.typography.titleLarge.merge(ScoreCondensedStyle),
                        color = if (match.isLive) CrimsonRed else ElectricCobalt,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        match.awayTeamName,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (match.awayTeamId == 61) MaterialTheme.colorScheme.onSurface else CoolSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    TeamCrestBadge(match.awayCrestUrl, match.awayTla, match.awayTeamId == 61, size = 34.dp)
                }
            }

            Text(
                text = "${formatMatchKickoff(match.utcDateIso)} • ${match.venue}",
                style = MaterialTheme.typography.bodySmall,
                color = CoolSlate
            )
        }
    }
}
