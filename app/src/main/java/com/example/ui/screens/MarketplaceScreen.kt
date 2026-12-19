package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.AppLanguage
import com.example.data.local.MarketplaceItemEntity
import com.example.data.local.MediaStorageHelper
import com.example.data.local.UserEntity
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun MarketplaceScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    locationFilter: LocationFilter,
    searchQuery: String,
    items: List<MarketplaceItemEntity>,
    usersById: Map<Long, UserEntity>,
    onCreateItem: (String, String, Long, String, String, String, String?, List<String>) -> Unit,
    onMarkSold: (Long) -> Unit,
    onInspectPoster: (Long, String, String) -> Unit,
    onMessageSeller: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val categories = listOf("All", "Vehicles", "Electronics", "Fashion", "Home", "Handicrafts")
    var selectedCategory by remember { mutableStateOf("All") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(items, locationFilter, searchQuery, selectedCategory) {
        items.filter { item ->
            val locOk = IndianCities.matchesLocation(item.city, item.state, locationFilter)
            val catOk = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
            val qOk = searchQuery.isBlank() ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.titleHi.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true)
            locOk && catOk && qOk
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeaderRow(
                    title = strings.marketplace,
                    actionLabel = "+ ${strings.postListing}",
                    onActionClick = { showCreateDialog = true }
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("market_cat_$cat")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyModuleState(
                        icon = Icons.Filled.Storefront,
                        title = if (language == AppLanguage.HINDI) "कोई सामान नहीं मिला" else "No listings found",
                        subtitle = if (language == AppLanguage.HINDI) "अपनी पहली वस्तु बेचने के लिए 'नया जोड़ें' दबाएं।" else "Tap Post New to list an item for all India."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    val photos = remember(item.imageUri, item.galleryUris) {
                        MediaStorageHelper.parsePhotoGallery(item.imageUri, item.galleryUris)
                    }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (photos.isNotEmpty()) {
                                val pagerState = rememberPagerState(pageCount = { photos.size })
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                                        AsyncImage(
                                            model = Uri.parse(photos[page]),
                                            contentDescription = item.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    if (photos.size > 1) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color(0xAA000000),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = "${pagerState.currentPage + 1}/${photos.size}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill(text = item.category)
                                    StatusPill(
                                        text = item.condition,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    if (item.status == "SOLD") {
                                        StatusPill(
                                            text = "SOLD",
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                                Text(
                                    text = "${item.city}, ${item.state}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.HINDI) item.titleHi else item.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (language == AppLanguage.HINDI) item.descriptionHi else item.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val posterUser = usersById[item.sellerId]
                            val isOwnPost = item.sellerId == currentUser.id
                            val contextTag = "Marketplace: ${item.title}"
                            PosterInfoBar(
                                posterName = item.sellerName,
                                posterUser = posterUser,
                                isOwnPost = isOwnPost,
                                locationText = IndianCities.formatCityWithDistrictAndState(item.city, item.state, language),
                                language = language,
                                modifier = Modifier.testTag("market_poster_${item.id}"),
                                onClick = { onInspectPoster(item.sellerId, item.sellerName, contextTag) }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatInr(item.priceInr),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(
                                    onClick = {
                                        val titleText = if (language == AppLanguage.HINDI) item.titleHi else item.title
                                        val shareText = if (language == AppLanguage.HINDI) {
                                            "अपना भारत बाज़ार: $titleText (${formatInr(item.priceInr)}) — ${item.city}, ${item.state}। विक्रेता: ${item.sellerName} #अपनाभारत"
                                        } else {
                                            "Apna Bharat Bazaar: $titleText (${formatInr(item.priceInr)}) in ${item.city}, ${item.state} by ${item.sellerName} #ApnaBharat"
                                        }
                                        shareViaAndroidSheet(context, strings.shareAction, shareText)
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = strings.shareAction, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.shareAction)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ContactPosterButton(
                                    isOwnPost = isOwnPost,
                                    language = language,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("market_contact_${item.id}"),
                                    onClick = { onInspectPoster(item.sellerId, item.sellerName, contextTag) }
                                )
                                if (isOwnPost && item.status == "ACTIVE") {
                                    Button(
                                        onClick = { onMarkSold(item.id) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text(if (language == AppLanguage.HINDI) "बिक गया" else "Mark Sold")
                                    }
                                } else if (!isOwnPost && item.status == "ACTIVE") {
                                    FilledTonalButton(
                                        onClick = { onMessageSeller(item.sellerId, item.sellerName, contextTag) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("market_chat_${item.id}")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.messageSeller)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateMarketplaceItemDialog(
            defaultCity = currentUser.city,
            language = language,
            onDismiss = { showCreateDialog = false },
            onSubmit = { title, desc, price, cat, cond, city, primaryUri, gallery ->
                onCreateItem(title, desc, price, cat, cond, city, primaryUri, gallery)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateMarketplaceItemDialog(
    defaultCity: String,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Long, String, String, String, String?, List<String>) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Electronics") }
    var condition by remember { mutableStateOf("Like New") }
    var city by remember { mutableStateOf(defaultCity) }
    var pickedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isSaving by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            pickedUris = (pickedUris + uris).distinct().take(4)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text("${strings.postListing} • ${strings.marketplace}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Item Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Price (₹ INR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Electronics", "Vehicles", "Fashion", "Home", "Handicrafts")) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                StateDistrictCityField(
                    selectedCity = city,
                    onCitySelected = { city = it },
                    label = strings.cityLabel,
                    language = language,
                    modifier = Modifier.fillMaxWidth()
                )
                if (pickedUris.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(pickedUris) { idx, uri ->
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                            ) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Selected image ${idx + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                IconButton(
                                    onClick = { pickedUris = pickedUris.filterIndexed { i, _ -> i != idx } },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Surface(shape = CircleShape, color = Color(0xAA000000)) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = strings.deletePostAction,
                                            tint = Color.White,
                                            modifier = Modifier
                                                .padding(2.dp)
                                                .size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (pickedUris.isEmpty()) strings.addPhotosAction
                        else "${pickedUris.size}/4 ${strings.addPhotosAction}"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    if (!isSaving && title.isNotBlank() && price > 0) {
                        isSaving = true
                        scope.launch {
                            val saved = if (pickedUris.isNotEmpty()) {
                                MediaStorageHelper.persistPickedPhotos(context, pickedUris, "marketplace_photos")
                            } else {
                                emptyList()
                            }
                            isSaving = false
                            onSubmit(title, description, price, category, condition, city, saved.firstOrNull(), saved)
                        }
                    }
                },
                enabled = !isSaving && title.isNotBlank() && (priceText.toLongOrNull() ?: 0L) > 0L
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(strings.submit)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text(strings.cancel) }
        }
    )
}
