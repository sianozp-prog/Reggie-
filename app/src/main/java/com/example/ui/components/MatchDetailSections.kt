package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LineupPlayerDto
import com.example.data.model.MatchPredictionItem
import com.example.data.model.MatchStatRow
import com.example.data.model.MatchSummary
import com.example.data.model.PlayerRatingItem
import com.example.data.model.SquadPlayer
import com.example.data.repository.AiStreamState
import com.example.data.repository.SportsMediaRepository
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonRedTint
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.ScoreCondensedStyle
import com.example.ui.theme.TabularNumberStyle
import kotlin.math.roundToInt

@Composable
fun MatchAiTacticalBriefCard(
    match: MatchSummary,
    aiBriefState: AiStreamState,
    onGenerateBrief: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricCobalt)
                    Column {
                        Text("AI TACTICAL BRIEF", style = MaterialTheme.typography.titleMedium)
                        Text("Gemini Match Analysis • Grounded in Live Facts", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                    }
                }
                if (aiBriefState is AiStreamState.Success || aiBriefState is AiStreamState.Error) {
                    OutlinedButton(onClick = onGenerateBrief) {
                        Text("Refresh", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            when (aiBriefState) {
                is AiStreamState.Idle -> {
                    Text(
                        "Generate a structured tactical breakdown for ${match.homeTeamName} vs ${match.awayTeamName} powered by Firebase AI Logic.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoolSlate
                    )
                    Button(
                        onClick = onGenerateBrief,
                        colors = ButtonDefaults.buttonColors(containerColor = ChelseaRoyalBlue),
                        modifier = Modifier.fillMaxWidth().testTag("generate_ai_match_brief_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate AI Tactical Brief")
                    }
                }
                is AiStreamState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ElectricCobalt)
                        Text("Streaming tactical preview...", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                    }
                }
                is AiStreamState.Streaming -> {
                    Text(aiBriefState.text, style = MaterialTheme.typography.bodyMedium)
                }
                is AiStreamState.Success -> {
                    Text(aiBriefState.text, style = MaterialTheme.typography.bodyMedium)
                }
                is AiStreamState.Error -> {
                    Surface(color = CrimsonRedTint, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = aiBriefState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatisticsComparisonCard(
    homeTla: String,
    awayTla: String,
    stats: List<MatchStatRow>
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            .testTag("match_statistics_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(homeTla, style = MaterialTheme.typography.labelLarge, color = ElectricCobalt)
                Text("MATCH STATISTICS", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                Text(awayTla, style = MaterialTheme.typography.labelLarge, color = CoolSlate)
            }
            stats.forEach { row ->
                val homeNum = row.homeValue.replace("%", "").trim().toFloatOrNull()
                val awayNum = row.awayValue.replace("%", "").trim().toFloatOrNull()
                val total = ((homeNum ?: 0f) + (awayNum ?: 0f)).takeIf { it > 0f }
                val homeRatio = if (homeNum != null && total != null) (homeNum / total).coerceIn(0.06f, 0.94f) else 0.5f
                val homeHigher = homeNum != null && awayNum != null && homeNum >= awayNum
                val awayHigher = homeNum != null && awayNum != null && awayNum > homeNum

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = row.homeValue,
                            style = MaterialTheme.typography.titleSmall.merge(ScoreCondensedStyle),
                            color = if (homeHigher) ElectricCobalt else MaterialTheme.colorScheme.onSurface
                        )
                        Text(row.label, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                        Text(
                            text = row.awayValue,
                            style = MaterialTheme.typography.titleSmall.merge(ScoreCondensedStyle),
                            color = if (awayHigher) AmberGold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(homeRatio)
                                .fillMaxHeight()
                                .background(ElectricCobalt)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Box(
                            modifier = Modifier
                                .weight((1f - homeRatio).coerceAtLeast(0.06f))
                                .fillMaxHeight()
                                .background(if (awayHigher) AmberGold else CoolSlate.copy(alpha = 0.55f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LineupCard(
    teamTitle: String,
    formation: String? = null,
    starters: List<LineupPlayerDto>,
    bench: List<LineupPlayerDto>,
    squadPlayers: List<SquadPlayer> = emptyList()
) {
    val photoLookup = remember(squadPlayers) {
        squadPlayers.mapNotNull { p ->
            p.photoUrl?.let { SportsMediaRepository.normalizeName(p.name) to it }
        }.toMap()
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(teamTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (!formation.isNullOrBlank()) {
                    BroadcastBadge(formation, MaterialTheme.colorScheme.surfaceVariant, ElectricCobalt)
                }
            }

            if (starters.isNotEmpty()) {
                FormationPitchGraphic(
                    formation = formation,
                    starters = starters,
                    photoLookup = photoLookup
                )
            }

            starters.forEach { p ->
                val playerName = p.name ?: "Player"
                val faceUrl = SportsMediaRepository.findBestNameMatch(
                    SportsMediaRepository.normalizeName(playerName),
                    photoLookup
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        PlayerAvatarBadge(
                            photoUrl = faceUrl,
                            playerName = playerName,
                            shirtNumber = p.shirtNumber,
                            size = 32.dp
                        )
                        Text("#${p.shirtNumber ?: "-"}  $playerName", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(p.position.orEmpty(), style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                }
            }
            if (bench.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Text("SUBSTITUTES", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                bench.forEach { p ->
                    val playerName = p.name ?: "Sub"
                    val faceUrl = SportsMediaRepository.findBestNameMatch(
                        SportsMediaRepository.normalizeName(playerName),
                        photoLookup
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PlayerAvatarBadge(
                                photoUrl = faceUrl,
                                playerName = playerName,
                                shirtNumber = p.shirtNumber,
                                size = 28.dp
                            )
                            Text("#${p.shirtNumber ?: "-"}  $playerName", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(p.position.orEmpty(), style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                    }
                }
            }
        }
    }
}

@Composable
private fun FormationPitchGraphic(
    formation: String?,
    starters: List<LineupPlayerDto>,
    photoLookup: Map<String, String>
) {
    val lines = remember(formation, starters) {
        distributeStartersByFormation(formation, starters)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(Color(0xFF0E2318))
            .border(1.dp, Color(0xFF1F3D2C), MaterialTheme.shapes.medium)
            .testTag("formation_pitch_view")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val lineColor = Color(0x33F5F7FA)
            val stroke = Stroke(width = 1.5.dp.toPx())
            drawRect(color = lineColor, style = stroke, topLeft = Offset(8f, 8f), size = Size(size.width - 16f, size.height - 16f))
            drawLine(color = lineColor, start = Offset(8f, size.height / 2f), end = Offset(size.width - 8f, size.height / 2f), strokeWidth = 1.5.dp.toPx())
            drawCircle(color = lineColor, radius = size.minDimension * 0.14f, center = Offset(size.width / 2f, size.height / 2f), style = stroke)
            val boxW = size.width * 0.48f
            val boxH = size.height * 0.14f
            drawRect(color = lineColor, topLeft = Offset((size.width - boxW) / 2f, size.height - boxH - 8f), size = Size(boxW, boxH), style = stroke)
            drawRect(color = lineColor, topLeft = Offset((size.width - boxW) / 2f, 8f), size = Size(boxW, boxH), style = stroke)
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Attackers at top, Goalkeeper at bottom
            lines.reversed().forEach { rowPlayers ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowPlayers.forEach { p ->
                        val fullName = p.name ?: "Player"
                        val shortName = fullName.substringAfterLast(" ")
                        val faceUrl = SportsMediaRepository.findBestNameMatch(
                            SportsMediaRepository.normalizeName(fullName),
                            photoLookup
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(62.dp)
                        ) {
                            PlayerAvatarBadge(
                                photoUrl = faceUrl,
                                playerName = fullName,
                                shirtNumber = p.shirtNumber,
                                size = 28.dp,
                                borderColor = ElectricCobalt
                            )
                            Text(
                                text = "${p.shirtNumber?.let { "$it " } ?: ""}$shortName",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun distributeStartersByFormation(
    formation: String?,
    starters: List<LineupPlayerDto>
): List<List<LineupPlayerDto>> {
    if (starters.isEmpty()) return emptyList()
    val parsedCounts = formation
        ?.split("-")
        ?.mapNotNull { it.trim().toIntOrNull() }
        ?.takeIf { it.isNotEmpty() }
    val rowSizes = if (parsedCounts != null && parsedCounts.sum() + 1 == starters.size) {
        listOf(1) + parsedCounts
    } else if (starters.size == 11) {
        listOf(1, 4, 2, 3, 1)
    } else {
        starters.chunked(3).map { it.size }
    }
    val rows = mutableListOf<List<LineupPlayerDto>>()
    var cursor = 0
    for (count in rowSizes) {
        if (cursor >= starters.size) break
        val end = (cursor + count).coerceAtMost(starters.size)
        rows.add(starters.subList(cursor, end))
        cursor = end
    }
    if (cursor < starters.size) {
        rows.add(starters.subList(cursor, starters.size))
    }
    return rows
}

@Composable
fun PredictionBox(
    match: MatchSummary,
    predictions: List<MatchPredictionItem>,
    currentUserId: String,
    onSavePrediction: (Int, Int) -> Unit
) {
    val existingMine = predictions.firstOrNull { it.userId == currentUserId }
    var homeGoals by remember(existingMine) { mutableIntStateOf(existingMine?.homeGoals?.toInt() ?: 2) }
    var awayGoals by remember(existingMine) { mutableIntStateOf(existingMine?.awayGoals?.toInt() ?: 1) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("PREDICT & WIN", style = MaterialTheme.typography.titleMedium)
                BroadcastBadge("Community Points", ChelseaRoyalBlue.copy(alpha = 0.2f), ElectricCobalt)
            }
            Text(
                "Scoring: +30 pts exact score • +10 pts correct result • +5 pts entry (supporter bragging rights only, no prizes or gambling).",
                style = MaterialTheme.typography.bodySmall,
                color = CoolSlate
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScoreStepper(match.homeTla, homeGoals) { homeGoals = it }
                Text(":", style = MaterialTheme.typography.headlineLarge.merge(ScoreCondensedStyle))
                ScoreStepper(match.awayTla, awayGoals) { awayGoals = it }
            }
            Button(
                onClick = { onSavePrediction(homeGoals, awayGoals) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_prediction_button")
            ) {
                Text(if (existingMine != null) "Update Prediction" else "Submit Prediction")
            }
            if (predictions.isNotEmpty()) {
                Text(
                    "Community Consensus (${predictions.size} entries): Avg ${
                        String.format("%.1f", predictions.map { it.homeGoals }.average())
                    } - ${
                        String.format("%.1f", predictions.map { it.awayGoals }.average())
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = PitchEmerald
                )
            }
        }
    }
}

@Composable
private fun ScoreStepper(label: String, value: Int, onChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = CoolSlate)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onChange((value - 1).coerceAtLeast(0)) }) {
                Icon(Icons.Filled.Remove, contentDescription = "Decrease $label goals")
            }
            Text(
                "$value",
                style = MaterialTheme.typography.displayMedium.merge(ScoreCondensedStyle),
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(onClick = { onChange((value + 1).coerceAtMost(20)) }) {
                Icon(Icons.Filled.Add, contentDescription = "Increase $label goals")
            }
        }
    }
}

@Composable
fun PlayerRatingsBox(
    squadPlayers: List<SquadPlayer>,
    ratings: List<PlayerRatingItem>,
    currentUserId: String,
    onRatePlayer: (String, String, Int) -> Unit
) {
    val playersToRate = squadPlayers.take(8)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = AmberGold)
                Text("CHELSEA FAN PLAYER RATINGS (1–10)", style = MaterialTheme.typography.titleMedium)
            }
            if (playersToRate.isEmpty()) {
                Text("Load squad roster to rate Chelsea players.", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
            } else {
                playersToRate.forEach { player ->
                    val playerRatingsList = ratings.filter { it.playerId == player.id }
                    val myRating = playerRatingsList.firstOrNull { it.userId == currentUserId }?.rating?.toInt()
                    var sliderVal by remember(myRating) { mutableStateOf((myRating ?: 7).toFloat()) }
                    val avg = if (playerRatingsList.isNotEmpty()) {
                        String.format("%.1f", playerRatingsList.map { it.rating }.average())
                    } else "—"

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                PlayerAvatarBadge(
                                    photoUrl = player.photoUrl,
                                    playerName = player.name,
                                    shirtNumber = player.shirtNumber,
                                    size = 38.dp
                                )
                                Text("#${player.shirtNumber ?: "-"} ${player.name}", style = MaterialTheme.typography.titleSmall)
                            }
                            Text(
                                "Avg: $avg  •  Yours: ${sliderVal.roundToInt()}/10",
                                style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                                color = ElectricCobalt
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Slider(
                                value = sliderVal,
                                onValueChange = { sliderVal = it },
                                valueRange = 1f..10f,
                                steps = 8,
                                colors = SliderDefaults.colors(
                                    thumbColor = ElectricCobalt,
                                    activeTrackColor = ChelseaRoyalBlue
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onRatePlayer(player.id, player.name, sliderVal.roundToInt()) },
                                colors = ButtonDefaults.buttonColors(containerColor = ChelseaRoyalBlue),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Rate", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}
