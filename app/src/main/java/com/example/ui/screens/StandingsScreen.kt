package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DataFeedState
import com.example.data.model.LeagueRow
import com.example.data.model.MatchSummary
import com.example.data.model.SupportedCompetition
import com.example.ui.components.BroadcastBadge
import com.example.ui.components.DataUnavailableCard
import com.example.ui.components.SkeletonCard
import com.example.ui.components.TeamCrestBadge
import com.example.ui.components.formatMatchKickoff
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ChelseaBlueTint
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldTint
import com.example.ui.theme.ScoreCondensedStyle
import com.example.ui.theme.TabularNumberStyle

@Composable
fun StandingsScreen(
    standingsState: DataFeedState<Map<String, List<LeagueRow>>>,
    competitionStandings: Map<String, DataFeedState<Map<String, List<LeagueRow>>>> = emptyMap(),
    matchesState: DataFeedState<List<MatchSummary>> = DataFeedState.Loading,
    onSelectCompetition: (String) -> Unit = {},
    onOpenMatch: (String) -> Unit = {},
    onRetry: () -> Unit
) {
    var selectedCompetition by remember { mutableStateOf(SupportedCompetition.PL) }
    var tableType by remember { mutableStateOf("TOTAL") }
    val modes = listOf("TOTAL" to "Overall", "HOME" to "Home", "AWAY" to "Away")

    LaunchedEffect(selectedCompetition) {
        if (selectedCompetition.isLeagueTable) {
            onSelectCompetition(selectedCompetition.code)
        }
    }

    val activeFeedState = if (selectedCompetition == SupportedCompetition.PL) {
        competitionStandings["PL"] ?: standingsState
    } else {
        competitionStandings[selectedCompetition.code] ?: DataFeedState.Loading
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("TABLES & COMPETITIONS", style = MaterialTheme.typography.headlineMedium)
            Text(
                if (selectedCompetition.isLeagueTable) {
                    "${selectedCompetition.displayName} standings powered by Football-Data.org"
                } else {
                    "${selectedCompetition.displayName} knockout progression for Chelsea FC"
                },
                style = MaterialTheme.typography.bodySmall,
                color = CoolSlate
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SupportedCompetition.entries.forEach { comp ->
                    FilterChip(
                        selected = selectedCompetition == comp,
                        onClick = { selectedCompetition = comp },
                        label = { Text(comp.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChelseaRoyalBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("standings_comp_${comp.code.lowercase()}")
                    )
                }
            }

            if (selectedCompetition.isLeagueTable) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    modes.forEach { (key, label) ->
                        FilterChip(
                            selected = tableType == key,
                            onClick = { tableType = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                selectedLabelColor = ElectricCobalt
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (selectedCompetition.isLeagueTable) {
                when (activeFeedState) {
                    is DataFeedState.Loading -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(8) { SkeletonCard(height = 46.dp) }
                        }
                    }
                    is DataFeedState.Unavailable -> {
                        DataUnavailableCard(
                            title = "${selectedCompetition.displayName} Table Unavailable",
                            message = activeFeedState.reason,
                            onRetry = {
                                if (selectedCompetition == SupportedCompetition.PL) onRetry()
                                else onSelectCompetition(selectedCompetition.code)
                            }
                        )
                    }
                    is DataFeedState.Ready -> {
                        val rows = activeFeedState.data[tableType] ?: activeFeedState.data["TOTAL"].orEmpty()
                        if (rows.isEmpty()) {
                            DataUnavailableCard(
                                "No Standings Data",
                                "Standings table returned empty for ${selectedCompetition.displayName}.",
                                onRetry = onRetry
                            )
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.large,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                                    .testTag("standings_table_${selectedCompetition.code.lowercase()}")
                            ) {
                                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                    val compactCols = maxWidth < 360.dp
                                    val statColWidth = if (compactCols) 20 else 25
                                    val ptsColWidth = if (compactCols) 28 else 32
                                    LazyColumn(
                                        contentPadding = PaddingValues(vertical = 8.dp)
                                    ) {
                                        item {
                                            StandingsHeaderRow(statColWidth, ptsColWidth)
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                        }
                                        items(rows, key = { "${it.position}_${it.teamId}" }) { row ->
                                            StandingsTeamRow(row, statColWidth, ptsColWidth, compactCols)
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                CupProgressionSection(
                    competition = selectedCompetition,
                    matchesState = matchesState,
                    onOpenMatch = onOpenMatch,
                    onRetry = onRetry
                )
            }
        }
    }
}

@Composable
private fun CupProgressionSection(
    competition: SupportedCompetition,
    matchesState: DataFeedState<List<MatchSummary>>,
    onOpenMatch: (String) -> Unit,
    onRetry: () -> Unit
) {
    when (matchesState) {
        is DataFeedState.Loading -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { SkeletonCard(height = 96.dp) }
            }
        }
        is DataFeedState.Unavailable -> {
            DataUnavailableCard(
                title = "${competition.displayName} Matches Unavailable",
                message = matchesState.reason,
                onRetry = onRetry
            )
        }
        is DataFeedState.Ready -> {
            val cupMatches = remember(matchesState.data, competition) {
                matchesState.data.filter { it.matchesCompetitionCode(competition.code) }
                    .sortedByDescending { it.utcDateIso }
            }
            if (cupMatches.isEmpty()) {
                DataUnavailableCard(
                    title = "No ${competition.displayName} Ties Scheduled",
                    message = "Knockout cup competitions do not use league tables, and no ${competition.displayName} ties are currently listed for Chelsea FC on Football-Data.org.",
                    onRetry = onRetry
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.testTag("cup_matches_${competition.code.lowercase()}")
                ) {
                    items(cupMatches, key = { it.id }) { match ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                                .clickable { onOpenMatch(match.id) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(match.competitionName, style = MaterialTheme.typography.labelMedium, color = ElectricCobalt)
                                    BroadcastBadge(
                                        text = match.status,
                                        containerColor = if (match.isFinished) PitchEmeraldTint else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (match.isFinished) PitchEmerald else CoolSlate
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(match.homeTeamName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Text(
                                        text = if (match.homeScore != null && match.awayScore != null) {
                                            "${match.homeScore} - ${match.awayScore}"
                                        } else "vs",
                                        style = MaterialTheme.typography.titleLarge.merge(ScoreCondensedStyle),
                                        color = ElectricCobalt,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                    Text(match.awayTeamName, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                                }
                                Text("${formatMatchKickoff(match.utcDateIso)} • ${match.venue}", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StandingsHeaderRow(statColWidth: Int, ptsColWidth: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("#", style = MaterialTheme.typography.labelSmall, color = CoolSlate, modifier = Modifier.width(20.dp))
        Text("CLUB", style = MaterialTheme.typography.labelSmall, color = CoolSlate, modifier = Modifier.weight(1f))
        StatColHeader("P", statColWidth)
        StatColHeader("W", statColWidth)
        StatColHeader("D", statColWidth)
        StatColHeader("L", statColWidth)
        StatColHeader("GF", statColWidth)
        StatColHeader("GA", statColWidth)
        StatColHeader("GD", statColWidth)
        StatColHeader("PTS", width = ptsColWidth)
    }
}

@Composable
private fun StatColHeader(label: String, width: Int = 24) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = CoolSlate,
        textAlign = TextAlign.End,
        maxLines = 1,
        modifier = Modifier.width(width.dp)
    )
}

@Composable
private fun StandingsTeamRow(
    row: LeagueRow,
    statColWidth: Int,
    ptsColWidth: Int,
    compactCols: Boolean
) {
    val bg = if (row.isChelsea) ChelseaBlueTint else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (row.isChelsea) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(22.dp)
                    .background(ElectricCobalt)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = "${row.position}",
            style = MaterialTheme.typography.titleSmall.merge(ScoreCondensedStyle),
            color = if (row.isChelsea) ElectricCobalt else CoolSlate,
            fontWeight = if (row.isChelsea) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.width(if (row.isChelsea) 14.dp else 20.dp)
        )
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compactCols) 5.dp else 8.dp)
        ) {
            TeamCrestBadge(row.crestUrl, row.tla, row.isChelsea, size = if (compactCols) 20.dp else 24.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.shortName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (row.isChelsea) FontWeight.Bold else FontWeight.Medium,
                    color = if (row.isChelsea) ElectricCobalt else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!row.form.isNullOrBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(top = 2.dp)) {
                        row.form.split(",").takeLast(5).forEach { token ->
                            val dotColor = when (token.trim()) {
                                "W" -> PitchEmerald
                                "D" -> AmberGold
                                "L" -> CrimsonRed
                                else -> CoolSlate
                            }
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }
            }
        }
        StatCell("${row.played}", statColWidth)
        StatCell("${row.won}", statColWidth)
        StatCell("${row.draw}", statColWidth)
        StatCell("${row.lost}", statColWidth)
        StatCell("${row.goalsFor}", statColWidth)
        StatCell("${row.goalsAgainst}", statColWidth)
        StatCell(if (row.goalDifference > 0) "+${row.goalDifference}" else "${row.goalDifference}", statColWidth)
        Text(
            text = "${row.points}",
            style = MaterialTheme.typography.titleMedium.merge(ScoreCondensedStyle),
            fontWeight = FontWeight.Bold,
            color = if (row.isChelsea) ElectricCobalt else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.width(ptsColWidth.dp)
        )
    }
}

@Composable
private fun StatCell(value: String, width: Int = 24) {
    Text(
        text = value,
        style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.End,
        maxLines = 1,
        modifier = Modifier.width(width.dp)
    )
}
