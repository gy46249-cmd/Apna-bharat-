package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.*
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun PropertyScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    locationFilter: LocationFilter,
    searchQuery: String,
    properties: List<PropertyEntity>,
    usersById: Map<Long, UserEntity>,
    onCreateProperty: (String, String, String, String, Int, Int, String, String, List<String>) -> Unit,
    onDeleteProperty: (PropertyEntity) -> Unit = {},
    onReportProperty: (Long, String, String) -> Unit = { _, _, _ -> },
    onInspectPoster: (Long, String, String) -> Unit,
    onMessageOwner: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var filterType by remember { mutableStateOf("ALL") }
    var propertyTypeFilter by remember { mutableStateOf("ALL") }
    var showCreate by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<PropertyEntity?>(null) }

    val filtered = remember(properties, locationFilter, searchQuery, filterType, propertyTypeFilter) {
        properties.filter { prop ->
            val locOk = IndianCities.matchesLocation(prop.city, prop.state, locationFilter)
            val typeOk = filterType == "ALL" || prop.listingType == filterType
            val propTypeOk = propertyTypeFilter == "ALL" || prop.propertyType == propertyTypeFilter
            val qOk = searchQuery.isBlank() ||
                prop.title.contains(searchQuery, ignoreCase = true) ||
                prop.city.contains(searchQuery, ignoreCase = true) ||
                prop.priceLabel.contains(searchQuery, ignoreCase = true)
            locOk && typeOk && propTypeOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeaderRow(
                title = strings.property,
                actionLabel = "+ ${strings.postListing}",
                onActionClick = { showCreate = true }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("ALL" to "All", "BUY" to "Buy", "SELL" to "Sell", "RENT" to "Rent")) { (key, label) ->
                    FilterChip(selected = filterType == key, onClick = { filterType = key }, label = { Text(label) })
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("ALL", "APARTMENT", "INDEPENDENT_HOUSE", "SHOP", "LAND", "PLOT", "COMMERCIAL")) { pt ->
                    FilterChip(
                        selected = propertyTypeFilter == pt,
                        onClick = { propertyTypeFilter = pt },
                        label = { Text(pt.replace("_", " ")) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyModuleState(
                    icon = Icons.Filled.Apartment,
                    title = if (language == AppLanguage.HINDI) "कोई प्रॉपर्टी नहीं मिली" else "No properties found",
                    subtitle = if (language == AppLanguage.HINDI) "नया घर, दुकान, ज़मीन या प्लॉट जोड़ें।" else "Post a house, shop, land, or plot."
                )
            }
        } else {
            items(filtered, key = { it.id }) { prop ->
                val photos = remember(prop.imageUri, prop.galleryUris) {
                    MediaStorageHelper.parsePhotoGallery(prop.imageUri, prop.galleryUris)
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (photos.isNotEmpty()) {
                            val pagerState = rememberPagerState(pageCount = { photos.size })
                            Box(
                                modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                                    AsyncImage(model = Uri.parse(photos[page]), contentDescription = prop.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(text = prop.listingType)
                                StatusPill(
                                    text = prop.propertyType.replace("_", " "),
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            if (prop.isReraVerified) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.Verified, contentDescription = "RERA Verified", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                    Text("RERA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                        Text(if (language == AppLanguage.HINDI) prop.titleHi else prop.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${if (prop.bhk > 0) "${prop.bhk} BHK • " else ""}${prop.areaSqFt} sq.ft • ${prop.city}, ${prop.state}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(prop.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val posterUser = usersById[prop.ownerId]
                        val isOwnPost = prop.ownerId == currentUser.id
                        val contextTag = "Property: ${prop.title}"
                        PosterInfoBar(
                            posterName = prop.ownerName,
                            posterUser = posterUser,
                            isOwnPost = isOwnPost,
                            locationText = IndianCities.formatCityWithDistrictAndState(prop.city, prop.state, language),
                            language = language,
                            onClick = { onInspectPoster(prop.ownerId, prop.ownerName, contextTag) }
                        )
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(prop.priceLabel, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                            IconButton(onClick = { shareViaAndroidSheet(context, strings.shareAction, "${prop.title} (${prop.priceLabel}) - ${prop.city}") }) {
                                Icon(Icons.Filled.Share, contentDescription = strings.shareAction)
                            }
                            IconButton(onClick = { reportTarget = prop }) {
                                Icon(Icons.Filled.Flag, contentDescription = "Report property")
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ContactPosterButton(
                                isOwnPost = isOwnPost,
                                language = language,
                                modifier = Modifier.weight(1f),
                                onClick = { onInspectPoster(prop.ownerId, prop.ownerName, contextTag) }
                            )
                            if (isOwnPost) {
                                OutlinedButton(
                                    onClick = { onDeleteProperty(prop) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text("Delete") }
                            } else {
                                FilledTonalButton(
                                    onClick = { onMessageOwner(prop.ownerId, prop.ownerName, contextTag) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("property_chat_${prop.id}")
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

    if (showCreate) {
        CreatePropertyDialog(
            defaultCity = currentUser.city,
            language = language,
            onDismiss = { showCreate = false },
            onSubmit = { title, listingType, propType, price, bhk, sqft, city, desc, photos ->
                onCreateProperty(title, listingType, propType, price, bhk, sqft, city, desc, photos)
                showCreate = false
            }
        )
    }

    reportTarget?.let { prop ->
        ReportContentDialog(
            targetLabel = "Property: ${prop.title}",
            language = language,
            onDismiss = { reportTarget = null },
            onSubmit = { reason ->
                onReportProperty(prop.id, prop.title, reason)
                reportTarget = null
            }
        )
    }
}

@Composable
private fun CreatePropertyDialog(
    defaultCity: String,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, Int, Int, String, String, List<String>) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var listingType by remember { mutableStateOf("SELL") }
    var propertyType by remember { mutableStateOf("INDEPENDENT_HOUSE") }
    var priceLabel by remember { mutableStateOf("") }
    var bhkText by remember { mutableStateOf("2") }
    var areaText by remember { mutableStateOf("1100") }
    var city by remember { mutableStateOf(defaultCity) }
    var desc by remember { mutableStateOf("") }
    var pickedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        if (uris.isNotEmpty()) pickedUris = (pickedUris + uris).distinct().take(4)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.postListing} • ${strings.property}") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Property Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("BUY", "SELL", "RENT").forEach { t ->
                        FilterChip(selected = listingType == t, onClick = { listingType = t }, label = { Text(t) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("APARTMENT", "INDEPENDENT_HOUSE", "SHOP", "LAND", "PLOT", "COMMERCIAL")) { pt ->
                        FilterChip(selected = propertyType == pt, onClick = { propertyType = pt }, label = { Text(pt.replace("_", " ")) })
                    }
                }
                OutlinedTextField(value = priceLabel, onValueChange = { priceLabel = it }, label = { Text("Price (e.g. ₹65 Lakhs or ₹22,000/mo)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = bhkText, onValueChange = { bhkText = it.filter { c -> c.isDigit() } }, label = { Text("BHK") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = areaText, onValueChange = { areaText = it.filter { c -> c.isDigit() } }, label = { Text("Sq.Ft") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                StateDistrictCityField(selectedCity = city, onCitySelected = { city = it }, label = strings.cityLabel, language = language)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Details") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (pickedUris.isEmpty()) "Add Photos (up to 4)" else "${pickedUris.size}/4 Photos Added")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        val saved = if (pickedUris.isNotEmpty()) {
                            MediaStorageHelper.persistPickedPhotos(context, pickedUris, "property_photos")
                        } else emptyList()
                        onSubmit(title, listingType, propertyType, priceLabel, bhkText.toIntOrNull() ?: 0, areaText.toIntOrNull() ?: 1000, city, desc, saved)
                    }
                },
                enabled = title.isNotBlank() && priceLabel.isNotBlank()
            ) { Text(strings.submit) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
