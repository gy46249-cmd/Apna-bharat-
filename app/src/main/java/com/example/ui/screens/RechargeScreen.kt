package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.RechargeHistoryEntity
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalStrings

private enum class RechargeServiceType(val labelEn: String, val labelHi: String) {
    MOBILE("Mobile", "मोबाइल"),
    DTH("DTH", "डीटीएच"),
    ELECTRICITY("Electricity", "बिजली बिल"),
    FASTAG("FASTag", "फास्टैग")
}

private data class TelecomPlan(
    val id: String,
    val category: String,
    val priceInr: Int,
    val validity: String,
    val data: String,
    val perks: String
)

private val referencePlans = listOf(
    TelecomPlan("p1", "Unlimited 5G", 299, "28 Days", "1.5 GB/day", "Reference plan • Calls + 100 SMS/day"),
    TelecomPlan("p2", "Unlimited 5G", 349, "28 Days", "2 GB/day + 5G", "Reference plan • Unlimited 5G + Calls"),
    TelecomPlan("p3", "Popular", 666, "70 Days", "1.5 GB/day", "Reference plan • Unlimited Voice"),
    TelecomPlan("p4", "Popular", 859, "84 Days", "2 GB/day + 5G", "Reference plan • 84 Days Validity"),
    TelecomPlan("p5", "Annual", 2999, "365 Days", "2.5 GB/day", "Reference plan • Full Year Validity")
)

@Composable
fun RechargeScreen(
    language: AppLanguage,
    history: List<RechargeHistoryEntity>,
    onPerformRecharge: (String, String, String, String, Int, String, Boolean) -> Unit
) {
    val strings = LocalStrings.current
    var serviceType by remember { mutableStateOf(RechargeServiceType.MOBILE) }
    var accountInput by remember { mutableStateOf("") }
    var customAmountText by remember { mutableStateOf("299") }
    var selectedOperator by remember { mutableStateOf("Jio") }
    var selectedCircle by remember { mutableStateOf("Delhi NCR") }
    var isPostpaid by remember { mutableStateOf(false) }
    var selectedPlan by remember { mutableStateOf(referencePlans[1]) }
    var showProviderNotice by remember { mutableStateOf(false) }

    val operators = when (serviceType) {
        RechargeServiceType.MOBILE -> listOf("Jio", "Airtel", "Vi", "BSNL")
        RechargeServiceType.DTH -> listOf("Tata Play", "Airtel DTH", "Dish TV", "Sun Direct")
        RechargeServiceType.ELECTRICITY -> listOf("MPPKVVCL", "UPPCL", "BESCOM", "Tata Power", "MSEDCL")
        RechargeServiceType.FASTAG -> listOf("ICICI FASTag", "SBI FASTag", "HDFC FASTag", "Axis FASTag")
    }
    LaunchedEffect(serviceType) {
        selectedOperator = operators.first()
        accountInput = ""
    }

    val circles = listOf("Delhi NCR", "UP East", "MP & CG", "Maharashtra", "Rajasthan", "Karnataka", "Bihar & Jharkhand")
    val isInputValid = when (serviceType) {
        RechargeServiceType.MOBILE -> accountInput.filter { it.isDigit() }.length == 10
        RechargeServiceType.DTH -> accountInput.trim().length >= 8
        RechargeServiceType.ELECTRICITY -> accountInput.trim().length >= 6
        RechargeServiceType.FASTAG -> accountInput.trim().length >= 6
    }

    val effectiveAmount = when (serviceType) {
        RechargeServiceType.MOBILE -> selectedPlan.priceInr
        else -> customAmountText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeaderRow(title = strings.mobileRecharge)
        }

        // Honest Zero-Cost Provider Notice Banner (No fake transactions!)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recharge_provider_notice")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (language == AppLanguage.HINDI)
                                "अधिकृत प्रदाता कनेक्ट नहीं है (भुगतान निष्क्रिय)"
                            else "External Payment Provider Required (Unavailable)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI)
                                "लाइव रिचार्ज, DTH, बिजली बिल व FASTag के लिए अधिकृत BBPS/UPI प्रदाता का एकीकरण आवश्यक है। कोई पैसा नहीं काटा जाता और कोई नकली सफल लेनदेन नहीं दिखाया जाता।"
                            else "Live Mobile, DTH, Electricity & FASTag payments require an authorized BBPS/payment aggregator API. No money is charged and no fake transaction is simulated.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // Service Category Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RechargeServiceType.entries) { type ->
                    FilterChip(
                        selected = serviceType == type,
                        onClick = { serviceType = type },
                        leadingIcon = {
                            Icon(
                                imageVector = when (type) {
                                    RechargeServiceType.MOBILE -> Icons.Filled.PhoneAndroid
                                    RechargeServiceType.DTH -> Icons.Filled.Tv
                                    RechargeServiceType.ELECTRICITY -> Icons.Filled.ElectricBolt
                                    RechargeServiceType.FASTAG -> Icons.Filled.DirectionsCar
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(if (language == AppLanguage.HINDI) type.labelHi else type.labelEn) },
                        modifier = Modifier.testTag("recharge_type_${type.name.lowercase()}")
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (serviceType == RechargeServiceType.MOBILE) {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = !isPostpaid,
                                onClick = { isPostpaid = false },
                                shape = SegmentedButtonDefaults.itemShape(0, 2)
                            ) { Text("Prepaid") }
                            SegmentedButton(
                                selected = isPostpaid,
                                onClick = { isPostpaid = true },
                                shape = SegmentedButtonDefaults.itemShape(1, 2)
                            ) { Text("Postpaid") }
                        }
                    }

                    val inputLabel = when (serviceType) {
                        RechargeServiceType.MOBILE -> if (language == AppLanguage.HINDI) "10 अंकों का मोबाइल नंबर" else "10-Digit Mobile Number"
                        RechargeServiceType.DTH -> if (language == AppLanguage.HINDI) "DTH सब्सक्राइबर ID" else "DTH Subscriber / Customer ID"
                        RechargeServiceType.ELECTRICITY -> if (language == AppLanguage.HINDI) "बिजली उपभोक्ता संख्या (IVRS/CA)" else "Consumer Number (CA / IVRS)"
                        RechargeServiceType.FASTAG -> if (language == AppLanguage.HINDI) "वाहन नंबर (जैसे MH12AB1234)" else "Vehicle Number (e.g. MH12AB1234)"
                    }

                    OutlinedTextField(
                        value = accountInput,
                        onValueChange = { input ->
                            accountInput = if (serviceType == RechargeServiceType.MOBILE) {
                                input.filter { it.isDigit() }.take(10)
                            } else {
                                input.uppercase().take(18)
                            }
                        },
                        label = { Text(inputLabel) },
                        prefix = if (serviceType == RechargeServiceType.MOBILE) ({ Text("+91 ") }) else null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (serviceType == RechargeServiceType.MOBILE) KeyboardType.Number else KeyboardType.Text
                        ),
                        singleLine = true,
                        isError = accountInput.isNotEmpty() && !isInputValid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recharge_number_input")
                    )

                    Text(
                        text = if (language == AppLanguage.HINDI) "ऑपरेटर / प्रदाता" else "Select Operator / Biller",
                        style = MaterialTheme.typography.labelLarge
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(operators) { op ->
                            FilterChip(
                                selected = selectedOperator == op,
                                onClick = { selectedOperator = op },
                                label = { Text(op, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("recharge_op_$op")
                            )
                        }
                    }

                    if (serviceType == RechargeServiceType.MOBILE) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(circles) { circle ->
                                AssistChip(
                                    onClick = { selectedCircle = circle },
                                    label = { Text(circle) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = if (selectedCircle == circle) MaterialTheme.colorScheme.secondaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = customAmountText,
                            onValueChange = { customAmountText = it.filter { c -> c.isDigit() }.take(6) },
                            label = { Text(if (language == AppLanguage.HINDI) "अनुमानित राशि (₹)" else "Amount (₹ INR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        if (serviceType == RechargeServiceType.MOBILE) {
            item {
                Text(
                    text = if (language == AppLanguage.HINDI)
                        "संदर्भ प्लान (लाइव ऑपरेटर दरें नहीं)"
                    else "Reference Plans (Not Live Operator API)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(referencePlans, key = { it.id }) { plan ->
                val isSelected = selectedPlan.id == plan.id
                Surface(
                    onClick = { selectedPlan = plan },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    tonalElevation = if (isSelected) 4.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("recharge_plan_${plan.priceInr}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "₹${plan.priceInr}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                StatusPill(text = plan.category)
                            }
                            Text(text = "${plan.data} • ${plan.validity}", style = MaterialTheme.typography.titleSmall)
                            Text(text = plan.perks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        RadioButton(selected = isSelected, onClick = { selectedPlan = plan })
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val label = if (serviceType == RechargeServiceType.MOBILE) {
                        "${serviceType.labelEn}: ${selectedPlan.category} (${selectedPlan.data})"
                    } else {
                        "${serviceType.labelEn}: $selectedOperator"
                    }
                    val validity = if (serviceType == RechargeServiceType.MOBILE) selectedPlan.validity else "Bill/Top-up"
                    onPerformRecharge(
                        accountInput.trim(),
                        selectedOperator,
                        if (serviceType == RechargeServiceType.MOBILE) selectedCircle else serviceType.labelEn,
                        label,
                        effectiveAmount,
                        validity,
                        isPostpaid
                    )
                    showProviderNotice = true
                },
                enabled = isInputValid && effectiveAmount > 0,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("recharge_pay_button")
            ) {
                Icon(Icons.Filled.PendingActions, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (language == AppLanguage.HINDI)
                        "अनुरोध सहेजें (प्रदाता आवश्यक) • ₹$effectiveAmount"
                    else "Save Request (Provider Required) • ₹$effectiveAmount"
                )
            }
        }

        if (history.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    title = if (language == AppLanguage.HINDI) "सहेजे गए अनुरोध" else "Saved Requests (Unprocessed)"
                )
            }
            items(history.take(10), key = { it.id }) { rec ->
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.HourglassEmpty,
                                contentDescription = "Provider required",
                                tint = MaterialTheme.colorScheme.error
                            )
                            Column {
                                Text("${rec.mobileNumber} • ${rec.operator}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${rec.planName} • ${rec.validity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                StatusPill(
                                    text = if (rec.status == "SUCCESS") "LEGACY RECORD" else "PROVIDER REQUIRED",
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                        Text("₹${rec.amountInr}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    if (showProviderNotice) {
        AlertDialog(
            onDismissRequest = { showProviderNotice = false },
            icon = {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    if (language == AppLanguage.HINDI) "लेनदेन निष्पादित नहीं हुआ"
                    else "Transaction Not Executed"
                )
            },
            text = {
                Text(
                    if (language == AppLanguage.HINDI)
                        "यह अनुरोध केवल लोकल रिकॉर्ड के रूप में सहेजा गया है। लाइव मोबाइल/DTH/बिजली/FASTag भुगतान अधिकृत प्रदाता (BBPS/UPI) जोड़ने के बाद ही उपलब्ध होगा।"
                    else "Your draft request was saved locally as PROVIDER_REQUIRED. No payment was processed and no recharge occurred until an authorized provider is connected."
                )
            },
            confirmButton = {
                Button(onClick = { showProviderNotice = false }) { Text("OK") }
            }
        )
    }
}
