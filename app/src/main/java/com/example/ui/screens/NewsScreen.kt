package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.*
import com.example.data.location.LocationFilter
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun NewsScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    locationFilter: LocationFilter,
    searchQuery: String,
    articles: List<NewsArticleEntity>,
    usersById: Map<Long, UserEntity>,
    activeComments: List<NewsCommentEntity> = emptyList(),
    onOpenComments: (Long?) -> Unit = {},
    onAddComment: (Long, String) -> Unit = { _, _ -> },
    onLikeNews: (Long) -> Unit,
    onToggleBookmark: (NewsArticleEntity) -> Unit,
    onReportNews: (Long, String, String) -> Unit = { _, _, _ -> },
    onInspectPoster: (Long, String, String) -> Unit,
    onPublishNews: (String, String, String, String, String, String?, String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val categories = listOf("All", "Business", "Agriculture", "Tech", "National", "Sports")
    var selectedCategory by remember { mutableStateOf("All") }
    var regionalOnly by remember { mutableStateOf(false) }
    var showPublish by remember { mutableStateOf(false) }
    var expandedArticle by remember { mutableStateOf<NewsArticleEntity?>(null) }
    var commentingArticle by remember { mutableStateOf<NewsArticleEntity?>(null) }
    var reportTarget by remember { mutableStateOf<NewsArticleEntity?>(null) }

    val filtered = remember(articles, selectedCategory, searchQuery, regionalOnly, locationFilter) {
        articles.filter { article ->
            val catOk = selectedCategory == "All" || article.category.equals(selectedCategory, ignoreCase = true)
            val regionOk = !regionalOnly || locationFilter.isAllIndia ||
                article.region.contains(locationFilter.city, ignoreCase = true) ||
                article.region.contains(locationFilter.state, ignoreCase = true) ||
                article.region.equals("All India", ignoreCase = true)
            val qOk = searchQuery.isBlank() ||
                article.titleEn.contains(searchQuery, ignoreCase = true) ||
                article.titleHi.contains(searchQuery, ignoreCase = true)
            catOk && regionOk && qOk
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !regionalOnly,
                    onClick = { regionalOnly = false },
                    label = { Text(if (language == AppLanguage.HINDI) "सभी भारत" else "All India") }
                )
                FilterChip(
                    selected = regionalOnly,
                    onClick = { regionalOnly = true },
                    label = { Text(if (language == AppLanguage.HINDI) "मेरे राज्य/ज़िले की खबरें" else "My State/District") }
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyModuleState(
                    icon = Icons.Filled.Newspaper,
                    title = if (language == AppLanguage.HINDI) "कोई समाचार नहीं" else "No articles found",
                    subtitle = if (language == AppLanguage.HINDI) "ताज़ा समाचार जोड़ें या श्रेणी बदलें।" else "Switch category or submit a local news update."
                )
            }
        } else {
            items(filtered, key = { it.id }) { article ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().clickable { expandedArticle = article }
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!article.mediaUri.isNullOrBlank()) {
                            AsyncImage(
                                model = Uri.parse(article.mediaUri),
                                contentDescription = article.titleEn,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp))
                            )
                        }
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

                        Text(if (language == AppLanguage.HINDI) article.titleHi else article.titleEn, style = MaterialTheme.typography.titleMedium)
                        Text(if (language == AppLanguage.HINDI) article.summaryHi else article.summaryEn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { onInspectPoster(article.authorId, article.authorName, "News: ${article.titleEn}") }) {
                                val authorUser = usersById[article.authorId]
                                UserAvatarBadge(name = article.authorName, isVerified = authorUser?.isVerified == true, isAdmin = authorUser?.isAdmin == true, sizeDp = 24)
                                Spacer(Modifier.width(6.dp))
                                Text(article.authorName)
                            }
                            Row {
                                IconButton(onClick = { onLikeNews(article.id) }) {
                                    Icon(Icons.Filled.ThumbUp, contentDescription = "Like")
                                }
                                IconButton(onClick = {
                                    commentingArticle = article
                                    onOpenComments(article.id)
                                }) {
                                    Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Comments")
                                }
                                IconButton(onClick = {
                                    val t = if (language == AppLanguage.HINDI) article.titleHi else article.titleEn
                                    shareViaAndroidSheet(context, strings.shareAction, "$t — Apna Bharat News (${article.region})")
                                }) {
                                    Icon(Icons.Filled.Share, contentDescription = strings.shareAction)
                                }
                                IconButton(onClick = { reportTarget = article }) {
                                    Icon(Icons.Filled.Flag, contentDescription = "Report news")
                                }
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
                }
            },
            confirmButton = { TextButton(onClick = { expandedArticle = null }) { Text("OK") } }
        )
    }

    commentingArticle?.let { article ->
        var draft by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = {
                commentingArticle = null
                onOpenComments(null)
            },
            title = { Text(if (language == AppLanguage.HINDI) "समाचार टिप्पणियां" else "Article Comments") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(
                        modifier = Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (activeComments.isEmpty()) {
                            Text(if (language == AppLanguage.HINDI) "पहली टिप्पणी लिखें" else "No comments yet.")
                        } else {
                            activeComments.forEach { c ->
                                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(c.authorName, style = MaterialTheme.typography.labelMedium)
                                        Text(c.text, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text(if (language == AppLanguage.HINDI) "टिप्पणी..." else "Add comment...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            if (draft.isNotBlank()) {
                                onAddComment(article.id, draft)
                                draft = ""
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send comment")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    commentingArticle = null
                    onOpenComments(null)
                }) { Text("Close") }
            }
        )
    }

    reportTarget?.let { article ->
        ReportContentDialog(
            targetLabel = "News: ${article.titleEn}",
            language = language,
            onDismiss = { reportTarget = null },
            onSubmit = { reason ->
                onReportNews(article.id, article.titleEn, reason)
                reportTarget = null
            }
        )
    }

    if (showPublish) {
        val scope = rememberCoroutineScope()
        var titleEn by remember { mutableStateOf("") }
        var titleHi by remember { mutableStateOf("") }
        var summary by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("National") }
        var region by remember { mutableStateOf(currentUser.city) }
        var pickedMedia by remember { mutableStateOf<Uri?>(null) }

        val mediaPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri -> pickedMedia = uri }

        AlertDialog(
            onDismissRequest = { showPublish = false },
            title = { Text("${strings.postListing} • ${strings.news}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!currentUser.isAdmin) {
                        Text(
                            if (language == AppLanguage.HINDI)
                                "नोट: प्रकाशित होने से पहले आपकी खबर एडमिन की मंजूरी के लिए जाएगी।"
                            else "Note: Community submissions go to Admin approval before appearing publicly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Headline (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("शीर्षक (हिंदी - वैकल्पिक)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("National", "Business", "Agriculture", "Tech", "Sports")) { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("State / District / City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Story Summary") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(
                        onClick = { mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (pickedMedia == null) "Attach Photo (Optional)" else "Photo Attached ✓")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            val savedUri = pickedMedia?.let {
                                MediaStorageHelper.persistPickedPhotos(context, listOf(it), "news_photos").firstOrNull()
                            }
                            onPublishNews(titleEn, titleHi, summary, category, region, savedUri, if (savedUri != null) "IMAGE" else "")
                            showPublish = false
                        }
                    },
                    enabled = titleEn.isNotBlank() && summary.isNotBlank()
                ) { Text(strings.submit) }
            },
            dismissButton = { TextButton(onClick = { showPublish = false }) { Text(strings.cancel) } }
        )
    }
}
