package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.ui.theme.CompareArrows
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.PlayerRatingItem
import com.example.data.model.SquadPositionGroup
import com.example.data.model.SquadPlayer
import com.example.ui.components.BroadcastBadge
import com.example.ui.components.DataUnavailableCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.PlayerBattlesSheet
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldTint
import com.example.ui.theme.ScoreCondensedStyle
import com.example.ui.theme.TabularNumberStyle
import java.util.Locale

private data class StatEntry(val label: String, val value: String, val highlight: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerProfileScreen(
    player: SquadPlayer?,
    allPlayers: List<SquadPlayer> = emptyList(),
    fanRatings: List<PlayerRatingItem>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showCompare by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text("PLAYER PROFILE", style = MaterialTheme.typography.headlineSmall) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Squad")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (player == null) {
                Box(modifier = Modifier.widthIn(max = 860.dp).padding(16.dp)) {
                    DataUnavailableCard("Player Not Found", "Return to Squad Hub to select a player.")
                }
            } else {
                val playerFanRatings = fanRatings.filter { it.playerId == player.id }
                val fanAvg = if (playerFanRatings.isNotEmpty()) {
                    String.format(Locale.US, "%.1f", playerFanRatings.map { it.rating }.average())
                } else {
                    player.averageRating?.let { String.format(Locale.US, "%.1f", it) } ?: "—"
                }

                val positionStats = remember(player, fanAvg) {
                    buildPositionRelevantStats(player, fanAvg)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 860.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header with FotMob circular close-up headshot
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                PlayerAvatarBadge(
                                    photoUrl = player.photoUrl,
                                    playerName = player.name,
                                    shirtNumber = player.shirtNumber,
                                    size = 76.dp,
                                    borderColor = ElectricCobalt
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        BroadcastBadge(player.position, ChelseaRoyalBlue, Color.White)
                                        player.shirtNumber?.let {
                                            BroadcastBadge("#$it", MaterialTheme.colorScheme.surfaceVariant, ElectricCobalt)
                                        }
                                    }
                                    Text(player.name, style = MaterialTheme.typography.headlineMedium)
                                    Text(
                                        "${player.nationality} • Age ${player.age ?: "—"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CoolSlate
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                BioChip("HEIGHT", player.heightCm?.let { "${it} cm" } ?: "—", Modifier.weight(1f))
                                BioChip("FOOT", player.preferredFoot ?: "—", Modifier.weight(1f))
                                BioChip("CONTRACT", player.contractUntil ?: "—", Modifier.weight(1f))
                            }
                        }
                    }

                    // Position-relevant performance statistics
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                            .testTag("player_stats_section")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("SEASON PERFORMANCE STATISTICS", style = MaterialTheme.typography.titleMedium)
                            positionStats.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { stat ->
                                        StatTile(
                                            label = stat.label,
                                            value = stat.value,
                                            highlight = stat.highlight,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // Performance Rating Graph & Recent Matches
                    val graphRatings = remember(player.recentPerformances, playerFanRatings) {
                        if (player.recentPerformances.isNotEmpty()) {
                            player.recentPerformances.map { it.opponentLabel to it.rating }
                        } else {
                            playerFanRatings.takeLast(6).mapIndexed { index, r -> "Fan #${index + 1}" to r.rating.toDouble() }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("RECENT MATCH RATINGS", style = MaterialTheme.typography.titleMedium)
                            if (graphRatings.isEmpty()) {
                                Text(
                                    "No recent match-by-match rating history is currently published for ${player.name}. Rate matches in Match Centre -> Ratings to build supporter form.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoolSlate
                                )
                            } else {
                                RatingLineChart(points = graphRatings)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    graphRatings.forEach { (label, rating) ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    String.format(Locale.US, "%.1f", rating),
                                                    style = MaterialTheme.typography.titleSmall.merge(ScoreCondensedStyle),
                                                    color = if (rating >= 7.5) PitchEmerald else ElectricCobalt
                                                )
                                                Text(label, style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Career & Competition Breakdown (only shown when real data exists)
                    if (player.competitionBreakdown.isNotEmpty() || player.careerAppearances != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("CAREER & COMPETITIONS", style = MaterialTheme.typography.titleMedium)
                                if (player.careerAppearances != null) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Career Apps", player.careerAppearances.toString(), Modifier.weight(1f))
                                        StatTile("Career Goals", (player.careerGoals ?: 0).toString(), Modifier.weight(1f))
                                        StatTile("Career Assists", (player.careerAssists ?: 0).toString(), Modifier.weight(1f))
                                    }
                                }
                                player.competitionBreakdown.forEach { split ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(split.competition, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                        Text(
                                            "${split.appearances} Apps • ${split.goals}G ${split.assists}A",
                                            style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                                            color = CoolSlate
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (allPlayers.size >= 2) {
                        Button(
                            onClick = { showCompare = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ChelseaRoyalBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_compare_button")
                        ) {
                            Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Compare in Player Battles")
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("SCOUTING & ROLE PROFILE", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = player.bio?.takeIf { it.isNotBlank() }
                                    ?: "Official Football-Data.org squad metadata displayed. Extended seasonal metrics appear here whenever provided by the Football-Data feed or ONLYCFC Admin records.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoolSlate
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCompare && player != null) {
        PlayerBattlesSheet(
            players = allPlayers,
            initialPlayerId = player.id,
            fanRatings = fanRatings,
            onDismiss = { showCompare = false }
        )
    }
}

private fun buildPositionRelevantStats(player: SquadPlayer, fanAvg: String): List<StatEntry> {
    val list = mutableListOf(
        StatEntry("Appearances", player.appearances?.toString() ?: "—"),
        StatEntry("Starts", player.starts?.toString() ?: "—"),
        StatEntry("Minutes", player.minutesPlayed?.toString() ?: "—"),
        StatEntry("Rating", fanAvg, highlight = true)
    )
    when (player.positionGroup) {
        SquadPositionGroup.GOALKEEPER -> {
            list.add(StatEntry("Clean Sheets", player.cleanSheets?.toString() ?: "—"))
            player.passAccuracy?.let { list.add(StatEntry("Pass Acc.", "$it%")) }
            player.yellowCards?.let { list.add(StatEntry("Yellow Cards", it.toString())) }
            player.redCards?.let { list.add(StatEntry("Red Cards", it.toString())) }
        }
        SquadPositionGroup.DEFENDER -> {
            list.add(StatEntry("Clean Sheets", player.cleanSheets?.toString() ?: "—"))
            list.add(StatEntry("Goals", player.goals?.toString() ?: "—"))
            list.add(StatEntry("Assists", player.assists?.toString() ?: "—"))
            player.tackles?.let { list.add(StatEntry("Tackles", it.toString())) }
            player.interceptions?.let { list.add(StatEntry("Interceptions", it.toString())) }
            player.clearances?.let { list.add(StatEntry("Clearances", it.toString())) }
            player.duelsWon?.let { list.add(StatEntry("Duels Won", it.toString())) }
            player.passAccuracy?.let { list.add(StatEntry("Pass Acc.", "$it%")) }
            player.yellowCards?.let { list.add(StatEntry("Yellow Cards", it.toString())) }
        }
        else -> {
            list.add(StatEntry("Goals", player.goals?.toString() ?: "—"))
            list.add(StatEntry("Assists", player.assists?.toString() ?: "—"))
            player.expectedGoals?.let { list.add(StatEntry("xG", String.format(Locale.US, "%.2f", it))) }
            player.expectedAssists?.let { list.add(StatEntry("xA", String.format(Locale.US, "%.2f", it))) }
            player.shots?.let { list.add(StatEntry("Shots", it.toString())) }
            player.shotsOnTarget?.let { list.add(StatEntry("On Target", it.toString())) }
            player.chancesCreated?.let { list.add(StatEntry("Chances", it.toString())) }
            player.keyPasses?.let { list.add(StatEntry("Key Passes", it.toString())) }
            player.passAccuracy?.let { list.add(StatEntry("Pass Acc.", "$it%")) }
            player.successfulDribbles?.let { list.add(StatEntry("Dribbles", it.toString())) }
            player.tackles?.let { list.add(StatEntry("Tackles", it.toString())) }
            player.duelsWon?.let { list.add(StatEntry("Duels Won", it.toString())) }
            player.yellowCards?.let { list.add(StatEntry("Yellow Cards", it.toString())) }
        }
    }
    return list
}

@Composable
private fun BioChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = CoolSlate)
        Text(value, style = MaterialTheme.typography.titleSmall.merge(TabularNumberStyle))
    }
}

@Composable
private fun RatingLineChart(points: List<Pair<String, Double>>) {
    val outlineColor = MaterialTheme.colorScheme.outline
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .padding(vertical = 4.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minR = 4.0f
            val maxR = 10.0f
            val stepX = if (points.size > 1) size.width / (points.size - 1) else size.width / 2f
            drawLine(
                color = outlineColor,
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 1.dp.toPx()
            )
            val path = Path()
            val coords = points.mapIndexed { idx, (_, r) ->
                val x = if (points.size > 1) idx * stepX else size.width / 2f
                val norm = ((r.toFloat().coerceIn(minR, maxR) - minR) / (maxR - minR))
                val y = size.height - (norm * (size.height - 16f)) - 8f
                Offset(x, y)
            }
            coords.forEachIndexed { idx, offset ->
                if (idx == 0) path.moveTo(offset.x, offset.y) else path.lineTo(offset.x, offset.y)
            }
            if (coords.size > 1) {
                drawPath(path = path, color = ElectricCobalt, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
            }
            coords.forEach { offset ->
                drawCircle(color = PitchEmerald, radius = 4.5.dp.toPx(), center = offset)
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        color = if (highlight) PitchEmeraldTint else MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.border(
            1.dp,
            if (highlight) PitchEmerald else MaterialTheme.colorScheme.outline,
            MaterialTheme.shapes.medium
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.merge(ScoreCondensedStyle),
                color = if (highlight) PitchEmerald else MaterialTheme.colorScheme.onSurface
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = CoolSlate)
        }
    }
}
