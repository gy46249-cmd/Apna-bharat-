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
import androidx.compose.ui.text.font.FontWeight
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
    reports: List<ReportEntity> = emptyList(),
    orders: List<MarketplaceOrderEntity> = emptyList(),
    referrals: List<ReferralRecordEntity> = emptyList(),
    affiliateLinks: List<AffiliateLinkEntity> = emptyList(),
    withdrawals: List<WithdrawalRequestEntity> = emptyList(),
    appSettings: Map<String, String> = emptyMap(),
    onBack: () -> Unit,
    onSetUserVerified: (Long, Boolean) -> Unit,
    onSetUserSuspended: (Long, Boolean) -> Unit,
    onUpdateMarketplaceStatus: (Long, String) -> Unit,
    onUpdatePropertyStatus: (Long, String) -> Unit = { _, _ -> },
    onUpdateJobStatus: (Long, String) -> Unit = { _, _ -> },
    onUpdateReelStatus: (Long, String) -> Unit,
    onUpdateNewsStatus: (Long, String) -> Unit = { _, _ -> },
    onResolveReport: (Long, String) -> Unit = { _, _ -> },
    onUpdateWithdrawalStatus: (Long, String) -> Unit = { _, _ -> },
    onUpdateSetting: (String, String) -> Unit = { _, _ -> },
    onUpdateMandiPrice: (Long, Int, String) -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Users", "Content", "Reports", "Growth", "Mandi", "Settings")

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
            PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 8.dp) {
                tabs.forEachIndexed { idx, label ->
                    val badgeCount = when (idx) {
                        3 -> reports.count { it.status == "OPEN" }
                        2 -> news.count { it.status == "PENDING" }
                        4 -> withdrawals.count { it.status == "REQUIRES_PROVIDER" }
                        else -> 0
                    }
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(if (badgeCount > 0) "$label ($badgeCount)" else label, maxLines = 1)
                        },
                        modifier = Modifier.testTag("admin_tab_${label.lowercase()}")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            SectionHeaderRow(title = if (language == AppLanguage.HINDI) "प्लेटफ़ॉर्म आंकड़े" else "Platform Analytics")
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
                                AdminKpiCard("Orders", "${orders.size}", Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard("Open Reports", "${reports.count { it.status == "OPEN" }}", Modifier.weight(1f))
                                AdminKpiCard("Pending News", "${news.count { it.status == "PENDING" }}", Modifier.weight(1f))
                                AdminKpiCard("Payout Reqs", "${withdrawals.size}", Modifier.weight(1f))
                            }
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Recharge draft logs: ${recharges.size} • Referrals: ${referrals.size} • Affiliate links: ${affiliateLinks.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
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
                                    UserAvatarBadge(name = u.fullName, isVerified = u.isVerified, isAdmin = u.isAdmin, sizeDp = 42, photoUri = u.profilePhotoUri)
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
                        item { SectionHeaderRow(title = "News Approval (${news.count { it.status == "PENDING" }} pending)") }
                        items(news, key = { "n_${it.id}" }) { article ->
                            AdminModRow(
                                title = article.titleEn,
                                subtitle = article.authorName,
                                status = article.status,
                                approveLabel = "Publish",
                                removeLabel = "Reject",
                                onApprove = { onUpdateNewsStatus(article.id, "PUBLISHED") },
                                onRemove = { onUpdateNewsStatus(article.id, "REJECTED") }
                            )
                        }

                        item { SectionHeaderRow(title = "Marketplace Moderation") }
                        items(marketplaceItems, key = { "m_${it.id}" }) { item ->
                            AdminModRow(
                                title = item.title,
                                subtitle = "₹${item.priceInr} • ${item.sellerName}",
                                status = item.status,
                                approveLabel = "Approve",
                                removeLabel = "Remove",
                                onApprove = { onUpdateMarketplaceStatus(item.id, "ACTIVE") },
                                onRemove = { onUpdateMarketplaceStatus(item.id, "REMOVED") }
                            )
                        }

                        item { SectionHeaderRow(title = "Property Moderation") }
                        items(properties, key = { "p_${it.id}" }) { prop ->
                            AdminModRow(
                                title = prop.title,
                                subtitle = "${prop.city} • ${prop.ownerName}",
                                status = prop.status,
                                approveLabel = "Approve",
                                removeLabel = "Remove",
                                onApprove = { onUpdatePropertyStatus(prop.id, "ACTIVE") },
                                onRemove = { onUpdatePropertyStatus(prop.id, "REMOVED") }
                            )
                        }

                        item { SectionHeaderRow(title = "Jobs Moderation") }
                        items(jobs, key = { "j_${it.id}" }) { job ->
                            AdminModRow(
                                title = job.title,
                                subtitle = "${job.companyOrService} • ${job.city}",
                                status = job.status,
                                approveLabel = "Approve",
                                removeLabel = "Remove",
                                onApprove = { onUpdateJobStatus(job.id, "ACTIVE") },
                                onRemove = { onUpdateJobStatus(job.id, "REMOVED") }
                            )
                        }

                        item { SectionHeaderRow(title = "Reels Moderation") }
                        items(reels, key = { "r_${it.id}" }) { reel ->
                            AdminModRow(
                                title = reel.titleEn,
                                subtitle = reel.creatorName,
                                status = reel.status,
                                approveLabel = "Restore",
                                removeLabel = "Hide",
                                onApprove = { onUpdateReelStatus(reel.id, "ACTIVE") },
                                onRemove = { onUpdateReelStatus(reel.id, "REMOVED") }
                            )
                        }
                    }

                    3 -> {
                        item { SectionHeaderRow(title = "User & Content Reports (${reports.size})") }
                        if (reports.isEmpty()) {
                            item {
                                Text(
                                    text = if (language == AppLanguage.HINDI) "अभी कोई रिपोर्ट नहीं है।" else "No reports submitted yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            items(reports, key = { it.id }) { report ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${report.targetType}: ${report.targetLabel}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            StatusPill(text = report.status)
                                        }
                                        Text(report.reason, style = MaterialTheme.typography.bodySmall)
                                        if (report.status == "OPEN") {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onResolveReport(report.id, "RESOLVED") },
                                                    modifier = Modifier.heightIn(min = 48.dp).testTag("admin_resolve_report_${report.id}")
                                                ) { Text("Resolve") }
                                                OutlinedButton(
                                                    onClick = { onResolveReport(report.id, "DISMISSED") },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) { Text("Dismiss") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        item { SectionHeaderRow(title = "Withdrawal Requests (${withdrawals.size})") }
                        if (withdrawals.isEmpty()) {
                            item { Text("No withdrawal requests yet.", style = MaterialTheme.typography.bodySmall) }
                        } else {
                            items(withdrawals, key = { "w_${it.id}" }) { w ->
                                Surface(shape = RoundedCornerShape(14.dp), tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${w.userName} • ₹${w.amountInr} (${w.payoutMethod})", style = MaterialTheme.typography.titleSmall)
                                            StatusPill(text = w.status)
                                        }
                                        Text(w.accountHint, style = MaterialTheme.typography.bodySmall)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { onUpdateWithdrawalStatus(w.id, "REVIEWED_NO_PROVIDER") },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) { Text("Mark Reviewed") }
                                            TextButton(
                                                onClick = { onUpdateWithdrawalStatus(w.id, "REJECTED") },
                                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) { Text("Reject") }
                                        }
                                    }
                                }
                            }
                        }

                        item { SectionHeaderRow(title = "Referrals (${referrals.size})") }
                        items(referrals, key = { "ref_${it.id}" }) { ref ->
                            Surface(shape = RoundedCornerShape(12.dp), tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${ref.referredName} (${ref.referralCode})", style = MaterialTheme.typography.bodyMedium)
                                    StatusPill(text = ref.status)
                                }
                            }
                        }

                        item { SectionHeaderRow(title = "Affiliate Links (${affiliateLinks.size})") }
                        items(affiliateLinks, key = { "aff_${it.id}" }) { link ->
                            Surface(shape = RoundedCornerShape(12.dp), tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(link.title, style = MaterialTheme.typography.bodyMedium)
                                        Text(link.targetUrl, style = MaterialTheme.typography.labelSmall)
                                    }
                                    StatusPill(text = "${link.clicksCount} clicks")
                                }
                            }
                        }
                    }

                    5 -> {
                        item { SectionHeaderRow(title = "Update Reference Mandi Bhav") }
                        item {
                            Text(
                                text = "Note: Changes here update local reference prices only. No external mandi API feed is connected.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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

                    6 -> {
                        item { SectionHeaderRow(title = "Platform Settings") }
                        item {
                            AdminSettingToggleRow(
                                title = "Maintenance Mode",
                                subtitle = "Flag platform maintenance state in local settings",
                                checked = appSettings["maintenance_mode"] == "true",
                                testTag = "admin_setting_maintenance",
                                onCheckedChange = { onUpdateSetting("maintenance_mode", it.toString()) }
                            )
                        }
                        item {
                            AdminSettingToggleRow(
                                title = "Auto-Publish News",
                                subtitle = "When off, user-submitted news requires admin approval",
                                checked = appSettings["news_auto_publish"] == "true",
                                testTag = "admin_setting_news_auto",
                                onCheckedChange = { onUpdateSetting("news_auto_publish", it.toString()) }
                            )
                        }
                        item {
                            AdminSettingToggleRow(
                                title = "Registration Open",
                                subtitle = "Allow new local member sign-ups",
                                checked = appSettings["registration_open"] != "false",
                                testTag = "admin_setting_registration",
                                onCheckedChange = { onUpdateSetting("registration_open", it.toString()) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminModRow(
    title: String,
    subtitle: String,
    status: String,
    approveLabel: String,
    removeLabel: String,
    onApprove: () -> Unit,
    onRemove: () -> Unit
) {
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
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                StatusPill(text = status)
            }
            Row {
                TextButton(onClick = onApprove, modifier = Modifier.heightIn(min = 48.dp)) { Text(approveLabel) }
                TextButton(
                    onClick = onRemove,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(removeLabel) }
            }
        }
    }
}

@Composable
private fun AdminSettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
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
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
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
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1)
        }
    }
}
