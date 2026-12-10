package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ArticleItem
import com.example.data.model.TransferItem
import com.example.ui.components.BroadcastBadge
import com.example.ui.components.DataUnavailableCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SkeletonCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldTint
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonRedTint
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldTint
import com.example.ui.viewmodel.UiState

private enum class TransferFilter(val label: String) {
    ALL("All"),
    CONFIRMED("Official"),
    RUMOUR("Rumours"),
    INCOMING("Incoming"),
    OUTGOING("Outgoing"),
    LOANS("Loans"),
    CONTRACTS("Contracts")
}

@Composable
fun TransfersScreen(
    transfersState: UiState<List<TransferItem>>,
    transferArticles: List<ArticleItem> = emptyList(),
    bookmarkedIds: Set<String> = emptySet(),
    onOpenArticle: (ArticleItem) -> Unit = {},
    onToggleBookmark: (ArticleItem, Boolean) -> Unit = { _, _ -> }
) {
    var selectedFilter by remember { mutableStateOf(TransferFilter.ALL) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("CHELSEA TRANSFER CENTRE", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Official confirmed deals & contract updates are strictly separated from rumours.",
                style = MaterialTheme.typography.bodySmall,
                color = CoolSlate
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransferFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChelseaRoyalBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("transfer_filter_${filter.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (transfersState) {
                is UiState.Loading -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(4) { SkeletonCard(height = 130.dp) }
                    }
                }
                is UiState.Error -> {
                    DataUnavailableCard("Transfers Unavailable", transfersState.message)
                }
                is UiState.Success -> {
                    val filtered = transfersState.data.filter { item ->
                        when (selectedFilter) {
                            TransferFilter.ALL -> true
                            TransferFilter.CONFIRMED -> item.status == "CONFIRMED"
                            TransferFilter.RUMOUR -> item.status == "RUMOUR"
                            TransferFilter.INCOMING -> item.direction == "INCOMING" && item.dealType != "CONTRACT_UPDATE"
                            TransferFilter.OUTGOING -> item.direction == "OUTGOING"
                            TransferFilter.LOANS -> item.dealType == "LOAN"
                            TransferFilter.CONTRACTS -> item.dealType == "CONTRACT_UPDATE"
                        }
                    }

                    val confirmedDeals = filtered.filter { it.status == "CONFIRMED" }
                    val rumourStories = filtered.filter { it.status != "CONFIRMED" }

                    if (filtered.isEmpty()) {
                        DataUnavailableCard("No Matching Transfers", "No transfer or contract records match this filter.")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (confirmedDeals.isNotEmpty()) {
                                item(key = "header_confirmed") {
                                    TransferSectionBanner(
                                        title = "OFFICIAL CONFIRMED TRANSFERS (${confirmedDeals.size})",
                                        subtitle = "Verified club announcements, loans & contract extensions",
                                        accentColor = PitchEmerald,
                                        containerColor = PitchEmeraldTint,
                                        isConfirmed = true
                                    )
                                }
                                items(confirmedDeals, key = { "confirmed_${it.id}" }) { item ->
                                    TransferTrackerCard(item)
                                }
                            }

                            if (rumourStories.isNotEmpty()) {
                                item(key = "header_rumours") {
                                    TransferSectionBanner(
                                        title = "TRANSFER RUMOURS & REPORTS (${rumourStories.size})",
                                        subtitle = "Media speculation — not officially confirmed by Chelsea FC",
                                        accentColor = AmberGold,
                                        containerColor = AmberGoldTint,
                                        isConfirmed = false
                                    )
                                }
                                items(rumourStories, key = { "rumour_${it.id}" }) { item ->
                                    TransferTrackerCard(item)
                                }
                            }

                            if (transferArticles.isNotEmpty()) {
                                item(key = "header_transfer_news") {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    SectionHeaderRow(title = "TRANSFER DESK COVERAGE")
                                }
                                items(transferArticles, key = { "tr_art_${it.id}" }) { art ->
                                    NewsCard(
                                        article = art,
                                        isBookmarked = art.id in bookmarkedIds,
                                        onToggleBookmark = { onToggleBookmark(art, art.id in bookmarkedIds) },
                                        onClick = { onOpenArticle(art) }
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
private fun TransferSectionBanner(
    title: String,
    subtitle: String,
    accentColor: Color,
    containerColor: Color,
    isConfirmed: Boolean
) {
    Surface(
        color = containerColor,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isConfirmed) Icons.Filled.CheckCircle else Icons.Filled.Info,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = accentColor)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
            }
        }
    }
}

@Composable
private fun TransferTrackerCard(item: TransferItem) {
    val isConfirmed = item.status == "CONFIRMED"
    val borderColor = if (isConfirmed) PitchEmerald else AmberGold
    val dealLabel = when (item.dealType) {
        "CONTRACT_UPDATE" -> "CONTRACT UPDATE"
        else -> item.dealType
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor.copy(alpha = 0.55f), MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BroadcastBadge(
                        text = if (isConfirmed) "OFFICIAL" else "RUMOUR",
                        containerColor = if (isConfirmed) PitchEmeraldTint else AmberGoldTint,
                        contentColor = if (isConfirmed) PitchEmerald else AmberGold
                    )
                    BroadcastBadge(
                        text = dealLabel,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = ElectricCobalt
                    )
                    if (item.demoData) {
                        BroadcastBadge("DEMO", AmberGoldTint, AmberGold)
                    }
                }
                if (item.dealType != "CONTRACT_UPDATE") {
                    BroadcastBadge(
                        text = item.direction,
                        containerColor = if (item.direction == "INCOMING") PitchEmeraldTint else CrimsonRedTint,
                        contentColor = if (item.direction == "INCOMING") PitchEmerald else CrimsonRed
                    )
                }
            }

            Text(item.playerName, style = MaterialTheme.typography.titleLarge)
            Text(
                if (item.dealType == "CONTRACT_UPDATE") {
                    "${item.position}  •  ${item.clubTo} Contract Extension"
                } else {
                    "${item.position}  •  ${item.clubFrom}  →  ${item.clubTo}"
                },
                style = MaterialTheme.typography.titleSmall,
                color = ElectricCobalt
            )
            Text(item.summary, style = MaterialTheme.typography.bodyMedium, color = CoolSlate)

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Fee / Terms: ${item.feeText}", style = MaterialTheme.typography.labelMedium)
                Text("${item.sourceName} • ${item.publishedDateText}", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
            }
        }
    }
}
