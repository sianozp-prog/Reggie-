package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import com.example.ui.theme.AddPhotoAlternate
import com.example.ui.theme.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ArticleItem
import com.example.data.model.CommentItem
import com.example.data.model.CommunityPostItem
import com.example.data.model.EditorialConfig
import com.example.data.model.MatchOverrideItem
import com.example.data.model.NewsCategory
import com.example.data.model.PlayerStatOverrideItem
import com.example.data.model.PollItem
import com.example.data.model.ReportItem
import com.example.data.model.TransferItem
import com.example.data.repository.AiStreamState
import com.example.ui.components.BroadcastBadge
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

@Composable
fun AdminNewsSection(
    articlesState: UiState<List<ArticleItem>>,
    adminDraftAiState: AiStreamState,
    onGenerateAiDraft: (String, String) -> Unit,
    onClearAiDraft: () -> Unit,
    onSaveArticle: (String?, String, String, String, String?, String, Boolean, String, String?, () -> Unit) -> Unit,
    onDeleteArticle: (String) -> Unit
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var sourceName by remember { mutableStateOf("ONLYCFC Editorial Desk") }
    var sourceUrl by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(NewsCategory.NEWS.code) }
    var featured by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageUrl = uri.toString()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (editingId == null) "Publish News Article" else "Edit Article Headline & Body", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Article Body / Raw Notes") }, minLines = 3, modifier = Modifier.fillMaxWidth())

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = {
                                val notes = listOf(title, summary, body).filter { it.isNotBlank() }.joinToString("\n")
                                onGenerateAiDraft(notes, category)
                            },
                            enabled = adminDraftAiState !is AiStreamState.Loading && adminDraftAiState !is AiStreamState.Streaming
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Polish Draft")
                        }
                        if (adminDraftAiState is AiStreamState.Success || adminDraftAiState is AiStreamState.Error) {
                            TextButton(onClick = onClearAiDraft) { Text("Clear AI") }
                        }
                    }

                    when (adminDraftAiState) {
                        is AiStreamState.Loading -> {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ElectricCobalt)
                                Text("Generating editorial draft...", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                            }
                        }
                        is AiStreamState.Streaming -> {
                            Text(adminDraftAiState.text, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                        }
                        is AiStreamState.Success -> {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth().border(1.dp, ElectricCobalt, MaterialTheme.shapes.small)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("GEMINI EDITORIAL DRAFT", style = MaterialTheme.typography.labelSmall, color = ElectricCobalt)
                                    Text(adminDraftAiState.text, style = MaterialTheme.typography.bodySmall)
                                    TextButton(onClick = {
                                        val lines = adminDraftAiState.text.lines()
                                        val h = lines.firstOrNull { it.startsWith("Headline:", true) }?.substringAfter(":")?.trim()
                                        val s = lines.firstOrNull { it.startsWith("Summary:", true) }?.substringAfter(":")?.trim()
                                        val b = adminDraftAiState.text.substringAfter("Body:", adminDraftAiState.text).trim()
                                        if (!h.isNullOrBlank()) title = h
                                        if (!s.isNullOrBlank()) summary = s
                                        if (b.isNotBlank()) body = b
                                        onClearAiDraft()
                                    }) {
                                        Text("Apply Draft to Form")
                                    }
                                }
                            }
                        }
                        is AiStreamState.Error -> {
                            Text(adminDraftAiState.message, style = MaterialTheme.typography.bodySmall, color = CrimsonRed)
                        }
                        else -> Unit
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = imageUrl,
                            onValueChange = { imageUrl = it },
                            label = { Text("Image URL or Picked Media") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedButton(onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Pick image")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = sourceName,
                            onValueChange = { sourceName = it },
                            label = { Text("Source Attribution") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sourceUrl,
                            onValueChange = { sourceUrl = it },
                            label = { Text("Source URL (Optional)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NewsCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat.code,
                                onClick = { category = cat.code },
                                label = { Text(cat.displayLabel) }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = featured, onCheckedChange = { featured = it })
                        Text("Pin as Featured Headline on Home")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onSaveArticle(
                                    editingId,
                                    title,
                                    summary,
                                    body,
                                    imageUrl,
                                    category,
                                    featured,
                                    sourceName.ifBlank { "ONLYCFC Editorial Desk" },
                                    sourceUrl.trim().takeIf { it.isNotBlank() }
                                ) {
                                    editingId = null; title = ""; summary = ""; body = ""; imageUrl = ""; sourceUrl = ""; featured = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt)
                        ) {
                            Text(if (editingId == null) "Publish Article" else "Save Changes")
                        }
                        if (editingId != null) {
                            TextButton(onClick = { editingId = null; title = ""; summary = ""; body = ""; imageUrl = ""; sourceUrl = "" }) {
                                Text("Cancel Edit")
                            }
                        }
                    }
                }
            }
        }

        val itemsList = (articlesState as? UiState.Success)?.data.orEmpty().filter { !it.id.startsWith("demo_") || !it.demoData }
        items(itemsList, key = { it.id }) { art ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BroadcastBadge(NewsCategory.labelFor(art.category), ChelseaRoyalBlue, Color.White)
                            if (art.featured) BroadcastBadge("FEATURED", PitchEmeraldTint, PitchEmerald)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(art.title, style = MaterialTheme.typography.titleSmall)
                    }
                    IconButton(onClick = {
                        editingId = art.id; title = art.title; summary = art.summary; body = art.body
                        imageUrl = art.imageUrl.orEmpty(); sourceName = art.sourceName; sourceUrl = art.sourceUrl.orEmpty()
                        category = art.category; featured = art.featured
                    }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit article")
                    }
                    IconButton(onClick = { onDeleteArticle(art.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete article", tint = CrimsonRed)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTransfersSection(
    transfersState: UiState<List<TransferItem>>,
    onSaveTransfer: (TransferItem, () -> Unit) -> Unit,
    onDeleteTransfer: (String) -> Unit
) {
    var playerName by remember { mutableStateOf("") }
    var position by remember { mutableStateOf("Winger") }
    var clubFrom by remember { mutableStateOf("") }
    var clubTo by remember { mutableStateOf("Chelsea FC") }
    var direction by remember { mutableStateOf("INCOMING") }
    var dealType by remember { mutableStateOf("PERMANENT") }
    var status by remember { mutableStateOf("RUMOUR") }
    var feeText by remember { mutableStateOf("") }
    var sourceName by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Manage Transfer Story", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = playerName, onValueChange = { playerName = it }, label = { Text("Player Name") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = clubFrom, onValueChange = { clubFrom = it }, label = { Text("From Club") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = clubTo, onValueChange = { clubTo = it }, label = { Text("To Club") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("CONFIRMED", "RUMOUR").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                        }
                        listOf("INCOMING", "OUTGOING").forEach { dir ->
                            FilterChip(selected = direction == dir, onClick = { direction = dir }, label = { Text(dir) })
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("PERMANENT", "LOAN", "CONTRACT_UPDATE").forEach { dt ->
                            FilterChip(selected = dealType == dt, onClick = { dealType = dt }, label = { Text(dt.replace("_", " ")) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = feeText, onValueChange = { feeText = it }, label = { Text("Fee / Terms") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = sourceName, onValueChange = { sourceName = it }, label = { Text("Source") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = position, onValueChange = { position = it }, label = { Text("Position") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Report Summary") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveTransfer(
                                TransferItem(
                                    playerName = playerName, position = position, clubFrom = clubFrom, clubTo = clubTo,
                                    direction = direction, dealType = dealType, status = status, feeText = feeText,
                                    sourceName = sourceName, publishedDateText = "Today", summary = summary
                                )
                            ) {
                                playerName = ""; clubFrom = ""; feeText = ""; sourceName = ""; summary = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt)
                    ) {
                        Text("Publish Transfer Entry")
                    }
                }
            }
        }

        val list = (transfersState as? UiState.Success)?.data.orEmpty().filter { !it.id.startsWith("demo_") || !it.demoData }
        items(list, key = { it.id }) { t ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        BroadcastBadge(t.status, if (t.status == "CONFIRMED") PitchEmeraldTint else AmberGoldTint, if (t.status == "CONFIRMED") PitchEmerald else AmberGold)
                        Text("${t.playerName} (${t.clubFrom} → ${t.clubTo})", style = MaterialTheme.typography.titleSmall)
                    }
                    IconButton(onClick = { onDeleteTransfer(t.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete transfer", tint = CrimsonRed)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPollsSection(
    pollsState: UiState<List<PollItem>>,
    onCreatePoll: (String, List<String>, () -> Unit) -> Unit,
    onTogglePollActive: (PollItem) -> Unit
) {
    var question by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Create Supporter Poll", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Poll Question") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("Option 1") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("Option 2") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("Option 3 (Optional)") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onCreatePoll(question, listOf(opt1, opt2, opt3)) {
                                question = ""; opt1 = ""; opt2 = ""; opt3 = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt)
                    ) {
                        Text("Launch Poll")
                    }
                }
            }
        }

        val list = (pollsState as? UiState.Success)?.data.orEmpty().filter { !it.id.startsWith("demo_") || !it.demoData }
        items(list, key = { it.id }) { poll ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(poll.question, style = MaterialTheme.typography.titleSmall)
                        Text("${poll.totalVotes} votes • ${if (poll.active) "Active" else "Closed"}", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                    }
                    OutlinedButton(onClick = { onTogglePollActive(poll) }) {
                        Text(if (poll.active) "Close" else "Reopen")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminModerationSection(
    postsState: UiState<List<CommunityPostItem>>,
    reportsState: UiState<List<ReportItem>>,
    activeCommentsState: UiState<List<CommentItem>>,
    onInspectPostComments: (String) -> Unit,
    onModerateComment: (String, String, Boolean) -> Unit,
    onModeratePost: (String, Boolean) -> Unit,
    onDeletePost: (String) -> Unit,
    onResolveReport: (ReportItem, String, Boolean) -> Unit
) {
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()
    val posts = (postsState as? UiState.Success)?.data.orEmpty().filter { !it.id.startsWith("demo_") || !it.demoData }
    var inspectedPostId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("FLAGGED CONTENT REPORTS (${reports.count { it.status == "OPEN" }} OPEN)", style = MaterialTheme.typography.titleMedium)
        }
        if (reports.isEmpty()) {
            item { Text("No community moderation reports submitted.", style = MaterialTheme.typography.bodySmall, color = CoolSlate) }
        } else {
            items(reports, key = { it.id }) { rep ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BroadcastBadge(rep.targetType, ChelseaRoyalBlue, Color.White)
                            BroadcastBadge(rep.status, if (rep.status == "OPEN") AmberGoldTint else PitchEmeraldTint, if (rep.status == "OPEN") AmberGold else PitchEmerald)
                        }
                        Text("Snippet: ${rep.targetSnippet}", style = MaterialTheme.typography.titleSmall)
                        Text("Reason: ${rep.reason}", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                        if (rep.status == "OPEN") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onResolveReport(rep, "RESOLVED", true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                                ) {
                                    Text("Hide & Resolve")
                                }
                                OutlinedButton(onClick = { onResolveReport(rep, "DISMISSED", false) }) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(6.dp))
            Text("COMMUNITY POSTS & COMMENT MODERATION", style = MaterialTheme.typography.titleMedium)
        }
        items(posts, key = { it.id }) { post ->
            val isInspecting = inspectedPostId == post.id
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, if (isInspecting) ElectricCobalt else MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(post.title, style = MaterialTheme.typography.titleSmall)
                            Text("by ${post.authorName} • ${post.status} • ${post.commentCount} comments", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                        }
                        TextButton(onClick = {
                            if (isInspecting) {
                                inspectedPostId = null
                            } else {
                                inspectedPostId = post.id
                                onInspectPostComments(post.id)
                            }
                        }) {
                            Text(if (isInspecting) "Hide Comments" else "Moderate Comments")
                        }
                        OutlinedButton(onClick = { onModeratePost(post.id, post.status == "ACTIVE") }) {
                            Text(if (post.status == "ACTIVE") "Hide" else "Show")
                        }
                        IconButton(onClick = { onDeletePost(post.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete post", tint = CrimsonRed)
                        }
                    }

                    if (isInspecting) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        when (activeCommentsState) {
                            is UiState.Loading -> Text("Loading comments...", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                            is UiState.Error -> Text(activeCommentsState.message, style = MaterialTheme.typography.bodySmall, color = CrimsonRed)
                            is UiState.Success -> {
                                val comments: List<CommentItem> = activeCommentsState.data
                                if (comments.isEmpty()) {
                                    Text("No comments on this thread.", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                                } else {
                                    comments.forEach { c ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(c.authorName, style = MaterialTheme.typography.labelMedium, color = ElectricCobalt)
                                                    BroadcastBadge(
                                                        text = c.status,
                                                        containerColor = if (c.status == "ACTIVE") PitchEmeraldTint else CrimsonRedTint,
                                                        contentColor = if (c.status == "ACTIVE") PitchEmerald else CrimsonRed
                                                    )
                                                }
                                                Text(c.body, style = MaterialTheme.typography.bodySmall)
                                            }
                                            OutlinedButton(onClick = { onModerateComment(post.id, c.id, c.status == "ACTIVE") }) {
                                                Text(if (c.status == "ACTIVE") "Hide" else "Restore")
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
    }
}

@Composable
fun AdminMatchAndSquadSection(
    onSaveMatchOverride: (MatchOverrideItem, () -> Unit) -> Unit,
    onSavePlayerOverride: (PlayerStatOverrideItem, () -> Unit) -> Unit
) {
    var matchId by remember { mutableStateOf("chelsea_manual_1") }
    var homeTeam by remember { mutableStateOf("Chelsea FC") }
    var awayTeam by remember { mutableStateOf("Arsenal FC") }
    var competition by remember { mutableStateOf("Premier League") }
    var utcIso by remember { mutableStateOf("2026-12-13T16:30:00Z") }
    var matchStatus by remember { mutableStateOf("SCHEDULED") }
    var venue by remember { mutableStateOf("Stamford Bridge") }
    var lineupNotes by remember { mutableStateOf("") }

    var playerName by remember { mutableStateOf("") }
    var shirtNum by remember { mutableStateOf("20") }
    var playerPos by remember { mutableStateOf("Attacking Midfield") }
    var nationality by remember { mutableStateOf("England") }
    var apps by remember { mutableStateOf("14") }
    var goals by remember { mutableStateOf("9") }
    var assists by remember { mutableStateOf("6") }
    var playerPhotoUrl by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Manual Match Sheet Override", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = matchId, onValueChange = { matchId = it }, label = { Text("Match ID (or Football-Data ID)") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = homeTeam, onValueChange = { homeTeam = it }, label = { Text("Home Team") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = awayTeam, onValueChange = { awayTeam = it }, label = { Text("Away Team") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = competition, onValueChange = { competition = it }, label = { Text("Competition") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = venue, onValueChange = { venue = it }, label = { Text("Venue") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = utcIso, onValueChange = { utcIso = it }, label = { Text("Kickoff UTC ISO (YYYY-MM-DDTHH:MM:SSZ)") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("SCHEDULED", "IN_PLAY", "FINISHED").forEach { st ->
                            FilterChip(selected = matchStatus == st, onClick = { matchStatus = st }, label = { Text(st) })
                        }
                    }
                    OutlinedTextField(value = lineupNotes, onValueChange = { lineupNotes = it }, label = { Text("Lineup / Timeline Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveMatchOverride(
                                MatchOverrideItem(
                                    matchId = matchId, homeTeamName = homeTeam, awayTeamName = awayTeam,
                                    competitionName = competition, utcDateIso = utcIso, status = matchStatus,
                                    venue = venue, lineupSummary = lineupNotes.takeIf { it.isNotBlank() }
                                )
                            ) {}
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt)
                    ) {
                        Text("Save Match Override")
                    }
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Squad Player Stats Override", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = playerName, onValueChange = { playerName = it }, label = { Text("Player Name") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = shirtNum, onValueChange = { shirtNum = it }, label = { Text("No.") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = playerPos, onValueChange = { playerPos = it }, label = { Text("Position") }, modifier = Modifier.weight(2f))
                    }
                    OutlinedTextField(value = nationality, onValueChange = { nationality = it }, label = { Text("Nationality") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = apps, onValueChange = { apps = it }, label = { Text("Apps") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = goals, onValueChange = { goals = it }, label = { Text("Goals") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = assists, onValueChange = { assists = it }, label = { Text("Assists") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(
                        value = playerPhotoUrl,
                        onValueChange = { playerPhotoUrl = it },
                        label = { Text("Player Portrait URL (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSavePlayerOverride(
                                PlayerStatOverrideItem(
                                    playerName = playerName, shirtNumber = shirtNum.toLongOrNull() ?: 1L,
                                    position = playerPos, nationality = nationality,
                                    appearances = apps.toLongOrNull() ?: 0L, goals = goals.toLongOrNull() ?: 0L,
                                    assists = assists.toLongOrNull() ?: 0L,
                                    photoUrl = playerPhotoUrl.trim().takeIf { it.isNotEmpty() }
                                )
                            ) { playerName = ""; playerPhotoUrl = "" }
                        },
                        enabled = playerName.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt)
                    ) {
                        Text("Save Squad Player")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAlertsAndSpotlightSection(
    editorialConfig: EditorialConfig,
    onSaveEditorialConfig: (EditorialConfig, () -> Unit) -> Unit,
    onPublishNotification: (String, String, String, String, () -> Unit) -> Unit
) {
    var potwName by remember(editorialConfig) { mutableStateOf(editorialConfig.playerOfTheWeekName) }
    var potwPos by remember(editorialConfig) { mutableStateOf(editorialConfig.playerOfTheWeekPosition) }
    var potwNum by remember(editorialConfig) { mutableStateOf(editorialConfig.playerOfTheWeekNumber.toString()) }
    var potwRating by remember(editorialConfig) { mutableStateOf(editorialConfig.playerOfTheWeekRating.toString()) }
    var potwBlurb by remember(editorialConfig) { mutableStateOf(editorialConfig.playerOfTheWeekBlurb) }

    var alertTitle by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("") }
    var alertCategory by remember { mutableStateOf("MATCHDAY") }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Player of the Week Spotlight", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = potwName, onValueChange = { potwName = it }, label = { Text("Player Name") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = potwNum, onValueChange = { potwNum = it }, label = { Text("Shirt #") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = potwRating, onValueChange = { potwRating = it }, label = { Text("Rating") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = potwPos, onValueChange = { potwPos = it }, label = { Text("Position") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = potwBlurb, onValueChange = { potwBlurb = it }, label = { Text("Spotlight Note") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveEditorialConfig(
                                editorialConfig.copy(
                                    playerOfTheWeekName = potwName, playerOfTheWeekPosition = potwPos,
                                    playerOfTheWeekNumber = potwNum.toLongOrNull() ?: 20L,
                                    playerOfTheWeekRating = potwRating.toDoubleOrNull() ?: 8.5,
                                    playerOfTheWeekBlurb = potwBlurb
                                )
                            ) {}
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt)
                    ) {
                        Text("Update Player of the Week")
                    }
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Send Supporter Alert", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("MATCHDAY", "TRANSFER", "NEWS", "COMMUNITY").forEach { cat ->
                            FilterChip(selected = alertCategory == cat, onClick = { alertCategory = cat }, label = { Text(cat) })
                        }
                    }
                    OutlinedTextField(value = alertTitle, onValueChange = { alertTitle = it }, label = { Text("Alert Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = alertMessage, onValueChange = { alertMessage = it }, label = { Text("Alert Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onPublishNotification(alertTitle, alertMessage, alertCategory, "home") {
                                alertTitle = ""; alertMessage = ""
                            }
                        },
                        enabled = alertTitle.trim().length >= 2 && alertMessage.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(containerColor = ChelseaRoyalBlue)
                    ) {
                        Text("Publish Notification")
                    }
                }
            }
        }
    }
}
