package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    users: List<UserEntity>,
    marketplaceItems: List<MarketplaceItemEntity>,
    properties: List<PropertyEntity>,
    jobs: List<JobServiceEntity>,
    reels: List<ReelEntity>,
    news: List<NewsArticleEntity>,
    mandiRates: List<MandiRateEntity>,
    recharges: List<RechargeHistoryEntity>,
    onBack: () -> Unit,
    onSetUserVerified: (Long, Boolean) -> Unit,
    onSetUserSuspended: (Long, Boolean) -> Unit,
    onUpdateMarketplaceStatus: (Long, String) -> Unit,
    onUpdateReelStatus: (Long, String) -> Unit,
    onUpdateMandiPrice: (Long, Int, String) -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { Text(strings.adminDashboard) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (!currentUser.isAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.error)
                    Text(
                        text = if (language == AppLanguage.HINDI) "केवल एडमिन के लिए सुरक्षित" else "Admin Role Required",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = if (language == AppLanguage.HINDI)
                            "एडमिन पैनल खोलने के लिए आपके खाते में एडमिन अधिकार होने चाहिए।"
                        else "Only verified Platform Admins can access moderation and user controls.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Overview") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Users") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Moderate") })
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Mandi") })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            SectionHeaderRow(title = if (language == AppLanguage.HINDI) "प्लेटफ़ॉर्म आंकड़े" else "Live Platform Analytics")
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard("Users", "${users.size}", Modifier.weight(1f))
                                AdminKpiCard("Listings", "${marketplaceItems.size + properties.size}", Modifier.weight(1f))
                                AdminKpiCard("Jobs", "${jobs.size}", Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard("Reels", "${reels.size}", Modifier.weight(1f))
                                AdminKpiCard("News", "${news.size}", Modifier.weight(1f))
                                AdminKpiCard("Recharges", "${recharges.size}", Modifier.weight(1f))
                            }
                        }
                    }

                    1 -> {
                        items(users, key = { it.id }) { u ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    UserAvatarBadge(name = u.fullName, isVerified = u.isVerified, isAdmin = u.isAdmin, sizeDp = 42)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.fullName, style = MaterialTheme.typography.titleSmall)
                                        Text("${u.city} • ${if (u.isSuspended) "SUSPENDED" else "ACTIVE"}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(
                                        onClick = { onSetUserVerified(u.id, !u.isVerified) },
                                        modifier = Modifier.testTag("admin_verify_${u.id}")
                                    ) {
                                        Icon(
                                            Icons.Filled.Verified,
                                            contentDescription = "Toggle verify",
                                            tint = if (u.isVerified) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    if (u.id != currentUser.id) {
                                        IconButton(
                                            onClick = { onSetUserSuspended(u.id, !u.isSuspended) },
                                            modifier = Modifier.testTag("admin_suspend_${u.id}")
                                        ) {
                                            Icon(
                                                Icons.Filled.Block,
                                                contentDescription = "Toggle suspend",
                                                tint = if (u.isSuspended) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        item { SectionHeaderRow(title = "Marketplace Moderation") }
                        items(marketplaceItems, key = { "m_${it.id}" }) { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.titleSmall)
                                        StatusPill(text = item.status)
                                    }
                                    Row {
                                        TextButton(onClick = { onUpdateMarketplaceStatus(item.id, "ACTIVE") }) { Text("Approve") }
                                        TextButton(
                                            onClick = { onUpdateMarketplaceStatus(item.id, "REMOVED") },
                                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                        ) { Text("Remove") }
                                    }
                                }
                            }
                        }
                        item { SectionHeaderRow(title = "Reels Moderation") }
                        items(reels, key = { "r_${it.id}" }) { reel ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(reel.titleEn, style = MaterialTheme.typography.titleSmall)
                                        StatusPill(text = reel.status)
                                    }
                                    TextButton(
                                        onClick = {
                                            val next = if (reel.status == "ACTIVE") "REMOVED" else "ACTIVE"
                                            onUpdateReelStatus(reel.id, next)
                                        }
                                    ) {
                                        Text(if (reel.status == "ACTIVE") "Hide" else "Restore")
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        item { SectionHeaderRow(title = "Update Live Mandi Bhav") }
                        items(mandiRates, key = { it.id }) { rate ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rate.cropEn, style = MaterialTheme.typography.titleSmall)
                                        Text("${rate.mandiName} • ₹${rate.modalPrice}/qtl", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilledTonalButton(onClick = { onUpdateMandiPrice(rate.id, rate.modalPrice + 50, "UP") }) {
                                            Text("+₹50")
                                        }
                                        OutlinedButton(onClick = { onUpdateMandiPrice(rate.id, (rate.modalPrice - 50).coerceAtLeast(500), "DOWN") }) {
                                            Text("-₹50")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}
