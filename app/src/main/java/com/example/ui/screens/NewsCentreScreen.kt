package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ArticleItem
import com.example.data.model.NewsCategory
import com.example.ui.components.DataUnavailableCard
import com.example.ui.components.SkeletonCard
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsCentreScreen(
    articlesState: UiState<List<ArticleItem>>,
    bookmarkedIds: Set<String>,
    chelseaMediaGallery: List<String> = emptyList(),
    onToggleBookmark: (ArticleItem, Boolean) -> Unit,
    onOpenArticle: (ArticleItem) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Column {
                    Text("CHELSEA NEWS CENTRE", style = MaterialTheme.typography.headlineSmall)
                    Text("All Chelsea club, match, injury & tactical coverage", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("news_centre_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 860.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search headlines, sources, topics...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("news_centre_search_input")
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == "ALL",
                        onClick = { selectedCategory = "ALL" },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChelseaRoyalBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("news_category_all")
                    )
                    NewsCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.code,
                            onClick = { selectedCategory = cat.code },
                            label = { Text(cat.displayLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChelseaRoyalBlue,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("news_category_${cat.code.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (articlesState) {
                    is UiState.Loading -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            repeat(4) { SkeletonCard(height = 104.dp) }
                        }
                    }
                    is UiState.Error -> {
                        DataUnavailableCard("News Feed Unavailable", articlesState.message)
                    }
                    is UiState.Success -> {
                        val q = searchQuery.trim().lowercase()
                        val filtered = remember(articlesState.data, selectedCategory, q) {
                            articlesState.data.filter { article ->
                                val matchesCat = NewsCategory.matchesFilter(article.category, selectedCategory)
                                val matchesQuery = q.isEmpty() ||
                                    article.title.lowercase().contains(q) ||
                                    article.summary.lowercase().contains(q) ||
                                    article.sourceName.lowercase().contains(q)
                                matchesCat && matchesQuery
                            }
                        }
                        if (filtered.isEmpty()) {
                            DataUnavailableCard(
                                title = "No Stories in Category",
                                message = "No Chelsea articles match the current category or search filter."
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.testTag("news_centre_list")
                            ) {
                                itemsIndexed(filtered, key = { _, art -> art.id }) { idx, article ->
                                    val fallbackPhoto = chelseaMediaGallery.takeIf { it.isNotEmpty() }?.let {
                                        it[idx % it.size]
                                    }
                                    NewsCard(
                                        article = article,
                                        fallbackPhotoUrl = fallbackPhoto,
                                        isBookmarked = article.id in bookmarkedIds,
                                        onToggleBookmark = { onToggleBookmark(article, article.id in bookmarkedIds) },
                                        onClick = { onOpenArticle(article) }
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
