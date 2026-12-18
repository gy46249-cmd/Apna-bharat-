package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppLanguage
import com.example.data.local.FarmerServiceEntity
import com.example.data.local.MandiRateEntity
import com.example.data.local.UserEntity
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.ui.components.ContactPosterButton
import com.example.ui.components.PosterInfoBar
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StateDistrictCityField
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.SemanticError
import com.example.ui.theme.SemanticSuccess

@Composable
fun FarmerScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    locationFilter: LocationFilter,
    mandiRates: List<MandiRateEntity>,
    services: List<FarmerServiceEntity>,
    usersById: Map<Long, UserEntity>,
    onCreateService: (String, String, String, String, String) -> Unit,
    onInspectPoster: (Long, String, String) -> Unit,
    onMessageSeller: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    var showCreate by remember { mutableStateOf(false) }

    val filteredServices = remember(services, locationFilter) {
        services.filter { IndianCities.matchesLocation(it.city, it.state, locationFilter) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_kisan_banner),
                    contentDescription = "Kisan Seva fields banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0x22000000), Color(0xCC0D3B2E))))
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text(
                            text = strings.farmerServices,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI)
                                "ताज़ा मंडी भाव • ट्रैक्टर किराया • मिट्टी जांच"
                            else "Live Mandi Bhav • Tractor Rental • Soil Advisory",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        item {
            SectionHeaderRow(title = strings.mandiRatesTitle)
        }

        items(mandiRates, key = { it.id }) { rate ->
            val trendColor = when (rate.trend) {
                "UP" -> SemanticSuccess
                "DOWN" -> SemanticError
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val trendIcon = when (rate.trend) {
                "UP" -> Icons.AutoMirrored.Filled.TrendingUp
                "DOWN" -> Icons.AutoMirrored.Filled.TrendingDown
                else -> Icons.AutoMirrored.Filled.TrendingFlat
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.HINDI) rate.cropHi else rate.cropEn,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${rate.mandiName}, ${rate.state}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Min ₹${rate.minPrice} • Max ₹${rate.maxPrice}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "₹${rate.modalPrice}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(trendIcon, contentDescription = rate.trend, tint = trendColor, modifier = Modifier.size(16.dp))
                            Text(rate.unit, style = MaterialTheme.typography.labelSmall, color = trendColor)
                        }
                    }
                }
            }
        }

        item {
            SectionHeaderRow(
                title = strings.agriServicesTitle,
                actionLabel = "+ ${strings.postListing}",
                onActionClick = { showCreate = true }
            )
        }

        items(filteredServices, key = { it.id }) { service ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusPill(text = service.serviceType.replace("_", " "))
                        Text("${service.city}, ${service.state}", style = MaterialTheme.typography.labelSmall)
                    }
                    Text(
                        text = if (language == AppLanguage.HINDI) service.titleHi else service.titleEn,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = service.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val posterUser = usersById[service.sellerId]
                    val isOwnPost = service.sellerId == currentUser.id
                    val contextTag = "Kisan: ${service.titleEn}"
                    PosterInfoBar(
                        posterName = service.sellerName,
                        posterUser = posterUser,
                        isOwnPost = isOwnPost,
                        locationText = IndianCities.formatCityWithDistrictAndState(service.city, service.state, language),
                        language = language,
                        onClick = { onInspectPoster(service.sellerId, service.sellerName, contextTag) }
                    )
                    Text(
                        text = service.priceLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ContactPosterButton(
                            isOwnPost = isOwnPost,
                            language = language,
                            modifier = Modifier.weight(1f),
                            onClick = { onInspectPoster(service.sellerId, service.sellerName, contextTag) }
                        )
                        if (!isOwnPost) {
                            FilledTonalButton(
                                onClick = { onMessageSeller(service.sellerId, service.sellerName, contextTag) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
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

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var serviceType by remember { mutableStateOf("EQUIPMENT_RENT") }
        var price by remember { mutableStateOf("") }
        var city by remember { mutableStateOf(currentUser.city) }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("${strings.postListing} • ${strings.farmerServices}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Service / Equipment Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("EQUIPMENT_RENT", "SEEDS_FERTILIZER", "ADVISORY").forEach { st ->
                            FilterChip(
                                selected = serviceType == st,
                                onClick = { serviceType = st },
                                label = { Text(st.substringBefore("_")) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Rate / Price (e.g. ₹800 / Hour)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StateDistrictCityField(selectedCity = city, onCitySelected = { city = it }, label = strings.cityLabel, language = language)
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Details") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateService(title, serviceType, price, city, desc)
                        showCreate = false
                    },
                    enabled = title.isNotBlank() && price.isNotBlank()
                ) { Text(strings.submit) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(strings.cancel) } }
        )
    }
}
