package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Policy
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

private data class GovtSchemeInfo(
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val portal: String
)

private val govtAgriSchemes = listOf(
    GovtSchemeInfo(
        "PM-KISAN Samman Nidhi",
        "पीएम-किसान सम्मान निधि",
        "Income support for eligible landholding farmer families across India (verify eligibility on official portal).",
        "पात्र किसान परिवारों के लिए आय सहायता योजना (आधिकारिक पोर्टल पर पात्रता जांचें)।",
        "pmkisan.gov.in"
    ),
    GovtSchemeInfo(
        "PMFBY Crop Insurance",
        "पीएम फसल बीमा योजना",
        "Crop insurance coverage against natural calamities, pests, and diseases.",
        "प्राकृतिक आपदा, कीट व रोग से फसल सुरक्षा बीमा योजना।",
        "pmfby.gov.in"
    ),
    GovtSchemeInfo(
        "e-NAM National Agri Market",
        "ई-नाम राष्ट्रीय कृषि बाज़ार",
        "Pan-India electronic trading portal connecting APMC mandis for transparent crop pricing.",
        "पारदर्शी फसल बिक्री हेतु देशव्यापी इलेक्ट्रॉनिक मंडी पोर्टल।",
        "enam.gov.in"
    ),
    GovtSchemeInfo(
        "Soil Health Card Scheme",
        "मृदा स्वास्थ्य कार्ड योजना",
        "Soil nutrient status and balanced fertilizer recommendation reference for farms.",
        "मिट्टी की गुणवत्ता व संतुलित खाद सलाह के लिए आधिकारिक योजना।",
        "soilhealth.dac.gov.in"
    ),
    GovtSchemeInfo(
        "Kisan Credit Card (KCC)",
        "किसान क्रेडिट कार्ड (KCC)",
        "Short-term institutional crop credit access through public/cooperative banks.",
        "बैंकों के माध्यम से खेती के लिए अल्पकालिक ऋण सुविधा।",
        "myscheme.gov.in"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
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
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Services/Crops, 1 = Mandi, 2 = Schemes
    var serviceTypeFilter by remember { mutableStateOf("ALL") }

    val filteredServices = remember(services, locationFilter, serviceTypeFilter) {
        services.filter {
            IndianCities.matchesLocation(it.city, it.state, locationFilter) &&
                (serviceTypeFilter == "ALL" || it.serviceType == serviceTypeFilter)
        }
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
                    .height(148.dp)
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
                                "फसल खरीद-बिक्री • ट्रैक्टर किराया • बीज • योजनाएं"
                            else "Crop Listings • Tractor Rental • Seeds • Govt Schemes",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        item {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(if (language == AppLanguage.HINDI) "फसल व किराया" else "Crops & Tools") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(if (language == AppLanguage.HINDI) "मंडी व मौसम" else "Mandi & Weather") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(if (language == AppLanguage.HINDI) "योजनाएं" else "Schemes") }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    SectionHeaderRow(
                        title = strings.agriServicesTitle,
                        actionLabel = "+ ${strings.postListing}",
                        onActionClick = { showCreate = true }
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val chips = listOf(
                            "ALL" to if (language == AppLanguage.HINDI) "सभी" else "All",
                            "CROP_SELL" to if (language == AppLanguage.HINDI) "फसल बिक्री" else "Crops",
                            "TRACTOR_RENT" to if (language == AppLanguage.HINDI) "ट्रैक्टर किराया" else "Tractors",
                            "EQUIPMENT_RENT" to if (language == AppLanguage.HINDI) "कृषि यंत्र" else "Equipment",
                            "SEEDS_FERTILIZER" to if (language == AppLanguage.HINDI) "बीज व खाद" else "Seeds/Fertilizer",
                            "ADVISORY" to if (language == AppLanguage.HINDI) "सलाह" else "Advisory"
                        )
                        items(chips) { (key, label) ->
                            FilterChip(
                                selected = serviceTypeFilter == key,
                                onClick = { serviceTypeFilter = key },
                                label = { Text(label) }
                            )
                        }
                    }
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

            1 -> {
                // Honest Weather Integration Notice (never fabricate live weather!)
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Column {
                                Text(
                                    text = if (language == AppLanguage.HINDI)
                                        "मौसम पूर्वानुमान — बाहरी API आवश्यक"
                                    else "Weather Section — External Provider Required",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (language == AppLanguage.HINDI)
                                        "कोई नकली तापमान या बारिश का डेटा नहीं दिखाया जाता। लाइव मौसम के लिए Open-Meteo या IMD प्रदाता जोड़ें।"
                                    else "No simulated weather is shown. Connect a live weather API (e.g., IMD / Open-Meteo) for real forecasts.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Honest Mandi Reference Notice
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(
                                text = if (language == AppLanguage.HINDI)
                                    "ये केवल संदर्भ / एडमिन द्वारा दर्ज मंडी भाव हैं — लाइव API भाव नहीं।"
                                else "Reference / admin-entered mandi rates only (not live Agmarknet/e-NAM API feed).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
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
                                    text = "Min ₹${rate.minPrice} • Max ₹${rate.maxPrice} (Ref.)",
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
            }

            2 -> {
                item {
                    SectionHeaderRow(
                        title = if (language == AppLanguage.HINDI) "सरकारी किसान योजनाएं (जानकारी)" else "Government Schemes Reference"
                    )
                }
                items(govtAgriSchemes, key = { it.portal }) { scheme ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Policy, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = if (language == AppLanguage.HINDI) scheme.titleHi else scheme.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (language == AppLanguage.HINDI) scheme.summaryHi else scheme.summaryEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StatusPill(text = scheme.portal)
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var serviceType by remember { mutableStateOf("CROP_SELL") }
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
                        label = { Text("Crop / Tractor / Service Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("CROP_SELL", "TRACTOR_RENT", "EQUIPMENT_RENT", "SEEDS_FERTILIZER", "ADVISORY")) { st ->
                            FilterChip(
                                selected = serviceType == st,
                                onClick = { serviceType = st },
                                label = { Text(st.replace("_", " ")) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Rate / Price (e.g. ₹2,500/Qtl or ₹800/Hr)") },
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
