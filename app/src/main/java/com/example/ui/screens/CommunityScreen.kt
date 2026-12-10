package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.ui.theme.Reply
import androidx.compose.material.icons.filled.Add
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import com.example.ui.theme.Flag
import com.example.ui.theme.HowToVote
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CommentItem
import com.example.data.model.CommunityPostItem
import com.example.data.model.PollItem
import com.example.ui.components.BroadcastBadge
import com.example.ui.components.DataUnavailableCard
import com.example.ui.components.SkeletonCard
import com.example.ui.components.formatTimestampShort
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
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    postsState: UiState<List<CommunityPostItem>>,
    pollsState: UiState<List<PollItem>>,
    likedPostIds: Set<String>,
    userPollVotes: Map<String, Int>,
    activeCommentsState: UiState<List<CommentItem>>,
    communityPoints: Int = 0,
    onCreatePost: (String, String, String, () -> Unit) -> Unit,
    onToggleLike: (CommunityPostItem, Boolean) -> Unit,
    onOpenComments: (CommunityPostItem) -> Unit,
    onAddComment: (CommunityPostItem, String, String?, () -> Unit) -> Unit,
    onCastVote: (PollItem, Int) -> Unit,
    onSubmitReport: (String, String, String?, String, String, () -> Unit) -> Unit,
    onOpenTacticianAi: (() -> Unit)? = null,
    isSignedIn: Boolean = true,
    onRequestSignIn: (String) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val topics = listOf("All", "Matchday", "Tactics", "Transfers", "Cobham", "Atmosphere")
    var selectedTopic by remember { mutableStateOf("All") }
    var sortTrending by remember { mutableStateOf(true) }
    var visiblePosts by remember(selectedTopic, sortTrending) { mutableIntStateOf(10) }
    var showCreatePost by remember { mutableStateOf(false) }
    var selectedPostForComments by remember { mutableStateOf<CommunityPostItem?>(null) }
    var reportTarget by remember { mutableStateOf<Triple<String, String, Pair<String?, String>>?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("THE SHED END", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "$communityPoints Community Points • Supporter Hub",
                            style = MaterialTheme.typography.labelSmall,
                            color = PitchEmerald
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (onOpenTacticianAi != null) {
                        IconButton(onClick = onOpenTacticianAi) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = "Open Tactician AI", tint = ElectricCobalt)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (isSignedIn) {
                        showCreatePost = true
                    } else {
                        onRequestSignIn("Sign in with Google to start a new supporter thread in The Shed End.")
                    }
                },
                containerColor = ElectricCobalt,
                contentColor = Color.White,
                modifier = Modifier.testTag("create_post_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "New supporter post")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 860.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Active Polls
                item {
                    val polls = (pollsState as? UiState.Success)?.data.orEmpty().filter { it.active }
                    if (polls.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.HowToVote, contentDescription = null, tint = ElectricCobalt)
                                Text("SUPPORTER POLLS", style = MaterialTheme.typography.titleMedium)
                            }
                            polls.forEach { poll ->
                                PollCard(
                                    poll = poll,
                                    userSelectedIndex = userPollVotes[poll.id],
                                    onVote = { idx -> onCastVote(poll, idx) }
                                )
                            }
                        }
                    }
                }

                // Topic + Sort Filter Chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = sortTrending,
                                onClick = { sortTrending = true },
                                label = { Text("Trending") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCobalt,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("community_sort_trending")
                            )
                            FilterChip(
                                selected = !sortTrending,
                                onClick = { sortTrending = false },
                                label = { Text("Latest") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCobalt,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("community_sort_latest")
                            )
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            topics.forEach { topic ->
                                FilterChip(
                                    selected = selectedTopic == topic,
                                    onClick = { selectedTopic = topic },
                                    label = { Text(topic) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ChelseaRoyalBlue,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                // Discussions
                when (postsState) {
                    is UiState.Loading -> {
                        items(3) { SkeletonCard(height = 120.dp) }
                    }
                    is UiState.Error -> {
                        item { DataUnavailableCard("Community Unavailable", postsState.message) }
                    }
                    is UiState.Success -> {
                        val filtered = postsState.data
                            .filter { selectedTopic == "All" || it.topicTag.equals(selectedTopic, ignoreCase = true) }
                            .let { list ->
                                if (sortTrending) list.sortedByDescending { it.likeCount * 2 + it.commentCount }
                                else list
                            }
                        val paged = filtered.take(visiblePosts)

                        if (paged.isEmpty()) {
                            item {
                                DataUnavailableCard("No Threads Yet", "Start the conversation in $selectedTopic using the + button.")
                            }
                        } else {
                            items(paged, key = { it.id }) { post ->
                                val isLiked = post.id in likedPostIds
                                CommunityPostCard(
                                    post = post,
                                    isLiked = isLiked,
                                    onToggleLike = { onToggleLike(post, isLiked) },
                                    onOpenComments = {
                                        selectedPostForComments = post
                                        onOpenComments(post)
                                    },
                                    onReport = {
                                        reportTarget = Triple("POST", post.id, null to post.title)
                                    }
                                )
                            }
                            if (filtered.size > paged.size) {
                                item {
                                    OutlinedButton(
                                        onClick = { visiblePosts += 10 },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Load More Threads (${filtered.size - paged.size} remaining)")
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(68.dp)) }
            }
        }
    }

    if (showCreatePost) {
        CreatePostDialog(
            topics = topics.drop(1),
            onDismiss = { showCreatePost = false },
            onSubmit = { title, body, tag ->
                onCreatePost(title, body, tag) { showCreatePost = false }
            }
        )
    }

    selectedPostForComments?.let { post ->
        CommentsBottomSheet(
            post = post,
            commentsState = activeCommentsState,
            onAddComment = { text, replyToAuthor, clear -> onAddComment(post, text, replyToAuthor, clear) },
            onReportComment = { c ->
                reportTarget = Triple("COMMENT", c.id, post.id to c.body)
            },
            onDismiss = { selectedPostForComments = null }
        )
    }

    reportTarget?.let { (type, id, parentAndSnippet) ->
        ReportContentDialog(
            snippet = parentAndSnippet.second,
            onDismiss = { reportTarget = null },
            onSubmit = { reason ->
                onSubmitReport(type, id, parentAndSnippet.first, parentAndSnippet.second, reason) {
                    reportTarget = null
                }
            }
        )
    }
}

@Composable
private fun PollCard(
    poll: PollItem,
    userSelectedIndex: Int?,
    onVote: (Int) -> Unit
) {
    val hasVoted = userSelectedIndex != null
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ChelseaRoyalBlue, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BroadcastBadge("LIVE POLL", ChelseaRoyalBlue, Color.White)
                if (poll.demoData) BroadcastBadge("DEMO", AmberGoldTint, AmberGold)
            }
            Text(poll.question, style = MaterialTheme.typography.titleMedium)

            poll.options.forEachIndexed { idx, opt ->
                val count = poll.optionCounts.getOrElse(idx) { 0L }
                val pct = if (poll.totalVotes > 0) (count.toFloat() / poll.totalVotes.toFloat()) else 0f
                val isMine = userSelectedIndex == idx

                Surface(
                    color = if (isMine) ChelseaRoyalBlue.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (isMine) ElectricCobalt else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable(enabled = !hasVoted) { onVote(idx) }
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            if (hasVoted || poll.demoData) {
                                Text(
                                    "${(pct * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge.merge(ScoreCondensedStyle),
                                    color = if (isMine) ElectricCobalt else CoolSlate
                                )
                            }
                        }
                        if (hasVoted || poll.demoData) {
                            LinearProgressIndicator(
                                progress = { pct.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (isMine) ElectricCobalt else ChelseaRoyalBlue,
                                trackColor = MaterialTheme.colorScheme.background
                            )
                        }
                    }
                }
            }
            Text("${poll.totalVotes} votes", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
        }
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPostItem,
    isLiked: Boolean,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onReport: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    BroadcastBadge(post.topicTag, ChelseaRoyalBlue, Color.White)
                    if (post.demoData) BroadcastBadge("DEMO", AmberGoldTint, AmberGold)
                }
                IconButton(onClick = onReport, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Flag, contentDescription = "Report post", tint = CoolSlate, modifier = Modifier.size(18.dp))
                }
            }
            Text(post.title, style = MaterialTheme.typography.titleMedium)
            Text(post.body, style = MaterialTheme.typography.bodyMedium, color = CoolSlate)
            Text(
                "${post.authorName} • ${formatTimestampShort(post.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = CoolSlate
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TextButton(onClick = onToggleLike) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Like post",
                        tint = if (isLiked) CrimsonRed else CoolSlate,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.likeCount}", style = MaterialTheme.typography.labelLarge.merge(TabularNumberStyle))
                }
                TextButton(onClick = onOpenComments) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubbleOutline,
                        contentDescription = "Open replies",
                        tint = ElectricCobalt,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${post.commentCount} Replies", style = MaterialTheme.typography.labelLarge.merge(TabularNumberStyle))
                }
            }
        }
    }
}

@Composable
private fun CreatePostDialog(
    topics: List<String>,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf(topics.firstOrNull() ?: "Matchday") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Supporter Thread") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    topics.forEach { t ->
                        FilterChip(
                            selected = selectedTopic == t,
                            onClick = { selectedTopic = t },
                            label = { Text(t) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Headline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Share your Chelsea take...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, body, selectedTopic) },
                enabled = title.trim().length >= 2 && body.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt)
            ) {
                Text("Post")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsBottomSheet(
    post: CommunityPostItem,
    commentsState: UiState<List<CommentItem>>,
    onAddComment: (String, String?, () -> Unit) -> Unit,
    onReportComment: (CommentItem) -> Unit,
    onDismiss: () -> Unit
) {
    var commentText by remember { mutableStateOf("") }
    var replyingToAuthor by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Replies", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close comments")
                }
            }
            Text(post.title, style = MaterialTheme.typography.titleSmall, color = ElectricCobalt)

            when (commentsState) {
                is UiState.Loading -> SkeletonCard(height = 80.dp)
                is UiState.Error -> DataUnavailableCard("Replies Unavailable", commentsState.message)
                is UiState.Success -> {
                    if (commentsState.data.isEmpty()) {
                        Text("No replies yet. Start the discussion below.", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            commentsState.data.forEach { c ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text(c.authorName, style = MaterialTheme.typography.labelMedium, color = ElectricCobalt)
                                                c.replyToAuthor?.takeIf { it.isNotBlank() }?.let { target ->
                                                    BroadcastBadge("↪ @$target", ChelseaRoyalBlue.copy(alpha = 0.25f), ElectricCobalt)
                                                }
                                            }
                                            Text(c.body, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Row {
                                            IconButton(
                                                onClick = { replyingToAuthor = c.authorName },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.Reply,
                                                    contentDescription = "Reply to ${c.authorName}",
                                                    tint = ElectricCobalt,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            IconButton(onClick = { onReportComment(c) }, modifier = Modifier.size(32.dp)) {
                                                Icon(Icons.Filled.Flag, contentDescription = "Report reply", tint = CoolSlate, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            replyingToAuthor?.let { target ->
                Surface(
                    color = ChelseaRoyalBlue.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Replying to @$target", style = MaterialTheme.typography.labelMedium, color = ElectricCobalt)
                        IconButton(onClick = { replyingToAuthor = null }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Cancel reply", modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text(replyingToAuthor?.let { "Reply to @$it..." } ?: "Add a reply...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(
                    onClick = {
                        val replyTarget = replyingToAuthor
                        onAddComment(commentText, replyTarget) {
                            commentText = ""
                            replyingToAuthor = null
                        }
                    },
                    enabled = commentText.isNotBlank()
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "Send reply", tint = ElectricCobalt)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ReportContentDialog(
    snippet: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report Content") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reporting: \"${snippet.take(80)}\"", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason for report") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(reason) },
                enabled = reason.trim().length >= 3,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
            ) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
