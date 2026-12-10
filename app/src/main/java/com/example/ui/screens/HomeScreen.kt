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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.Bookmark
import com.example.ui.theme.EmojiEvents
import com.example.ui.theme.Forum
import com.example.ui.theme.Groups
import com.example.ui.theme.Leaderboard
import com.example.ui.theme.Newspaper
import com.example.ui.theme.SportsSoccer
import androidx.compose.material.icons.filled.Star
import com.example.ui.theme.SwapHoriz
import com.example.ui.theme.BookmarkBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArticleItem
import com.example.data.model.CommunityPostItem
import com.example.data.model.DataFeedState
import com.example.data.model.EditorialConfig
import com.example.data.model.LeagueRow
import com.example.data.model.MatchSummary
import com.example.data.model.NewsCategory
import com.example.data.model.SquadPlayer
import com.example.data.model.TransferItem
import com.example.data.model.UserProfile
import com.example.data.repository.SportsMediaRepository
import com.example.ui.components.ArticleCoverImage
import com.example.ui.components.BroadcastBadge
import com.example.ui.components.DataUnavailableCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SkeletonCard
import com.example.ui.components.TeamCrestBadge
import com.example.ui.components.formatCountdown
import com.example.ui.components.formatMatchKickoff
import com.example.ui.components.formatTimestampShort
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldTint
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldTint
import com.example.ui.theme.ScoreCondensedStyle
import com.example.ui.theme.TabularNumberStyle
import com.example.ui.viewmodel.UiState
import java.time.Duration
import java.time.Instant
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    articlesState: UiState<List<ArticleItem>>,
    matchesState: DataFeedState<List<MatchSummary>>,
    standingsState: DataFeedState<Map<String, List<LeagueRow>>>,
    transfersState: UiState<List<TransferItem>>,
    postsState: UiState<List<CommunityPostItem>>,
    editorialConfig: EditorialConfig,
    userProfile: UserProfile?,
    myChelseaTopics: Set<String>,
    communityPoints: Int,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (ArticleItem, Boolean) -> Unit,
    onOpenArticle: (ArticleItem) -> Unit,
    onOpenMatch: (String) -> Unit,
    onNavigateSection: (String) -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenTacticianAi: () -> Unit,
    onRetryFeeds: () -> Unit,
    squadState: DataFeedState<List<SquadPlayer>> = DataFeedState.Loading,
    chelseaMediaGallery: List<String> = emptyList(),
    onOpenNewsCentre: () -> Unit = {},
    onSelectPlayer: (String) -> Unit = {}
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    var selectedNewsTopic by remember { mutableStateOf("FOR_YOU") }
    var visibleArticleCount by remember(selectedNewsTopic) { mutableIntStateOf(5) }

    val articles = (articlesState as? UiState.Success)?.data.orEmpty()
    val featuredArticle = articles.firstOrNull { it.id == editorialConfig.featuredArticleId }
        ?: articles.firstOrNull { it.featured }
        ?: articles.firstOrNull()
    val remainingArticles = remember(articles, featuredArticle, selectedNewsTopic, myChelseaTopics) {
        articles.filter { it.id != featuredArticle?.id }.filter { article ->
            when (selectedNewsTopic) {
                "FOR_YOU" -> myChelseaTopics.isEmpty() || myChelseaTopics.any { NewsCategory.matchesFilter(article.category, it) }
                "ALL" -> true
                else -> NewsCategory.matchesFilter(article.category, selectedNewsTopic)
            }
        }
    }
    val pagedArticles = remainingArticles.take(visibleArticleCount)
    val squadPlayers = (squadState as? DataFeedState.Ready)?.data.orEmpty()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Adaptive Matchday Pulse (Live Indicator / Next Fixture + Latest Result)
            item {
                SectionHeaderRow(
                    title = "MATCHDAY PULSE",
                    actionLabel = "All Matches",
                    onActionClick = { onNavigateSection("matches") }
                )
                Spacer(modifier = Modifier.height(6.dp))
                when (matchesState) {
                    is DataFeedState.Loading -> SkeletonCard(height = 146.dp)
                    is DataFeedState.Unavailable -> DataUnavailableCard(
                        title = "Live Fixtures Unavailable",
                        message = matchesState.reason,
                        onRetry = onRetryFeeds
                    )
                    is DataFeedState.Ready -> {
                        val liveMatch = matchesState.data.firstOrNull { it.isLive }
                        val upcomingList = matchesState.data.filter { it.isUpcoming }.sortedBy { it.utcDateIso }
                        val nextUpcoming = upcomingList.firstOrNull()
                        val latestResult = matchesState.data.filter { it.isFinished }.maxByOrNull { it.utcDateIso }

                        val recentPostMatch = latestResult != null && nextUpcoming?.let { upcoming ->
                            val hoursUntilNext = runCatching {
                                Duration.between(Instant.ofEpochMilli(nowMillis), Instant.parse(upcoming.utcDateIso)).toHours()
                            }.getOrDefault(72L)
                            val hoursSinceResult = runCatching {
                                Duration.between(Instant.parse(latestResult.utcDateIso), Instant.ofEpochMilli(nowMillis)).toHours()
                            }.getOrDefault(99L)
                            hoursSinceResult in 0..36 && hoursUntilNext > 36
                        } ?: (liveMatch == null && nextUpcoming == null && latestResult != null)

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            when {
                                liveMatch != null -> {
                                    HomeMatchSpotlightCard(
                                        match = liveMatch,
                                        modeLabel = "LIVE IN PLAY",
                                        nowMillis = nowMillis,
                                        onClick = { onOpenMatch(liveMatch.id) }
                                    )
                                    if (latestResult != null && latestResult.id != liveMatch.id) {
                                        HomeSecondaryMatchStrip(
                                            badgeText = "FT",
                                            label = "LATEST RESULT • ${latestResult.competitionName}",
                                            summary = "${latestResult.homeTeamName} ${latestResult.homeScore ?: "-"} : ${latestResult.awayScore ?: "-"} ${latestResult.awayTeamName}",
                                            onClick = { onOpenMatch(latestResult.id) }
                                        )
                                    }
                                }
                                recentPostMatch && latestResult != null -> {
                                    HomeMatchSpotlightCard(
                                        match = latestResult,
                                        modeLabel = "LATEST RESULT • RATE XI",
                                        nowMillis = nowMillis,
                                        onClick = { onOpenMatch(latestResult.id) }
                                    )
                                    if (nextUpcoming != null) {
                                        HomeSecondaryMatchStrip(
                                            badgeText = formatCountdown(nextUpcoming.utcDateIso, nowMillis),
                                            label = "NEXT FIXTURE • ${nextUpcoming.competitionName}",
                                            summary = "${nextUpcoming.homeTeamName} vs ${nextUpcoming.awayTeamName}",
                                            onClick = { onOpenMatch(nextUpcoming.id) }
                                        )
                                    }
                                }
                                nextUpcoming != null -> {
                                    val hoursUntil = runCatching {
                                        Duration.between(Instant.ofEpochMilli(nowMillis), Instant.parse(nextUpcoming.utcDateIso)).toHours()
                                    }.getOrDefault(99L)
                                    HomeMatchSpotlightCard(
                                        match = nextUpcoming,
                                        modeLabel = if (hoursUntil in 0..24) "MATCHDAY COUNTDOWN" else "NEXT FIXTURE",
                                        nowMillis = nowMillis,
                                        onClick = { onOpenMatch(nextUpcoming.id) }
                                    )
                                    if (latestResult != null) {
                                        HomeSecondaryMatchStrip(
                                            badgeText = "FT",
                                            label = "LATEST RESULT • ${latestResult.competitionName}",
                                            summary = "${latestResult.homeTeamName} ${latestResult.homeScore ?: "-"} : ${latestResult.awayScore ?: "-"} ${latestResult.awayTeamName}",
                                            onClick = { onOpenMatch(latestResult.id) }
                                        )
                                    }
                                }
                                else -> {
                                    DataUnavailableCard("No Chelsea Fixtures", "No fixtures returned for Chelsea FC.", onRetry = onRetryFeeds)
                                }
                            }

                            if (upcomingList.size > 1) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    upcomingList.drop(1).take(4).forEach { fixture ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = MaterialTheme.shapes.medium,
                                            modifier = Modifier
                                                .width(190.dp)
                                                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                                                .clickable { onOpenMatch(fixture.id) }
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(fixture.competitionName, style = MaterialTheme.typography.labelSmall, color = ElectricCobalt, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("${fixture.homeTla} vs ${fixture.awayTla}", style = MaterialTheme.typography.titleSmall)
                                                Text(formatMatchKickoff(fixture.utcDateIso), style = MaterialTheme.typography.labelSmall, color = CoolSlate, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Quick Navigation Strip
            item {
                QuickNavStrip(
                    onNavigateSection = onNavigateSection,
                    onOpenNewsCentre = onOpenNewsCentre,
                    onOpenCommunity = onOpenCommunity,
                    onOpenBookmarks = onOpenBookmarks,
                    onOpenTacticianAi = onOpenTacticianAi
                )
            }

            // 3. League Position & Player of the Week
            item {
                val squadPhotoMap = remember(squadPlayers) {
                    squadPlayers
                        .mapNotNull { p -> p.photoUrl?.let { SportsMediaRepository.normalizeName(p.name) to it } }
                        .toMap()
                }
                val potwPhotoUrl = remember(editorialConfig.playerOfTheWeekName, squadPhotoMap) {
                    SportsMediaRepository.findBestNameMatch(
                        SportsMediaRepository.normalizeName(editorialConfig.playerOfTheWeekName),
                        squadPhotoMap
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LeaguePositionMiniCard(
                        standingsState = standingsState,
                        onClick = { onNavigateSection("standings") },
                        modifier = Modifier.weight(1f)
                    )
                    PlayerOfWeekMiniCard(
                        config = editorialConfig,
                        playerPhotoUrl = potwPhotoUrl,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Squad Leaders (Top Scorers / Assists) & Recent Performances (strictly non-null real stats)
            if (squadPlayers.isNotEmpty()) {
                val topScorers = squadPlayers.filter { (it.goals ?: 0) > 0 }.sortedByDescending { it.goals }.take(3)
                val topAssisters = squadPlayers.filter { (it.assists ?: 0) > 0 }.sortedByDescending { it.assists }.take(3)
                val topRated = squadPlayers.filter { it.averageRating != null || it.recentPerformances.isNotEmpty() }
                    .sortedByDescending { it.averageRating ?: it.recentPerformances.lastOrNull()?.rating ?: 0.0 }
                    .take(5)

                if (topScorers.isNotEmpty() || topAssisters.isNotEmpty()) {
                    item {
                        SectionHeaderRow(
                            title = "SQUAD LEADERS",
                            actionLabel = "Full Squad",
                            onActionClick = { onNavigateSection("squad") }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (topScorers.isNotEmpty()) {
                                LeaderStatCard(
                                    title = "TOP SCORERS",
                                    players = topScorers,
                                    statSelector = { "${it.goals ?: 0}" },
                                    onSelectPlayer = onSelectPlayer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (topAssisters.isNotEmpty()) {
                                LeaderStatCard(
                                    title = "TOP ASSISTS",
                                    players = topAssisters,
                                    statSelector = { "${it.assists ?: 0}" },
                                    onSelectPlayer = onSelectPlayer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (topRated.isNotEmpty()) {
                    item {
                        SectionHeaderRow(
                            title = "RECENT PLAYER PERFORMANCES",
                            actionLabel = "Compare",
                            onActionClick = { onNavigateSection("squad") }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            topRated.forEach { p ->
                                val ratingVal = p.averageRating ?: p.recentPerformances.lastOrNull()?.rating
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .width(138.dp)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                                        .clickable { onSelectPlayer(p.id) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        PlayerAvatarBadge(
                                            photoUrl = p.photoUrl,
                                            playerName = p.name,
                                            shirtNumber = p.shirtNumber,
                                            size = 44.dp,
                                            borderColor = ElectricCobalt
                                        )
                                        Text(
                                            p.name.substringAfterLast(" "),
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        ratingVal?.let {
                                            BroadcastBadge(
                                                String.format(Locale.US, "%.1f", it),
                                                if (it >= 7.5) PitchEmeraldTint else MaterialTheme.colorScheme.surfaceVariant,
                                                if (it >= 7.5) PitchEmerald else ElectricCobalt
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. My Chelsea & Tactician AI Strip
            item {
                MyChelseaBannerCard(
                    favoritePlayer = userProfile?.favoritePlayer,
                    communityPoints = communityPoints,
                    onOpenTacticianAi = onOpenTacticianAi,
                    onOpenMatches = { onNavigateSection("matches") }
                )
            }

            // 6. Featured Story & Chelsea News Centre Preview
            item {
                SectionHeaderRow(
                    title = "CHELSEA NEWS",
                    actionLabel = "News Centre",
                    onActionClick = onOpenNewsCentre
                )
                Spacer(modifier = Modifier.height(6.dp))
                when (articlesState) {
                    is UiState.Loading -> SkeletonCard(height = 220.dp)
                    is UiState.Error -> DataUnavailableCard("News Unavailable", articlesState.message)
                    is UiState.Success -> {
                        if (featuredArticle != null) {
                            FeaturedHeroCard(
                                article = featuredArticle,
                                fallbackPhotoUrl = chelseaMediaGallery.firstOrNull(),
                                isBookmarked = featuredArticle.id in bookmarkedIds,
                                onToggleBookmark = { onToggleBookmark(featuredArticle, featuredArticle.id in bookmarkedIds) },
                                onClick = { onOpenArticle(featuredArticle) }
                            )
                        }
                    }
                }
            }

            item {
                val newsFilters = listOf(
                    "FOR_YOU" to "My Chelsea",
                    "ALL" to "All"
                ) + NewsCategory.entries.map { it.code to it.displayLabel }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    newsFilters.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedNewsTopic == key,
                            onClick = { selectedNewsTopic = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChelseaRoyalBlue,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("home_news_filter_${key.lowercase()}")
                        )
                    }
                }
            }

            if (pagedArticles.isEmpty() && articlesState is UiState.Success) {
                item {
                    DataUnavailableCard(
                        title = "No Stories in Filter",
                        message = "Switch to All or open the News Centre to browse every Chelsea category."
                    )
                }
            } else {
                itemsIndexed(pagedArticles, key = { _, a -> a.id }) { index, article ->
                    val galleryFallback = chelseaMediaGallery.takeIf { it.isNotEmpty() }?.let {
                        it[(index + 1) % it.size]
                    }
                    NewsCard(
                        article = article,
                        fallbackPhotoUrl = galleryFallback,
                        isBookmarked = article.id in bookmarkedIds,
                        onToggleBookmark = { onToggleBookmark(article, article.id in bookmarkedIds) },
                        onClick = { onOpenArticle(article) }
                    )
                }
            }

            if (remainingArticles.size > pagedArticles.size) {
                item {
                    OutlinedButton(
                        onClick = { visibleArticleCount += 5 },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_load_more_news")
                    ) {
                        Text("Load More Chelsea News (${remainingArticles.size - pagedArticles.size} more)")
                    }
                }
            }

            // 7. Transfer Updates Preview
            item {
                SectionHeaderRow(
                    title = "TRANSFER DESK",
                    actionLabel = "All Transfers",
                    onActionClick = { onNavigateSection("transfers") }
                )
                Spacer(modifier = Modifier.height(6.dp))
                val transfers = (transfersState as? UiState.Success)?.data.orEmpty().take(3)
                if (transfersState is UiState.Loading) {
                    SkeletonCard(height = 100.dp)
                } else if (transfers.isEmpty()) {
                    DataUnavailableCard("No Transfer Stories", "Add transfer trackers in Admin Control Room.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        transfers.forEach { t ->
                            HomeTransferRow(transfer = t, onClick = { onNavigateSection("transfers") })
                        }
                    }
                }
            }

            // 8. Trending Fan Discussions
            item {
                SectionHeaderRow(
                    title = "THE SHED END",
                    actionLabel = "Community",
                    onActionClick = onOpenCommunity
                )
                Spacer(modifier = Modifier.height(6.dp))
                val posts = (postsState as? UiState.Success)?.data.orEmpty()
                    .sortedByDescending { it.likeCount * 2 + it.commentCount }
                    .take(2)
                if (postsState is UiState.Loading) {
                    SkeletonCard(height = 95.dp)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        posts.forEach { p ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                                    .clickable(onClick = onOpenCommunity)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        BroadcastBadge(p.topicTag, ChelseaRoyalBlue, Color.White)
                                        if (p.demoData) {
                                            BroadcastBadge("Demo", AmberGoldTint, AmberGold)
                                        }
                                    }
                                    Text(p.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${p.authorName} • ${p.likeCount} likes • ${p.commentCount} replies",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CoolSlate
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.independent_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun LeaderStatCard(
    title: String,
    players: List<SquadPlayer>,
    statSelector: (SquadPlayer) -> String,
    onSelectPlayer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = ElectricCobalt)
            players.forEach { p ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectPlayer(p.id) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        PlayerAvatarBadge(
                            photoUrl = p.photoUrl,
                            playerName = p.name,
                            shirtNumber = p.shirtNumber,
                            size = 28.dp
                        )
                        Text(
                            text = p.name.substringAfterLast(" "),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = statSelector(p),
                        style = MaterialTheme.typography.titleSmall.merge(ScoreCondensedStyle),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun MyChelseaBannerCard(
    favoritePlayer: String?,
    communityPoints: Int,
    onOpenTacticianAi: () -> Unit,
    onOpenMatches: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("MY CHELSEA • PREDICT & WIN", style = MaterialTheme.typography.labelSmall, color = ElectricCobalt)
                Text(
                    text = favoritePlayer?.takeIf { it.isNotBlank() }?.let { "Following $it" } ?: "Supporter Feed Active",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$communityPoints Community Points",
                    style = MaterialTheme.typography.labelLarge.merge(ScoreCondensedStyle),
                    color = PitchEmerald,
                    modifier = Modifier.clickable(onClick = onOpenMatches)
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .border(1.dp, ElectricCobalt, RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenTacticianAi)
                    .testTag("home_tactician_ai_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(16.dp))
                    Text("Tactician AI", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun FeaturedHeroCard(
    article: ArticleItem,
    fallbackPhotoUrl: String? = null,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("featured_hero_card")
    ) {
        Box(modifier = Modifier.height(235.dp)) {
            ArticleCoverImage(
                imageUrl = article.imageUrl,
                category = article.category,
                fallbackRemoteUrl = fallbackPhotoUrl,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x22080A0F),
                                Color(0xAA080A0F),
                                ObsidianBlack
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BroadcastBadge(NewsCategory.labelFor(article.category), ElectricCobalt, Color.White)
                    if (article.demoData) {
                        BroadcastBadge("DEMO", AmberGoldTint, AmberGold)
                    }
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBlack.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save featured article",
                        tint = if (isBookmarked) ElectricCobalt else Color.White
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${article.sourceName} • ${formatTimestampShort(article.publishedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoolSlate
                )
            }
        }
    }
}

@Composable
private fun QuickNavStrip(
    onNavigateSection: (String) -> Unit,
    onOpenNewsCentre: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenTacticianAi: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickChip("News", Icons.Filled.Newspaper, onOpenNewsCentre, tag = "home_open_news_centre")
        QuickChip("Matches", Icons.Filled.SportsSoccer, { onNavigateSection("matches") })
        QuickChip("Squad", Icons.Filled.Groups, { onNavigateSection("squad") })
        QuickChip("Transfers", Icons.Filled.SwapHoriz, { onNavigateSection("transfers") })
        QuickChip("Table", Icons.Filled.Leaderboard, { onNavigateSection("standings") })
        QuickChip("Community", Icons.Filled.Forum, onOpenCommunity)
        QuickChip("Saved", Icons.Filled.Bookmark, onOpenBookmarks)
        QuickChip("Tactician AI", Icons.Filled.AutoAwesome, onOpenTacticianAi)
    }
}

@Composable
private fun QuickChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .let { if (tag != null) it.testTag(tag) else it }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun HomeMatchSpotlightCard(
    match: MatchSummary,
    modeLabel: String,
    nowMillis: Long,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (match.isLive) CrimsonRed else MaterialTheme.colorScheme.outline,
                MaterialTheme.shapes.large
            )
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$modeLabel • ${match.competitionName}", style = MaterialTheme.typography.labelMedium, color = CoolSlate)
                when {
                    match.isLive -> BroadcastBadge("LIVE ${match.liveMinute ?: ""}'", CrimsonRed, Color.White)
                    match.isFinished -> BroadcastBadge("FULL TIME", PitchEmeraldTint, PitchEmerald)
                    else -> BroadcastBadge(formatCountdown(match.utcDateIso, nowMillis), ChelseaRoyalBlue, Color.White)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    TeamCrestBadge(match.homeCrestUrl, match.homeTla, match.homeTeamId == 61, size = 44.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(match.homeTeamName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 12.dp)) {
                    if ((match.isLive || match.isFinished) && match.homeScore != null && match.awayScore != null) {
                        Text(
                            "${match.homeScore} - ${match.awayScore}",
                            style = MaterialTheme.typography.displayMedium.merge(ScoreCondensedStyle),
                            color = if (match.isLive) CrimsonRed else MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        Text("VS", style = MaterialTheme.typography.headlineMedium.merge(ScoreCondensedStyle), color = ElectricCobalt)
                        Text(formatMatchKickoff(match.utcDateIso), style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    TeamCrestBadge(match.awayCrestUrl, match.awayTla, match.awayTeamId == 61, size = 44.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(match.awayTeamName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Text(
                text = when {
                    match.isLive -> "${match.venue} • Tap for live timeline & tactical brief"
                    match.isFinished -> "${match.venue} • Tap to rate Chelsea players & view stats"
                    else -> "${match.venue} • Tap for AI preview & Predict & Win"
                },
                style = MaterialTheme.typography.bodySmall,
                color = CoolSlate
            )
        }
    }
}

@Composable
private fun HomeSecondaryMatchStrip(
    badgeText: String,
    label: String,
    summary: String,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    summary,
                    style = MaterialTheme.typography.titleSmall.merge(TabularNumberStyle),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BroadcastBadge(badgeText, PitchEmeraldTint, PitchEmerald)
        }
    }
}

@Composable
private fun LeaguePositionMiniCard(
    standingsState: DataFeedState<Map<String, List<LeagueRow>>>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chelseaRow = (standingsState as? DataFeedState.Ready)?.data?.get("TOTAL")?.firstOrNull { it.isChelsea }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(16.dp))
                Text("PL POSITION", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
            }
            if (chelseaRow != null) {
                Text(
                    text = "#${chelseaRow.position}",
                    style = MaterialTheme.typography.displayMedium.merge(ScoreCondensedStyle),
                    color = ElectricCobalt
                )
                Text(
                    text = "${chelseaRow.points} PTS • GD ${if (chelseaRow.goalDifference >= 0) "+${chelseaRow.goalDifference}" else chelseaRow.goalDifference}",
                    style = MaterialTheme.typography.bodySmall.merge(TabularNumberStyle),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "P${chelseaRow.played} W${chelseaRow.won} D${chelseaRow.draw} L${chelseaRow.lost}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoolSlate
                )
            } else {
                Text(
                    text = if (standingsState is DataFeedState.Loading) "..." else "Unavailable",
                    style = MaterialTheme.typography.titleLarge,
                    color = CoolSlate
                )
                Text(
                    text = "Tap to view Tables",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate
                )
            }
        }
    }
}

@Composable
private fun PlayerOfWeekMiniCard(
    config: EditorialConfig,
    playerPhotoUrl: String? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                    Text("POTW", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                }
                BroadcastBadge(String.format(Locale.US, "%.1f", config.playerOfTheWeekRating), PitchEmeraldTint, PitchEmerald)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PlayerAvatarBadge(
                    photoUrl = playerPhotoUrl,
                    playerName = config.playerOfTheWeekName,
                    shirtNumber = config.playerOfTheWeekNumber.toInt(),
                    size = 44.dp,
                    borderColor = AmberGold
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = config.playerOfTheWeekName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "#${config.playerOfTheWeekNumber} • ${config.playerOfTheWeekPosition}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCobalt,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = config.playerOfTheWeekBlurb,
                style = MaterialTheme.typography.labelSmall,
                color = CoolSlate,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeTransferRow(transfer: TransferItem, onClick: () -> Unit) {
    val isConfirmed = transfer.status == "CONFIRMED"
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BroadcastBadge(
                        text = transfer.status,
                        containerColor = if (isConfirmed) PitchEmeraldTint else AmberGoldTint,
                        contentColor = if (isConfirmed) PitchEmerald else AmberGold
                    )
                    BroadcastBadge(transfer.dealType.replace("_", " "), MaterialTheme.colorScheme.surfaceVariant, ElectricCobalt)
                }
                Text(transfer.playerName, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${transfer.clubFrom} → ${transfer.clubTo} • ${transfer.feeText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate
                )
            }
        }
    }
}

@Composable
fun NewsCard(
    article: ArticleItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
    fallbackPhotoUrl: String? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArticleCoverImage(
                imageUrl = article.imageUrl,
                category = article.category,
                fallbackRemoteUrl = fallbackPhotoUrl,
                modifier = Modifier
                    .size(86.dp)
                    .clip(MaterialTheme.shapes.small)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BroadcastBadge(NewsCategory.labelFor(article.category), MaterialTheme.colorScheme.surfaceVariant, ElectricCobalt)
                    if (article.demoData) {
                        BroadcastBadge("Demo", AmberGoldTint, AmberGold)
                    }
                }
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${article.sourceName} • ${formatTimestampShort(article.publishedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoolSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Save article",
                    tint = if (isBookmarked) ElectricCobalt else CoolSlate
                )
            }
        }
    }
}
