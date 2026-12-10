package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import com.example.ui.theme.CompareArrows
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.example.data.model.PlayerRatingItem
import com.example.data.model.SquadPlayer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.ScoreCondensedStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerBattlesSheet(
    players: List<SquadPlayer>,
    initialPlayerId: String? = null,
    fanRatings: List<PlayerRatingItem> = emptyList(),
    onDismiss: () -> Unit
) {
    var pickingSlotA by remember { mutableStateOf(true) }
    var playerAId by remember(players, initialPlayerId) {
        mutableStateOf(initialPlayerId ?: players.firstOrNull()?.id.orEmpty())
    }
    var playerBId by remember(players, initialPlayerId) {
        mutableStateOf(
            players.firstOrNull { it.id != (initialPlayerId ?: players.firstOrNull()?.id) }?.id
                ?: players.firstOrNull()?.id.orEmpty()
        )
    }

    val playerA = players.firstOrNull { it.id == playerAId } ?: players.firstOrNull()
    val playerB = players.firstOrNull { it.id == playerBId } ?: players.getOrNull(1) ?: playerA
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.CompareArrows, contentDescription = null, tint = ElectricCobalt)
                    Column {
                        Text("PLAYER BATTLES", style = MaterialTheme.typography.headlineSmall)
                        Text("Side-by-side Chelsea squad comparison", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close comparison")
                }
            }

            if (players.size < 2 || playerA == null || playerB == null) {
                DataUnavailableCard(
                    title = "Not Enough Players",
                    message = "Load at least two Chelsea squad players to compare stats."
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = pickingSlotA,
                        onClick = { pickingSlotA = true },
                        label = { Text("Slot A: ${playerA.name.substringAfterLast(" ")}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCobalt,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = !pickingSlotA,
                        onClick = { pickingSlotA = false },
                        label = { Text("Slot B: ${playerB.name.substringAfterLast(" ")}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberGold,
                            selectedLabelColor = Color.Black
                        )
                    )
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    players.forEach { candidate ->
                        val isSelected = if (pickingSlotA) candidate.id == playerA.id else candidate.id == playerB.id
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (pickingSlotA) playerAId = candidate.id else playerBId = candidate.id
                            },
                            label = { Text("#${candidate.shirtNumber ?: "-"} ${candidate.name}") }
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                        .testTag("player_battles_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            ComparePlayerHeader(playerA, ElectricCobalt, Modifier.weight(1f))
                            Text("VS", style = MaterialTheme.typography.titleMedium, color = CoolSlate, modifier = Modifier.padding(top = 14.dp, start = 6.dp, end = 6.dp))
                            ComparePlayerHeader(playerB, AmberGold, Modifier.weight(1f))
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        CompareStatLine("Position", playerA.positionGroup.label, playerB.positionGroup.label)
                        CompareStatLine("Age", playerA.age?.toString() ?: "—", playerB.age?.toString() ?: "—", playerA.age?.toDouble(), playerB.age?.toDouble(), higherIsBetter = false, showBar = false)
                        CompareStatLine("Appearances", playerA.appearances?.toString() ?: "—", playerB.appearances?.toString() ?: "—", playerA.appearances?.toDouble(), playerB.appearances?.toDouble())
                        CompareStatLine("Starts", playerA.starts?.toString() ?: "—", playerB.starts?.toString() ?: "—", playerA.starts?.toDouble(), playerB.starts?.toDouble())
                        CompareStatLine("Goals", playerA.goals?.toString() ?: "—", playerB.goals?.toString() ?: "—", playerA.goals?.toDouble(), playerB.goals?.toDouble())
                        CompareStatLine("Assists", playerA.assists?.toString() ?: "—", playerB.assists?.toString() ?: "—", playerA.assists?.toDouble(), playerB.assists?.toDouble())
                        CompareStatLine("Minutes", playerA.minutesPlayed?.toString() ?: "—", playerB.minutesPlayed?.toString() ?: "—", playerA.minutesPlayed?.toDouble(), playerB.minutesPlayed?.toDouble())

                        if (playerA.expectedGoals != null || playerB.expectedGoals != null) {
                            CompareStatLine(
                                "xG",
                                playerA.expectedGoals?.let { String.format(Locale.US, "%.2f", it) } ?: "—",
                                playerB.expectedGoals?.let { String.format(Locale.US, "%.2f", it) } ?: "—",
                                playerA.expectedGoals,
                                playerB.expectedGoals
                            )
                        }
                        if (playerA.expectedAssists != null || playerB.expectedAssists != null) {
                            CompareStatLine(
                                "xA",
                                playerA.expectedAssists?.let { String.format(Locale.US, "%.2f", it) } ?: "—",
                                playerB.expectedAssists?.let { String.format(Locale.US, "%.2f", it) } ?: "—",
                                playerA.expectedAssists,
                                playerB.expectedAssists
                            )
                        }
                        if (playerA.passAccuracy != null || playerB.passAccuracy != null) {
                            CompareStatLine(
                                "Pass Accuracy",
                                playerA.passAccuracy?.let { "$it%" } ?: "—",
                                playerB.passAccuracy?.let { "$it%" } ?: "—",
                                playerA.passAccuracy?.toDouble(),
                                playerB.passAccuracy?.toDouble()
                            )
                        }
                        if (playerA.tackles != null || playerB.tackles != null) {
                            CompareStatLine(
                                "Tackles",
                                playerA.tackles?.toString() ?: "—",
                                playerB.tackles?.toString() ?: "—",
                                playerA.tackles?.toDouble(),
                                playerB.tackles?.toDouble()
                            )
                        }
                        if (playerA.interceptions != null || playerB.interceptions != null) {
                            CompareStatLine(
                                "Interceptions",
                                playerA.interceptions?.toString() ?: "—",
                                playerB.interceptions?.toString() ?: "—",
                                playerA.interceptions?.toDouble(),
                                playerB.interceptions?.toDouble()
                            )
                        }

                        CompareStatLine("Clean Sheets", playerA.cleanSheets?.toString() ?: "—", playerB.cleanSheets?.toString() ?: "—", playerA.cleanSheets?.toDouble(), playerB.cleanSheets?.toDouble())

                        val ratingA = fanRatings.filter { it.playerId == playerA.id }.takeIf { it.isNotEmpty() }?.map { it.rating }?.average()
                            ?: playerA.averageRating
                        val ratingB = fanRatings.filter { it.playerId == playerB.id }.takeIf { it.isNotEmpty() }?.map { it.rating }?.average()
                            ?: playerB.averageRating
                        CompareStatLine(
                            label = "Rating",
                            leftText = ratingA?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                            rightText = ratingB?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                            leftNum = ratingA,
                            rightNum = ratingB
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ComparePlayerHeader(
    player: SquadPlayer,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        PlayerAvatarBadge(
            photoUrl = player.photoUrl,
            playerName = player.name,
            shirtNumber = player.shirtNumber,
            size = 56.dp,
            borderColor = accent
        )
        Text(
            text = player.name,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = player.nationality,
            style = MaterialTheme.typography.labelSmall,
            color = CoolSlate
        )
    }
}

@Composable
private fun CompareStatLine(
    label: String,
    leftText: String,
    rightText: String,
    leftNum: Double? = null,
    rightNum: Double? = null,
    higherIsBetter: Boolean = true,
    showBar: Boolean = true
) {
    val leftWins = leftNum != null && rightNum != null &&
        ((higherIsBetter && leftNum > rightNum) || (!higherIsBetter && leftNum < rightNum))
    val rightWins = leftNum != null && rightNum != null &&
        ((higherIsBetter && rightNum > leftNum) || (!higherIsBetter && rightNum < leftNum))

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = leftText,
                style = MaterialTheme.typography.titleSmall.merge(ScoreCondensedStyle),
                fontWeight = if (leftWins) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (leftWins) PitchEmerald else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = CoolSlate,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1.2f)
            )
            Text(
                text = rightText,
                style = MaterialTheme.typography.titleSmall.merge(ScoreCondensedStyle),
                fontWeight = if (rightWins) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (rightWins) PitchEmerald else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
        if (showBar && (leftNum != null || rightNum != null)) {
            val l = (leftNum ?: 0.0).coerceAtLeast(0.0).toFloat()
            val r = (rightNum ?: 0.0).coerceAtLeast(0.0).toFloat()
            val sum = (l + r).takeIf { it > 0f }
            if (sum != null) {
                val leftRatio = (l / sum).coerceIn(0.06f, 0.94f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(leftRatio)
                            .fillMaxHeight()
                            .background(ElectricCobalt)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .weight((1f - leftRatio).coerceAtLeast(0.06f))
                            .fillMaxHeight()
                            .background(AmberGold)
                    )
                }
            }
        }
    }
}
