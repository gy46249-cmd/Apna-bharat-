package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.NewsArticleEntity
import com.example.data.local.UserEntity
import com.example.ui.components.EmptyModuleState
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalStrings

@Composable
fun NewsScreen(
    language: AppLanguage,
    searchQuery: String,
    articles: List<NewsArticleEntity>,
    usersById: Map<Long, UserEntity>,
    onLikeNews: (Long) -> Unit,
    onToggleBookmark: (NewsArticleEntity) -> Unit,
    onInspectPoster: (Long, String, String) -> Unit,
    onPublishNews: (String, String, String, String, String) -> Unit
) {
    val strings = LocalStrings.current
    val categories = listOf("All", "Business", "Agriculture", "Tech", "National", "Sports")
    var selectedCategory by remember { mutableStateOf("All") }
    var showPublish by remember { mutableStateOf(false) }
    var expandedArticle by remember { mutableStateOf<NewsArticleEntity?>(null) }

    val filtered = remember(articles, selectedCategory, searchQuery) {
        articles.filter { article ->
            val catOk = selectedCategory == "All" || article.category.equals(selectedCategory, ignoreCase = true)
            val qOk = searchQuery.isBlank() ||
                article.titleEn.contains(searchQuery, ignoreCase = true) ||
                article.titleHi.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeaderRow(
                title = strings.latestNews,
                actionLabel = "+ ${strings.postListing}",
                onActionClick = { showPublish = true }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyModuleState(
                    icon = Icons.Filled.Newspaper,
                    title = if (language == AppLanguage.HINDI) "कोई समाचार नहीं" else "No articles found",
                    subtitle = if (language == AppLanguage.HINDI) "ताज़ा समाचार जोड़ें या श्रेणी बदलें।" else "Switch category or publish an update."
                )
            }
        } else {
            items(filtered, key = { it.id }) { article ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedArticle = article }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(text = article.category)
                                StatusPill(
                                    text = article.region,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            IconButton(onClick = { onToggleBookmark(article) }) {
                                Icon(
                                    imageVector = if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "Bookmark article",
                                    tint = if (article.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = if (language == AppLanguage.HINDI) article.titleHi else article.titleEn,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI) article.summaryHi else article.summaryEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    onInspectPoster(article.authorId, article.authorName, "News: ${article.titleEn}")
                                }
                            ) {
                                val authorUser = usersById[article.authorId]
                                UserAvatarBadge(
                                    name = article.authorName,
                                    isVerified = authorUser?.isVerified == true,
                                    isAdmin = authorUser?.isAdmin == true,
                                    sizeDp = 24
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("${strings.postedByLabel}: ${article.authorName}")
                            }
                            TextButton(onClick = { onLikeNews(article.id) }) {
                                Icon(Icons.Filled.ThumbUp, contentDescription = "Like article", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${article.likesCount}")
                            }
                        }
                    }
                }
            }
        }
    }

    expandedArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { expandedArticle = null },
            title = { Text(if (language == AppLanguage.HINDI) article.titleHi else article.titleEn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(text = "${article.category} • ${article.region}")
                    Text(if (language == AppLanguage.HINDI) article.summaryHi else article.summaryEn)
                    Text(
                        text = if (language == AppLanguage.HINDI) article.titleEn else article.titleHi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { expandedArticle = null }) { Text("OK") }
            }
        )
    }

    if (showPublish) {
        var titleEn by remember { mutableStateOf("") }
        var titleHi by remember { mutableStateOf("") }
        var summary by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("National") }
        var region by remember { mutableStateOf("All India") }

        AlertDialog(
            onDismissRequest = { showPublish = false },
            title = { Text("${strings.postListing} • ${strings.news}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = titleEn,
                        onValueChange = { titleEn = it },
                        label = { Text("Headline (English)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = titleHi,
                        onValueChange = { titleHi = it },
                        label = { Text("शीर्षक (हिंदी - वैकल्पिक)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("National", "Business", "Agriculture", "Tech", "Sports")) { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    OutlinedTextField(
                        value = region,
                        onValueChange = { region = it },
                        label = { Text("City / Region") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = summary,
                        onValueChange = { summary = it },
                        label = { Text("Story Summary") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPublishNews(titleEn, titleHi, summary, category, region)
                        showPublish = false
                    },
                    enabled = titleEn.isNotBlank() && summary.isNotBlank()
                ) { Text(strings.submit) }
            },
            dismissButton = { TextButton(onClick = { showPublish = false }) { Text(strings.cancel) } }
        )
    }
}
