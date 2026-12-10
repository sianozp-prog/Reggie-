package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import com.example.ui.theme.OpenInNew
import com.example.ui.theme.Bookmark
import com.example.ui.theme.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import com.example.ui.theme.CloudOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import com.example.ui.theme.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.ArticleItem
import com.example.data.model.BookmarkItem
import com.example.data.model.CommunityPostItem
import com.example.data.model.MatchSummary
import com.example.data.model.NewsCategory
import com.example.data.model.NotificationItem
import com.example.data.model.SquadPlayer
import com.example.data.model.TransferItem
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
import com.example.ui.theme.SecondaryCanvas
import com.example.ui.theme.SteelBorder
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

@Composable
fun BroadcastBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricCobalt
                )
            }
        }
    }
}

@Composable
fun TeamCrestBadge(
    crestUrl: String?,
    tla: String,
    isChelsea: Boolean,
    size: Dp = 36.dp
) {
    if (!crestUrl.isNullOrBlank()) {
        AsyncImage(
            model = crestUrl,
            contentDescription = "$tla badge",
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Fit
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(if (isChelsea) ChelseaRoyalBlue else MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, if (isChelsea) ElectricCobalt else SteelBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = tla.take(3).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun PlayerAvatarBadge(
    photoUrl: String?,
    playerName: String,
    shirtNumber: Int?,
    size: Dp = 48.dp,
    borderColor: Color = SteelBorder,
    modifier: Modifier = Modifier
) {
    var loadFailed by remember(photoUrl) { mutableStateOf(false) }
    var loadSuccess by remember(photoUrl) { mutableStateOf(false) }
    val showPhoto = !photoUrl.isNullOrBlank() && !loadFailed

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!showPhoto || !loadSuccess) {
            val initials = playerName.trim()
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
                .ifBlank { "CF" }
            Text(
                text = initials,
                style = if (size >= 64.dp) {
                    MaterialTheme.typography.headlineSmall.merge(ScoreCondensedStyle)
                } else {
                    MaterialTheme.typography.labelLarge.merge(ScoreCondensedStyle)
                },
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (showPhoto) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "$playerName portrait",
                modifier = Modifier.fillMaxSize(),
                alignment = Alignment.TopCenter,
                contentScale = ContentScale.Crop,
                onSuccess = { loadSuccess = true },
                onError = { loadFailed = true }
            )
        }
    }
}

@Composable
fun MatchPhotoBanner(
    photoUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fallback = R.drawable.img_matchday_pitch
    val request = remember(photoUrl, fallback, context) {
        ImageRequest.Builder(context)
            .data(photoUrl?.takeIf { it.isNotBlank() } ?: fallback)
            .error(fallback)
            .crossfade(true)
            .build()
    }
    Box(
        modifier = modifier.background(SecondaryCanvas)
    ) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x33080B10),
                            Color(0x99080B10),
                            ObsidianBlack.copy(alpha = 0.92f)
                        )
                    )
                )
        )
    }
}

@Composable
fun ArticleCoverImage(
    imageUrl: String?,
    category: String,
    modifier: Modifier = Modifier,
    fallbackRemoteUrl: String? = null
) {
    val context = LocalContext.current
    val fallbackDrawable = when (category.uppercase()) {
        "MATCH_REPORT" -> R.drawable.img_matchday_pitch
        "FEATURE", "TACTICAL_ANALYSIS", "PRESS_CONFERENCE" -> R.drawable.img_hero_stadium
        else -> R.drawable.img_transfer_desk
    }
    val resolvedUrl = imageUrl?.takeIf { it.isNotBlank() } ?: fallbackRemoteUrl?.takeIf { it.isNotBlank() }
    val request = remember(resolvedUrl, fallbackDrawable, context) {
        ImageRequest.Builder(context)
            .data(resolvedUrl ?: fallbackDrawable)
            .error(fallbackDrawable)
            .crossfade(true)
            .build()
    }
    Box(
        modifier = modifier.background(SecondaryCanvas)
    ) {
        AsyncImage(
            model = request,
            contentDescription = "Chelsea match and editorial photography",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun SkeletonCard(
    height: Dp = 110.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeletonAlpha"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha))
    )
}

@Composable
fun DataUnavailableCard(
    title: String,
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudOff,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (onRetry != null) {
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = ChelseaRoyalBlue),
                    modifier = Modifier.testTag("retry_feed_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Retry Live Feed")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleReaderSheet(
    article: ArticleItem,
    isBookmarked: Boolean,
    fallbackPhotoUrl: String? = null,
    onToggleBookmark: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uriHandler = LocalUriHandler.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BroadcastBadge(
                        text = NewsCategory.labelFor(article.category),
                        containerColor = ChelseaRoyalBlue,
                        contentColor = Color.White
                    )
                    if (article.demoData) {
                        BroadcastBadge(
                            text = "Demo Content",
                            containerColor = AmberGoldTint,
                            contentColor = AmberGold
                        )
                    }
                }
                Row {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("reader_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove bookmark" else "Save article",
                            tint = if (isBookmarked) ElectricCobalt else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close reader")
                    }
                }
            }

            ArticleCoverImage(
                imageUrl = article.imageUrl,
                category = article.category,
                fallbackRemoteUrl = fallbackPhotoUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(MaterialTheme.shapes.medium)
            )

            Text(
                text = article.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = listOfNotNull(
                    article.sourceName.takeIf { it.isNotBlank() },
                    article.authorName.takeIf { it.isNotBlank() && !it.equals(article.sourceName, ignoreCase = true) },
                    formatTimestampShort(article.publishedAt)
                ).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = CoolSlate
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Text(
                text = article.summary,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = article.body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            article.sourceUrl?.takeIf { it.startsWith("http", ignoreCase = true) }?.let { url ->
                OutlinedButton(
                    onClick = { runCatching { uriHandler.openUri(url) } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Original Source")
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchSheet(
    articles: List<ArticleItem>,
    matches: List<MatchSummary>,
    players: List<SquadPlayer>,
    transfers: List<TransferItem>,
    posts: List<CommunityPostItem>,
    onSelectArticle: (ArticleItem) -> Unit,
    onSelectMatch: (String) -> Unit,
    onSelectPlayer: (String) -> Unit,
    onNavigateTransfers: () -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Search ONLYCFC", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close search")
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search news, players, fixtures, transfers...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )

            if (q.isEmpty()) {
                Text(
                    text = "Type to search across Chelsea articles, fixtures, squad players, transfer updates, and supporter discussions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoolSlate
                )
            } else {
                val matchedPlayers = players.filter { it.name.lowercase().contains(q) || it.position.lowercase().contains(q) }.take(5)
                val matchedArticles = articles.filter { it.title.lowercase().contains(q) || it.summary.lowercase().contains(q) }.take(5)
                val matchedMatches = matches.filter {
                    it.homeTeamName.lowercase().contains(q) || it.awayTeamName.lowercase().contains(q) || it.competitionName.lowercase().contains(q)
                }.take(4)
                val matchedTransfers = transfers.filter { it.playerName.lowercase().contains(q) || it.clubFrom.lowercase().contains(q) || it.clubTo.lowercase().contains(q) }.take(4)
                val matchedPosts = posts.filter { it.title.lowercase().contains(q) || it.topicTag.lowercase().contains(q) }.take(4)

                if (matchedPlayers.isEmpty() && matchedArticles.isEmpty() && matchedMatches.isEmpty() && matchedTransfers.isEmpty() && matchedPosts.isEmpty()) {
                    Text("No results matching \"$query\".", style = MaterialTheme.typography.bodyMedium, color = CoolSlate)
                }

                matchedPlayers.forEach { p ->
                    SearchResultItem(
                        badge = "SQUAD #${p.shirtNumber ?: "-"}",
                        title = p.name,
                        subtitle = "${p.position} • ${p.nationality}",
                        onClick = { onDismiss(); onSelectPlayer(p.id) }
                    )
                }
                matchedArticles.forEach { a ->
                    SearchResultItem(
                        badge = NewsCategory.labelFor(a.category),
                        title = a.title,
                        subtitle = a.summary,
                        onClick = { onDismiss(); onSelectArticle(a) }
                    )
                }
                matchedMatches.forEach { m ->
                    SearchResultItem(
                        badge = m.competitionName,
                        title = "${m.homeTeamName} vs ${m.awayTeamName}",
                        subtitle = formatMatchKickoff(m.utcDateIso),
                        onClick = { onDismiss(); onSelectMatch(m.id) }
                    )
                }
                matchedTransfers.forEach { t ->
                    SearchResultItem(
                        badge = t.status,
                        title = "${t.playerName} (${t.clubFrom} → ${t.clubTo})",
                        subtitle = "${t.feeText} • ${t.sourceName}",
                        onClick = { onDismiss(); onNavigateTransfers() }
                    )
                }
                matchedPosts.forEach { post ->
                    SearchResultItem(
                        badge = post.topicTag,
                        title = post.title,
                        subtitle = "by ${post.authorName}",
                        onClick = { onDismiss() }
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SearchResultItem(
    badge: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BroadcastBadge(text = badge, containerColor = ChelseaRoyalBlue, contentColor = Color.White)
            Text(text = title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = CoolSlate, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<NotificationItem>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, tint = ElectricCobalt)
                    Text("ONLYCFC Alerts", style = MaterialTheme.typography.headlineSmall)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close alerts")
                }
            }
            if (notifications.isEmpty()) {
                Text("No alerts right now.", style = MaterialTheme.typography.bodyMedium, color = CoolSlate)
            } else {
                notifications.forEach { n ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BroadcastBadge(n.category, ChelseaRoyalBlue, Color.White)
                                if (n.demoData) {
                                    BroadcastBadge("Demo", AmberGoldTint, AmberGold)
                                }
                            }
                            Text(n.title, style = MaterialTheme.typography.titleSmall)
                            Text(n.message, style = MaterialTheme.typography.bodyMedium, color = CoolSlate)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksSheet(
    bookmarks: List<BookmarkItem>,
    articles: List<ArticleItem>,
    onOpenArticle: (ArticleItem) -> Unit,
    onRemoveBookmark: (ArticleItem) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = ElectricCobalt)
                    Text("Saved Articles", style = MaterialTheme.typography.headlineSmall)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close bookmarks")
                }
            }
            if (bookmarks.isEmpty()) {
                Text(
                    "No saved articles yet. Tap the bookmark icon on any Chelsea story to read it later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoolSlate
                )
            } else {
                bookmarks.forEach { bm ->
                    val matched = articles.firstOrNull { it.id == bm.articleId }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = matched != null) {
                                if (matched != null) {
                                    onDismiss()
                                    onOpenArticle(matched)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                BroadcastBadge(NewsCategory.labelFor(bm.category), ChelseaRoyalBlue, Color.White)
                                Text(bm.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            if (matched != null) {
                                IconButton(onClick = { onRemoveBookmark(matched) }) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = "Remove bookmark", tint = ElectricCobalt)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

fun formatMatchKickoff(utcIso: String): String {
    return try {
        val instant = Instant.parse(utcIso)
        val local = instant.atZone(ZoneId.systemDefault())
        local.format(DateTimeFormatter.ofPattern("EEE dd MMM • HH:mm", Locale.getDefault()))
    } catch (_: Exception) {
        utcIso
    }
}

fun formatCountdown(utcIso: String, nowMillis: Long = System.currentTimeMillis()): String {
    return try {
        val target = Instant.parse(utcIso)
        val now = Instant.ofEpochMilli(nowMillis)
        val diff = Duration.between(now, target)
        if (diff.isNegative) {
            "Kickoff Passed"
        } else {
            val days = diff.toDays()
            val hours = diff.toHours() % 24
            val mins = diff.toMinutes() % 60
            val secs = diff.seconds % 60
            if (days > 0) "${days}d ${hours}h ${mins}m"
            else String.format(Locale.getDefault(), "%02dh %02dm %02ds", hours, mins, secs)
        }
    } catch (_: Exception) {
        "Scheduled"
    }
}

fun formatTimestampShort(ts: com.google.firebase.Timestamp?): String {
    val date = ts?.toDate() ?: Date()
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(date)
}
