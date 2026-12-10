package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import com.example.ui.theme.CompareArrows
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.DataFeedState
import com.example.data.model.PlayerRatingItem
import com.example.data.model.SquadPositionGroup
import com.example.data.model.SquadPlayer
import com.example.ui.components.BroadcastBadge
import com.example.ui.components.DataUnavailableCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.PlayerBattlesSheet
import com.example.ui.components.SkeletonCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldTint
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ScoreCondensedStyle
import com.example.ui.theme.TabularNumberStyle

@Composable
fun SquadScreen(
    squadState: DataFeedState<List<SquadPlayer>>,
    fanRatings: List<PlayerRatingItem> = emptyList(),
    onSelectPlayer: (String) -> Unit,
    onRetry: () -> Unit
) {
    var selectedGroup by remember { mutableStateOf(SquadPositionGroup.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showCompareSheet by remember { mutableStateOf(false) }

    val squadList = (squadState as? DataFeedState.Ready)?.data.orEmpty()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("CHELSEA SQUAD HUB", style = MaterialTheme.typography.headlineMedium)
                    Text("Senior squad roster, positions & Player Battles", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                }
                if (squadList.size >= 2) {
                    OutlinedButton(
                        onClick = { showCompareSheet = true },
                        modifier = Modifier.testTag("squad_compare_button")
                    ) {
                        Icon(Icons.Filled.CompareArrows, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Compare")
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search player, position, nationality...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("squad_search_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SquadPositionGroup.entries.forEach { group ->
                    FilterChip(
                        selected = selectedGroup == group,
                        onClick = { selectedGroup = group },
                        label = { Text(group.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChelseaRoyalBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("squad_filter_${group.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (squadState) {
                is DataFeedState.Loading -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(5) { SkeletonCard(height = 88.dp) }
                    }
                }
                is DataFeedState.Unavailable -> {
                    DataUnavailableCard(
                        title = "Squad Database Unavailable",
                        message = squadState.reason,
                        onRetry = onRetry
                    )
                }
                is DataFeedState.Ready -> {
                    val q = searchQuery.trim().lowercase()
                    val filtered = squadState.data.filter { player ->
                        val matchesGroup = selectedGroup == SquadPositionGroup.ALL || player.positionGroup == selectedGroup
                        val matchesQuery = q.isEmpty() ||
                            player.name.lowercase().contains(q) ||
                            player.position.lowercase().contains(q) ||
                            player.nationality.lowercase().contains(q)
                        matchesGroup && matchesQuery
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!squadState.notice.isNullOrBlank()) {
                            item {
                                Surface(
                                    color = AmberGoldTint,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = squadState.notice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AmberGold,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                DataUnavailableCard("No Matching Players", "Adjust your position filter or search query.")
                            }
                        } else {
                            items(filtered, key = { it.id }) { player ->
                                SquadPlayerRowCard(
                                    player = player,
                                    onClick = { onSelectPlayer(player.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCompareSheet) {
        PlayerBattlesSheet(
            players = squadList,
            fanRatings = fanRatings,
            onDismiss = { showCompareSheet = false }
        )
    }
}

@Composable
private fun SquadPlayerRowCard(
    player: SquadPlayer,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("player_card_${player.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PlayerAvatarBadge(
                photoUrl = player.photoUrl,
                playerName = player.name,
                shirtNumber = player.shirtNumber,
                size = 52.dp
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(player.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (player.isDemoOrOverrideStats) {
                        BroadcastBadge("Demo", AmberGoldTint, AmberGold)
                    }
                }
                Text(
                    "${player.position} • ${player.nationality}${player.age?.let { " • Age $it" } ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${player.goals ?: "—"} G",
                    style = MaterialTheme.typography.titleSmall.merge(ScoreCondensedStyle),
                    color = ElectricCobalt
                )
                Text(
                    text = "${player.assists ?: "—"} A • ${player.appearances ?: "—"} Apps",
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumberStyle),
                    color = CoolSlate
                )
            }
        }
    }
}
