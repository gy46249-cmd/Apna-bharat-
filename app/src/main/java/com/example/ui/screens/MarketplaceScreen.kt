package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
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
fun MarketplaceScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    locationFilter: LocationFilter,
    searchQuery: String,
    items: List<MarketplaceItemEntity>,
    usersById: Map<Long, UserEntity>,
    wishlistIds: Set<Long> = emptySet(),
    cartItems: List<CartItemEntity> = emptyList(),
    reviews: List<ProductReviewEntity> = emptyList(),
    myOrders: List<MarketplaceOrderEntity> = emptyList(),
    onCreateItem: (String, String, Long, String, String, String, String?, List<String>) -> Unit,
    onUpdateItem: (MarketplaceItemEntity) -> Unit = {},
    onDeleteItem: (MarketplaceItemEntity) -> Unit = {},
    onMarkSold: (Long) -> Unit,
    onToggleWishlist: (Long, Boolean) -> Unit = { _, _ -> },
    onAddToCart: (Long) -> Unit = {},
    onRemoveFromCart: (Long) -> Unit = {},
    onPlaceOrderRequest: (MarketplaceItemEntity, Int, String, String) -> Unit = { _, _, _, _ -> },
    onUpdateOrderStatus: (Long, String) -> Unit = { _, _ -> },
    onAddReview: (Long, Long, Int, String) -> Unit = { _, _, _, _ -> },
    onReportItem: (Long, String, String) -> Unit = { _, _, _ -> },
    onInspectPoster: (Long, String, String) -> Unit,
    onMessageSeller: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val categories = listOf("All", "Saved", "Vehicles", "Electronics", "Fashion", "Home", "Handicrafts")
    val priceFilters = listOf("ALL" to "All Prices", "UNDER_2K" to "< ₹2k", "MID" to "₹2k–₹10k", "HIGH" to "> ₹10k")
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedPrice by remember { mutableStateOf("ALL") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<MarketplaceItemEntity?>(null) }
    var detailItem by remember { mutableStateOf<MarketplaceItemEntity?>(null) }
    var showCartDialog by remember { mutableStateOf(false) }
    var showOrdersDialog by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<MarketplaceItemEntity?>(null) }

    val filtered = remember(items, locationFilter, searchQuery, selectedCategory, selectedPrice, wishlistIds) {
        items.filter { item ->
            val locOk = IndianCities.matchesLocation(item.city, item.state, locationFilter)
            val catOk = when (selectedCategory) {
                "All" -> true
                "Saved" -> item.id in wishlistIds
                else -> item.category.equals(selectedCategory, ignoreCase = true)
            }
            val priceOk = when (selectedPrice) {
                "UNDER_2K" -> item.priceInr < 2_000L
                "MID" -> item.priceInr in 2_000L..10_000L
                "HIGH" -> item.priceInr > 10_000L
                else -> true
            }
            val qOk = searchQuery.isBlank() ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.titleHi.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true)
            locOk && catOk && priceOk && qOk
        }
    }

    val ratingsBySeller = remember(reviews) {
        reviews.groupBy { it.sellerId }.mapValues { (_, list) -> list.map { it.rating }.average() }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { showCartDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("market_cart_button")
                    ) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (language == AppLanguage.HINDI) "कार्ट (${cartItems.size})" else "Cart (${cartItems.size})")
                    }
                    OutlinedButton(
                        onClick = { showOrdersDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("market_orders_button")
                    ) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (language == AppLanguage.HINDI) "ऑर्डर (${myOrders.size})" else "Orders (${myOrders.size})")
                    }
                }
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

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(priceFilters) { (key, label) ->
                        FilterChip(
                            selected = selectedPrice == key,
                            onClick = { selectedPrice = key },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyModuleState(
                        icon = Icons.Filled.Storefront,
                        title = if (language == AppLanguage.HINDI) "कोई सामान नहीं मिला" else "No listings found",
                        subtitle = if (language == AppLanguage.HINDI) "फ़िल्टर बदलें या नई वस्तु जोड़ें।" else "Adjust filters or tap Post New to list an item."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    val photos = remember(item.imageUri, item.galleryUris) {
                        MediaStorageHelper.parsePhotoGallery(item.imageUri, item.galleryUris)
                    }
                    val isWishlisted = item.id in wishlistIds
                    val sellerAvg = ratingsBySeller[item.sellerId]
                    val itemReviews = remember(reviews, item.id) { reviews.filter { it.itemId == item.id } }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { detailItem = item }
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
                                IconButton(
                                    onClick = { onToggleWishlist(item.id, isWishlisted) },
                                    modifier = Modifier.testTag("market_wish_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "Save to wishlist",
                                        tint = if (isWishlisted) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = if (language == AppLanguage.HINDI) item.titleHi else item.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (language == AppLanguage.HINDI) item.descriptionHi else item.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatInr(item.priceInr),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (sellerAvg != null) {
                                    StatusPill(
                                        text = "★ ${String.format(java.util.Locale.US, "%.1f", sellerAvg)} (${itemReviews.size})",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                IconButton(onClick = {
                                    val titleText = if (language == AppLanguage.HINDI) item.titleHi else item.title
                                    shareViaAndroidSheet(context, strings.shareAction, "$titleText (${formatInr(item.priceInr)}) - ${item.city}, ${item.state}")
                                }) {
                                    Icon(Icons.Filled.Share, contentDescription = strings.shareAction)
                                }
                                IconButton(onClick = { reportTarget = item }) {
                                    Icon(Icons.Filled.Flag, contentDescription = "Report listing")
                                }
                            }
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isOwnPost) {
                                    OutlinedButton(
                                        onClick = { editingItem = item },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    ) {
                                        Text(if (language == AppLanguage.HINDI) "संपादित" else "Edit")
                                    }
                                    if (item.status == "ACTIVE") {
                                        Button(
                                            onClick = { onMarkSold(item.id) },
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        ) {
                                            Text(if (language == AppLanguage.HINDI) "बिक गया" else "Sold")
                                        }
                                    }
                                    IconButton(onClick = { onDeleteItem(item) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                } else {
                                    FilledTonalButton(
                                        onClick = { onAddToCart(item.id) },
                                        enabled = item.status == "ACTIVE",
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (language == AppLanguage.HINDI) "कार्ट" else "Cart")
                                    }
                                    Button(
                                        onClick = { onMessageSeller(item.sellerId, item.sellerName, contextTag) },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("market_chat_${item.id}")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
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

    if (showCreateDialog || editingItem != null) {
        CreateOrEditMarketplaceItemDialog(
            existingItem = editingItem,
            defaultCity = currentUser.city,
            language = language,
            onDismiss = {
                showCreateDialog = false
                editingItem = null
            },
            onSubmit = { title, desc, price, cat, cond, city, primaryUri, gallery ->
                val target = editingItem
                if (target == null) {
                    onCreateItem(title, desc, price, cat, cond, city, primaryUri, gallery)
                } else {
                    val cityObj = IndianCities.findByName(city) ?: IndianCities.all.first()
                    val (encodedPrimary, encodedGallery) = MediaStorageHelper.encodePhotoGallery(gallery)
                    onUpdateItem(
                        target.copy(
                            title = title,
                            titleHi = title,
                            description = desc,
                            descriptionHi = desc,
                            priceInr = price,
                            category = cat,
                            condition = cond,
                            city = cityObj.nameEn,
                            state = cityObj.state,
                            imageUri = encodedPrimary ?: target.imageUri,
                            galleryUris = encodedGallery.ifBlank { target.galleryUris }
                        )
                    )
                }
                showCreateDialog = false
                editingItem = null
            }
        )
    }

    detailItem?.let { item ->
        val itemReviews = reviews.filter { it.itemId == item.id }
        var rating by remember { mutableIntStateOf(5) }
        var reviewComment by remember { mutableStateOf("") }
        var address by remember { mutableStateOf("${currentUser.city}, ${currentUser.state}") }
        AlertDialog(
            onDismissRequest = { detailItem = null },
            title = { Text(if (language == AppLanguage.HINDI) item.titleHi else item.title) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(formatInr(item.priceInr), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    Text(if (language == AppLanguage.HINDI) item.descriptionHi else item.description, style = MaterialTheme.typography.bodyMedium)
                    Text("${strings.postedByLabel}: ${item.sellerName} • ${item.city}, ${item.state}", style = MaterialTheme.typography.labelMedium)
                    if (item.sellerId != currentUser.id && item.status == "ACTIVE") {
                        HorizontalDivider()
                        Text(
                            if (language == AppLanguage.HINDI) "ऑर्डर अनुरोध (कोई ऑनलाइन भुगतान नहीं — कैश ऑन डिलीवरी / सीधी बात)"
                            else "Order Request (No online payment — COD / Direct Contact)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text(if (language == AppLanguage.HINDI) "डिलीवरी पता / शहर" else "Delivery City / Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onPlaceOrderRequest(item, 1, "COD_REQUEST", address)
                                    detailItem = null
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("COD Request") }
                            FilledTonalButton(
                                onClick = {
                                    onAddToCart(item.id)
                                    detailItem = null
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Add to Cart") }
                        }
                    }
                    HorizontalDivider()
                    Text(if (language == AppLanguage.HINDI) "समीक्षाएं (${itemReviews.size})" else "Reviews (${itemReviews.size})", style = MaterialTheme.typography.titleSmall)
                    itemReviews.forEach { rev ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("${rev.reviewerName} • ${"★".repeat(rev.rating)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    if (item.sellerId != currentUser.id) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (1..5).forEach { star ->
                                FilterChip(selected = rating == star, onClick = { rating = star }, label = { Text("$star★") })
                            }
                        }
                        OutlinedTextField(
                            value = reviewComment,
                            onValueChange = { reviewComment = it },
                            label = { Text(if (language == AppLanguage.HINDI) "अपनी समीक्षा लिखें" else "Write a review") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextButton(
                            onClick = {
                                if (reviewComment.isNotBlank()) {
                                    onAddReview(item.id, item.sellerId, rating, reviewComment)
                                    reviewComment = ""
                                }
                            }
                        ) { Text(if (language == AppLanguage.HINDI) "समीक्षा जोड़ें" else "Post Review") }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { detailItem = null }) { Text("Close") } }
        )
    }

    if (showCartDialog) {
        val cartDetails = cartItems.mapNotNull { c -> items.firstOrNull { it.id == c.itemId }?.let { c to it } }
        val total = cartDetails.sumOf { (c, i) -> i.priceInr * c.quantity }
        AlertDialog(
            onDismissRequest = { showCartDialog = false },
            title = { Text(if (language == AppLanguage.HINDI) "शॉपिंग कार्ट (स्थानीय)" else "Shopping Cart (Local)") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (cartDetails.isEmpty()) {
                        Text(if (language == AppLanguage.HINDI) "कार्ट खाली है" else "Your cart is empty.")
                    } else {
                        cartDetails.forEach { (c, i) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(i.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${c.quantity} × ${formatInr(i.priceInr)}", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onRemoveFromCart(i.id) }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove")
                                }
                            }
                        }
                        HorizontalDivider()
                        Text("Total: ${formatInr(total)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (language == AppLanguage.HINDI)
                                "ऑनलाइन भुगतान प्रदाता कनेक्ट नहीं है। ऑर्डर केवल विक्रेता से सीधी पुष्टि / COD अनुरोध के रूप में जाएगा।"
                            else "No online payment gateway connected. Placing requests sends direct COD/contact orders to sellers.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                if (cartDetails.isNotEmpty()) {
                    Button(onClick = {
                        cartDetails.forEach { (c, i) ->
                            onPlaceOrderRequest(i, c.quantity, "COD_REQUEST", "${currentUser.city}, ${currentUser.state}")
                            onRemoveFromCart(i.id)
                        }
                        showCartDialog = false
                    }) { Text(if (language == AppLanguage.HINDI) "ऑर्डर अनुरोध भेजें" else "Send Order Requests") }
                } else {
                    TextButton(onClick = { showCartDialog = false }) { Text("OK") }
                }
            },
            dismissButton = { TextButton(onClick = { showCartDialog = false }) { Text(strings.cancel) } }
        )
    }

    if (showOrdersDialog) {
        AlertDialog(
            onDismissRequest = { showOrdersDialog = false },
            title = { Text(if (language == AppLanguage.HINDI) "मेरे ऑर्डर अनुरोध" else "Order Requests") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (myOrders.isEmpty()) {
                        Text(if (language == AppLanguage.HINDI) "अभी कोई ऑर्डर नहीं" else "No orders yet.")
                    } else {
                        myOrders.forEach { order ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${order.itemTitle} ×${order.quantity}", style = MaterialTheme.typography.titleSmall)
                                    Text("${formatInr(order.totalInr)} • ${order.paymentMethod}", style = MaterialTheme.typography.bodySmall)
                                    StatusPill(text = order.status)
                                    if (order.sellerId == currentUser.id && order.status == "REQUESTED") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TextButton(onClick = { onUpdateOrderStatus(order.id, "CONFIRMED") }) { Text("Confirm") }
                                            TextButton(onClick = { onUpdateOrderStatus(order.id, "CANCELLED") }) { Text("Cancel") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showOrdersDialog = false }) { Text("Close") } }
        )
    }

    reportTarget?.let { item ->
        ReportContentDialog(
            targetLabel = "Listing: ${item.title}",
            language = language,
            onDismiss = { reportTarget = null },
            onSubmit = { reason ->
                onReportItem(item.id, item.title, reason)
                reportTarget = null
            }
        )
    }
}

@Composable
private fun CreateOrEditMarketplaceItemDialog(
    existingItem: MarketplaceItemEntity?,
    defaultCity: String,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Long, String, String, String, String?, List<String>) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(existingItem?.title ?: "") }
    var description by remember { mutableStateOf(existingItem?.description ?: "") }
    var priceText by remember { mutableStateOf(existingItem?.priceInr?.toString() ?: "") }
    var category by remember { mutableStateOf(existingItem?.category ?: "Electronics") }
    var condition by remember { mutableStateOf(existingItem?.condition ?: "Like New") }
    var city by remember { mutableStateOf(existingItem?.city ?: defaultCity) }
    var pickedUris by remember {
        mutableStateOf(
            if (existingItem != null) {
                MediaStorageHelper.parsePhotoGallery(existingItem.imageUri, existingItem.galleryUris).map { Uri.parse(it) }
            } else emptyList()
        )
    }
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
        title = { Text(if (existingItem == null) "${strings.postListing} • ${strings.marketplace}" else "Edit Listing") },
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
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                StateDistrictCityField(selectedCity = city, onCitySelected = { city = it }, label = strings.cityLabel, language = language)
                if (pickedUris.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(pickedUris) { idx, uri ->
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                            ) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Image ${idx + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                IconButton(
                                    onClick = { pickedUris = pickedUris.filterIndexed { i, _ -> i != idx } },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Surface(shape = CircleShape, color = Color(0xAA000000)) {
                                        Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.padding(2.dp).size(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (pickedUris.isEmpty()) strings.addPhotosAction else "${pickedUris.size}/4 ${strings.addPhotosAction}")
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
                            } else emptyList()
                            isSaving = false
                            onSubmit(title, description, price, category, condition, city, saved.firstOrNull(), saved)
                        }
                    }
                },
                enabled = !isSaving && title.isNotBlank() && (priceText.toLongOrNull() ?: 0L) > 0L
            ) {
                if (isSaving) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text(strings.submit)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text(strings.cancel) } }
    )
}
