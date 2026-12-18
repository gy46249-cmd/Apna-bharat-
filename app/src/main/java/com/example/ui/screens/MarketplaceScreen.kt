package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.AppLanguage
import com.example.data.local.MarketplaceItemEntity
import com.example.data.local.UserEntity
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings

@Composable
fun MarketplaceScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    locationFilter: LocationFilter,
    searchQuery: String,
    items: List<MarketplaceItemEntity>,
    usersById: Map<Long, UserEntity>,
    onCreateItem: (String, String, Long, String, String, String, String?) -> Unit,
    onMarkSold: (Long) -> Unit,
    onInspectPoster: (Long, String, String) -> Unit,
    onMessageSeller: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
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
                            if (!item.imageUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = Uri.parse(item.imageUri),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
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
                            Text(
                                text = formatInr(item.priceInr),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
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
                                        modifier = Modifier.weight(1f)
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
                                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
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
            onSubmit = { title, desc, price, cat, cond, city, uri ->
                onCreateItem(title, desc, price, cat, cond, city, uri)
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
    onSubmit: (String, String, Long, String, String, String, String?) -> Unit
) {
    val strings = LocalStrings.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Electronics") }
    var condition by remember { mutableStateOf("Like New") }
    var city by remember { mutableStateOf(defaultCity) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> pickedUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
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
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (pickedUri == null) "Select Photo (Photo Picker)" else "Photo Selected ✓")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    if (title.isNotBlank() && price > 0) {
                        onSubmit(title, description, price, category, condition, city, pickedUri?.toString())
                    }
                },
                enabled = title.isNotBlank() && (priceText.toLongOrNull() ?: 0L) > 0L
            ) {
                Text(strings.submit)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
