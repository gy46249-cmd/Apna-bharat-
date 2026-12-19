package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.*
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.data.repository.NearbyPersonUi
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import com.example.ui.viewmodel.BazaarSection

private data class QuickModuleItem(
    val title: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    locationFilter: LocationFilter,
    searchQuery: String,
    marketplaceItems: List<MarketplaceItemEntity>,
    newsArticles: List<NewsArticleEntity>,
    nearbyPeople: List<NearbyPersonUi>,
    socialPosts: List<SocialPostEntity> = emptyList(),
    likedPostIds: Set<Long> = emptySet(),
    usersById: Map<Long, UserEntity>,
    onSearchChange: (String) -> Unit,
    onCreatePost: (String, List<String>) -> Unit = { _, _ -> },
    onUpdatePost: (Long, String, List<String>) -> Unit = { _, _, _ -> },
    onDeletePost: (Long) -> Unit = {},
    onTogglePostLike: (Long) -> Unit = {},
    onOpenPostComments: (Long) -> Unit = {},
    onOpenBazaarSection: (BazaarSection) -> Unit,
    onOpenReels: () -> Unit,
    onOpenChatTab: () -> Unit,
    onOpenProfileTab: () -> Unit,
    onOpenAdmin: () -> Unit,
    onInspectPoster: (Long, String, String) -> Unit,
    onMessageSeller: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<SocialPostEntity?>(null) }

    val filteredPosts = remember(socialPosts, locationFilter, searchQuery) {
        socialPosts.filter { post ->
            val locOk = IndianCities.matchesLocation(post.authorCity, post.authorState, locationFilter)
            val queryOk = searchQuery.isBlank() ||
                post.caption.contains(searchQuery, ignoreCase = true) ||
                post.authorName.contains(searchQuery, ignoreCase = true)
            locOk && queryOk
        }
    }

    val filteredDeals = remember(marketplaceItems, locationFilter, searchQuery) {
        marketplaceItems.filter { item ->
            val locOk = IndianCities.matchesLocation(item.city, item.state, locationFilter)
            val queryOk = searchQuery.isBlank() ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.titleHi.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true)
            locOk && queryOk
        }.take(6)
    }

    val filteredNews = remember(newsArticles, searchQuery) {
        newsArticles.filter { article ->
            searchQuery.isBlank() ||
                article.titleEn.contains(searchQuery, ignoreCase = true) ||
                article.titleHi.contains(searchQuery, ignoreCase = true)
        }.take(3)
    }

    val modules = listOf(
        QuickModuleItem(strings.marketplace, Icons.Filled.Storefront, MaterialTheme.colorScheme.primary, "hub_marketplace") {
            onOpenBazaarSection(BazaarSection.MARKETPLACE)
        },
        QuickModuleItem(strings.jobsServices, Icons.Filled.Work, MaterialTheme.colorScheme.secondary, "hub_jobs") {
            onOpenBazaarSection(BazaarSection.JOBS)
        },
        QuickModuleItem(strings.news, Icons.Filled.Newspaper, MaterialTheme.colorScheme.tertiary, "hub_news") {
            onOpenBazaarSection(BazaarSection.NEWS)
        },
        QuickModuleItem(strings.matrimony, Icons.Filled.Favorite, Color(0xFFC2185B), "hub_matrimony") {
            onOpenBazaarSection(BazaarSection.MATRIMONY)
        },
        QuickModuleItem(strings.nearbyPeople, Icons.Filled.NearMe, MaterialTheme.colorScheme.primary, "hub_nearby") {
            onOpenBazaarSection(BazaarSection.NEARBY)
        },
        QuickModuleItem(strings.reelsVideo, Icons.Filled.PlayCircleFilled, Color(0xFF8E24AA), "hub_reels") {
            onOpenReels()
        },
        QuickModuleItem(strings.property, Icons.Filled.Apartment, MaterialTheme.colorScheme.secondary, "hub_property") {
            onOpenBazaarSection(BazaarSection.PROPERTY)
        },
        QuickModuleItem(strings.farmerServices, Icons.Filled.Agriculture, MaterialTheme.colorScheme.tertiary, "hub_farmer") {
            onOpenBazaarSection(BazaarSection.FARMER)
        },
        QuickModuleItem(strings.mobileRecharge, Icons.Filled.PhoneAndroid, MaterialTheme.colorScheme.primary, "hub_recharge") {
            onOpenBazaarSection(BazaarSection.RECHARGE)
        },
        QuickModuleItem(strings.chatMessaging, Icons.Filled.Chat, MaterialTheme.colorScheme.secondary, "hub_chat") {
            onOpenChatTab()
        },
        QuickModuleItem(strings.publicPrivateProfile, Icons.Filled.AccountCircle, MaterialTheme.colorScheme.tertiary, "hub_profile") {
            onOpenProfileTab()
        },
        QuickModuleItem(strings.adminDashboard, Icons.Filled.AdminPanelSettings, Color(0xFF5D4037), "hub_admin") {
            onOpenAdmin()
        }
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_lazy_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onOpenBazaarSection(BazaarSection.MARKETPLACE) }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_bharat_hero),
                    contentDescription = "Apna Bharat digital bazaar banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xE61D3557),
                                    Color(0xAA1D3557),
                                    Color(0x33000000)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.CenterStart),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(
                            text = if (language == AppLanguage.HINDI) "नमस्ते ${currentUser.fullName} 🙏" else "Namaste, ${currentUser.fullName}",
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI) "हर शहर, हर गांव — अपना बाज़ार" else "Bharat's Own Social Bazaar",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI)
                                "खरीदारी, नौकरी, प्रॉपर्टी, विवाह, किसान सेवा व रील्स"
                            else "Buy/Sell • Jobs • Property • Kisan • Matrimony • Reels",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Global Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(strings.searchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input")
            )
        }

        // All 12 Services Launcher Grid (4 columns x 3 rows)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(title = strings.quickServices)
                modules.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { mod ->
                            Surface(
                                onClick = mod.onClick,
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 84.dp)
                                    .testTag(mod.testTag)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(mod.accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = mod.icon,
                                            contentDescription = mod.title,
                                            tint = mod.accent,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Text(
                                        text = mod.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Community Feed Composer ("What's on your mind?") & Social Posts
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = strings.communityPostsTitle,
                    actionLabel = "+ ${strings.createPostAction}",
                    onActionClick = { showCreatePostDialog = true }
                )
                Surface(
                    onClick = { showCreatePostDialog = true },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("home_create_post_bar")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UserAvatarBadge(
                            name = currentUser.fullName,
                            isVerified = currentUser.isVerified,
                            isAdmin = currentUser.isAdmin,
                            sizeDp = 40,
                            photoUri = currentUser.profilePhotoUri
                        )
                        Text(
                            text = strings.postPlaceholderHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Filled.AddPhotoAlternate,
                            contentDescription = strings.addPhotosAction,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (filteredPosts.isNotEmpty()) {
            items(filteredPosts, key = { "social_post_${it.id}" }) { post ->
                SocialPostCard(
                    post = post,
                    currentUser = currentUser,
                    authorUser = usersById[post.authorId],
                    isLiked = post.id in likedPostIds,
                    language = language,
                    onToggleLike = { onTogglePostLike(post.id) },
                    onOpenComments = { onOpenPostComments(post.id) },
                    onEditPost = { editingPost = post },
                    onDeletePost = { onDeletePost(post.id) },
                    onInspectAuthor = {
                        onInspectPoster(post.authorId, post.authorName, "Post: ${post.caption.take(36)}")
                    },
                    onMessageAuthor = {
                        onMessageSeller(post.authorId, post.authorName, "Post by ${post.authorName}")
                    }
                )
            }
        }

        // Quick Mobile Recharge Promo Strip
        item {
            Surface(
                onClick = { onOpenBazaarSection(BazaarSection.RECHARGE) },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_recharge_promo")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (language == AppLanguage.HINDI) "फास्ट मोबाइल रिचार्ज (Jio, Airtel, Vi, BSNL)" else "Instant Mobile Recharge",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = if (language == AppLanguage.HINDI) "5G अनलिमिटेड प्लान व बिल भुगतान" else "5G Unlimited, Data & Cricket Packs",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                    FilledTonalButton(onClick = { onOpenBazaarSection(BazaarSection.RECHARGE) }) {
                        Text(strings.mobileRecharge)
                    }
                }
            }
        }

        // Trending Marketplace Deals
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = strings.trendingDeals,
                    actionLabel = strings.viewAll,
                    onActionClick = { onOpenBazaarSection(BazaarSection.MARKETPLACE) }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filteredDeals, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .width(230.dp)
                                .clickable { onOpenBazaarSection(BazaarSection.MARKETPLACE) }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(text = item.category)
                                    Text(
                                        text = item.city,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (language == AppLanguage.HINDI) item.titleHi else item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatInr(item.priceInr),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    onClick = {
                                        onInspectPoster(item.sellerId, item.sellerName, "Marketplace: ${item.title}")
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val poster = usersById[item.sellerId]
                                        UserAvatarBadge(
                                            name = item.sellerName,
                                            isVerified = poster?.isVerified == true,
                                            sizeDp = 24,
                                            photoUri = poster?.profilePhotoUri
                                        )
                                        Text(
                                            text = "${strings.postedByLabel}: ${item.sellerName}",
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            onInspectPoster(item.sellerId, item.sellerName, "Marketplace: ${item.title}")
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.contactAction, maxLines = 1)
                                    }
                                    if (item.sellerId != currentUser.id) {
                                        Button(
                                            onClick = {
                                                onMessageSeller(item.sellerId, item.sellerName, "Marketplace: ${item.title}")
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.messageSeller, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Nearby People Teaser
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = strings.nearbyPeople,
                    actionLabel = strings.viewAll,
                    onActionClick = { onOpenBazaarSection(BazaarSection.NEARBY) }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(nearbyPeople.take(5), key = { it.user.id }) { nearby ->
                        Surface(
                            onClick = { onOpenBazaarSection(BazaarSection.NEARBY) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            modifier = Modifier.width(172.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    UserAvatarBadge(
                                        name = nearby.user.fullName,
                                        isVerified = nearby.user.isVerified,
                                        sizeDp = 38,
                                        photoUri = nearby.user.profilePhotoUri
                                    )
                                    Column {
                                        Text(
                                            text = nearby.user.fullName,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${nearby.distanceKm.toInt()} km • ${nearby.user.city}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = if (nearby.user.isPrivateProfile) strings.privateProfile else nearby.user.profession,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Latest Bharat Samachar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderRow(
                    title = strings.latestNews,
                    actionLabel = strings.viewAll,
                    onActionClick = { onOpenBazaarSection(BazaarSection.NEWS) }
                )
                filteredNews.forEach { article ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBazaarSection(BazaarSection.NEWS) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(text = article.category)
                                Text(
                                    text = article.region,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.HINDI) article.titleHi else article.titleEn,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (language == AppLanguage.HINDI) article.summaryHi else article.summaryEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }

    if (showCreatePostDialog) {
        CreateOrEditPostDialog(
            initialPost = null,
            language = language,
            onDismiss = { showCreatePostDialog = false },
            onSubmit = { caption, photos ->
                onCreatePost(caption, photos)
                showCreatePostDialog = false
            }
        )
    }

    editingPost?.let { target ->
        CreateOrEditPostDialog(
            initialPost = target,
            language = language,
            onDismiss = { editingPost = null },
            onSubmit = { caption, photos ->
                onUpdatePost(target.id, caption, photos)
                editingPost = null
            }
        )
    }
}
