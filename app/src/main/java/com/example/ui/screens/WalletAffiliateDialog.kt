package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.*
import com.example.ui.components.StatusPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletAffiliateDialog(
    currentUser: UserEntity,
    language: AppLanguage,
    referrals: List<ReferralRecordEntity>,
    affiliateLinks: List<AffiliateLinkEntity>,
    withdrawals: List<WithdrawalRequestEntity>,
    onRecordReferral: (String, String) -> Unit,
    onAddAffiliateLink: (String, String, String) -> Unit,
    onTrackAffiliateClick: (Long) -> Unit,
    onSubmitWithdrawal: (Int, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val referralCode = remember(currentUser.id) { "APNA-${currentUser.id + 1000}" }
    var activeTab by remember { mutableIntStateOf(0) }
    var referredName by remember { mutableStateOf("") }
    var linkTitle by remember { mutableStateOf("") }
    var linkUrl by remember { mutableStateOf("") }
    var withdrawAmount by remember { mutableStateOf("") }
    var payoutMethod by remember { mutableStateOf("UPI") }
    var accountHint by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (language == AppLanguage.HINDI) "वॉलेट, रेफरल व एफिलिएट" else "Wallet, Referrals & Affiliate",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("wallet_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                // Honest ₹0.00 Wallet Balance Card (Zero-Cost Policy: no fake money!)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (language == AppLanguage.HINDI) "वास्तविक वॉलेट बैलेंस" else "Verified Wallet Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StatusPill(
                                text = "PROVIDER REQUIRED",
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Text(
                            text = "₹0.00",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("wallet_balance_value")
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI)
                                "कोई पेमेंट/पेआउट गेटवे जुड़ा नहीं है। कोई काल्पनिक बैलेंस या नकली निकासी नहीं दिखाई जाती।"
                            else "No payment or payout gateway is connected. Real payouts require an authorized banking/UPI provider. Records below are local logs only.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                PrimaryTabRow(selectedTabIndex = activeTab) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text(if (language == AppLanguage.HINDI) "रेफरल" else "Referrals") }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = { Text(if (language == AppLanguage.HINDI) "एफिलिएट" else "Affiliate") }
                    )
                    Tab(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        text = { Text(if (language == AppLanguage.HINDI) "निकासी" else "Withdraw") }
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeTab) {
                        0 -> {
                            item {
                                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = if (language == AppLanguage.HINDI) "आपका रेफरल कोड: $referralCode" else "Your Referral Code: $referralCode",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Button(
                                            onClick = {
                                                val text = if (language == AppLanguage.HINDI)
                                                    "अपना भारत ऐप से जुड़ें! मेरा रेफरल कोड: $referralCode"
                                                else "Join Apna Bharat! Use my referral code: $referralCode"
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, text)
                                                }
                                                runCatching { context.startActivity(Intent.createChooser(intent, "Share")) }
                                            },
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(if (language == AppLanguage.HINDI) "कोड साझा करें" else "Share Referral Code")
                                        }
                                        HorizontalDivider()
                                        OutlinedTextField(
                                            value = referredName,
                                            onValueChange = { referredName = it },
                                            label = { Text(if (language == AppLanguage.HINDI) "आमंत्रित व्यक्ति का नाम" else "Log Invited Friend Name") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        FilledTonalButton(
                                            onClick = {
                                                if (referredName.isNotBlank()) {
                                                    onRecordReferral(referralCode, referredName)
                                                    referredName = ""
                                                }
                                            },
                                            enabled = referredName.isNotBlank(),
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("referral_log_button")
                                        ) {
                                            Text(if (language == AppLanguage.HINDI) "रेफरल रिकॉर्ड करें" else "Save Referral Record")
                                        }
                                    }
                                }
                            }
                            items(referrals, key = { it.id }) { ref ->
                                Surface(shape = RoundedCornerShape(14.dp), tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(ref.referredName, style = MaterialTheme.typography.titleSmall)
                                            Text(ref.referralCode, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        StatusPill(text = ref.status)
                                    }
                                }
                            }
                        }

                        1 -> {
                            item {
                                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = if (language == AppLanguage.HINDI) "नया एफिलिएट लिंक जोड़ें" else "Create Tracking Link",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        OutlinedTextField(
                                            value = linkTitle,
                                            onValueChange = { linkTitle = it },
                                            label = { Text(if (language == AppLanguage.HINDI) "शीर्षक" else "Campaign / Product Title") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = linkUrl,
                                            onValueChange = { linkUrl = it },
                                            label = { Text(if (language == AppLanguage.HINDI) "लिंक URL" else "Target URL (https://...)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Button(
                                            onClick = {
                                                if (linkTitle.isNotBlank() && linkUrl.isNotBlank()) {
                                                    onAddAffiliateLink(linkTitle, linkUrl, referralCode)
                                                    linkTitle = ""
                                                    linkUrl = ""
                                                }
                                            },
                                            enabled = linkTitle.isNotBlank() && linkUrl.isNotBlank(),
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("affiliate_add_button")
                                        ) {
                                            Text(if (language == AppLanguage.HINDI) "लिंक सहेजें" else "Save Affiliate Link")
                                        }
                                    }
                                }
                            }
                            items(affiliateLinks, key = { it.id }) { link ->
                                Surface(shape = RoundedCornerShape(14.dp), tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(link.title, style = MaterialTheme.typography.titleSmall)
                                                Text(link.targetUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            StatusPill(text = "${link.clicksCount} clicks")
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FilledTonalButton(
                                                onClick = { onTrackAffiliateClick(link.id) },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Icon(Icons.Filled.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (language == AppLanguage.HINDI) "क्लिक लॉग करें" else "Log Click")
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, "${link.title}: ${link.targetUrl} (ref: ${link.tagCode})")
                                                    }
                                                    runCatching { context.startActivity(Intent.createChooser(intent, "Share")) }
                                                },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                        Text(
                                            text = if (language == AppLanguage.HINDI)
                                                "बैंक/UPI भुगतान प्रदाता जुड़ा नहीं है। अनुरोध केवल 'REQUIRES_PROVIDER' स्थिति में सहेजा जाएगा।"
                                            else "No payout provider connected. Requests are logged locally with status REQUIRES_PROVIDER — no money is transferred.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                            item {
                                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = withdrawAmount,
                                            onValueChange = { withdrawAmount = it.filter { ch -> ch.isDigit() } },
                                            label = { Text(if (language == AppLanguage.HINDI) "राशि (₹)" else "Requested Amount (₹)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf("UPI", "BANK").forEach { m ->
                                                FilterChip(
                                                    selected = payoutMethod == m,
                                                    onClick = { payoutMethod = m },
                                                    label = { Text(m) }
                                                )
                                            }
                                        }
                                        OutlinedTextField(
                                            value = accountHint,
                                            onValueChange = { accountHint = it },
                                            label = { Text(if (payoutMethod == "UPI") "UPI Handle (hint only)" else "Bank A/C (last 4 digits only)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Button(
                                            onClick = {
                                                val amt = withdrawAmount.toIntOrNull() ?: 0
                                                if (amt > 0 && accountHint.isNotBlank()) {
                                                    onSubmitWithdrawal(amt, payoutMethod, accountHint)
                                                    withdrawAmount = ""
                                                    accountHint = ""
                                                }
                                            },
                                            enabled = (withdrawAmount.toIntOrNull() ?: 0) > 0 && accountHint.isNotBlank(),
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("withdrawal_submit_button")
                                        ) {
                                            Text(if (language == AppLanguage.HINDI) "अनुरोध सहेजें (Provider Required)" else "Log Request (Provider Required)")
                                        }
                                    }
                                }
                            }
                            items(withdrawals, key = { it.id }) { req ->
                                Surface(shape = RoundedCornerShape(14.dp), tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("₹${req.amountInr} • ${req.payoutMethod}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            StatusPill(
                                                text = req.status,
                                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                        Text(req.accountHint, style = MaterialTheme.typography.bodySmall)
                                        Text(req.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
