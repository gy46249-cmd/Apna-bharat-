package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneAndroid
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
import com.example.ui.theme.SemanticSuccess

private data class TelecomPlan(
    val id: String,
    val category: String,
    val priceInr: Int,
    val validity: String,
    val data: String,
    val perks: String
)

private val indianPlans = listOf(
    TelecomPlan("p1", "Unlimited 5G", 299, "28 Days", "1.5 GB/day", "Unlimited Calls + 100 SMS/day"),
    TelecomPlan("p2", "Unlimited 5G", 349, "28 Days", "2 GB/day + True 5G", "Unlimited 5G Data + Calls"),
    TelecomPlan("p3", "Popular", 666, "70 Days", "1.5 GB/day", "Unlimited Voice + Free Roaming"),
    TelecomPlan("p4", "Popular", 859, "84 Days", "2 GB/day + True 5G", "84 Days Unlimited Calls & 5G"),
    TelecomPlan("p5", "Cricket Pack", 195, "90 Days", "15 GB Total", "Live Cricket Streaming Pass"),
    TelecomPlan("p6", "Data Add-on", 49, "1 Day", "Unlimited (20 GB FUP)", "High-speed Data Booster"),
    TelecomPlan("p7", "Annual Value", 2999, "365 Days", "2.5 GB/day", "1 Year Full Validity + OTT Bundle")
)

@Composable
fun RechargeScreen(
    language: AppLanguage,
    history: List<RechargeHistoryEntity>,
    onPerformRecharge: (String, String, String, String, Int, String, Boolean) -> Unit
) {
    val strings = LocalStrings.current
    val operators = listOf("Jio", "Airtel", "Vi", "BSNL")
    val circles = listOf("Delhi NCR", "UP East", "Maharashtra", "Rajasthan", "Karnataka", "Bihar & Jharkhand")
    val planCategories = listOf("All", "Unlimited 5G", "Popular", "Cricket Pack", "Data Add-on", "Annual Value")

    var mobileNumber by remember { mutableStateOf("") }
    var selectedOperator by remember { mutableStateOf("Jio") }
    var selectedCircle by remember { mutableStateOf("Delhi NCR") }
    var isPostpaid by remember { mutableStateOf(false) }
    var selectedPlanCat by remember { mutableStateOf("All") }
    var selectedPlan by remember { mutableStateOf(indianPlans[1]) }
    var latestReceipt by remember { mutableStateOf<TelecomPlan?>(null) }

    val filteredPlans = remember(selectedPlanCat) {
        if (selectedPlanCat == "All") indianPlans else indianPlans.filter { it.category == selectedPlanCat }
    }
    val validNumber = mobileNumber.length == 10

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeaderRow(title = strings.mobileRecharge)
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

                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(10)
                            mobileNumber = digits
                        },
                        label = { Text(if (language == AppLanguage.HINDI) "10 अंकों का मोबाइल नंबर" else "10-Digit Indian Mobile Number") },
                        prefix = { Text("+91 ") },
                        leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = mobileNumber.isNotEmpty() && !validNumber,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recharge_number_input")
                    )

                    Text(
                        text = if (language == AppLanguage.HINDI) "टेलीकॉम ऑपरेटर" else "Select Operator",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        operators.forEach { op ->
                            FilterChip(
                                selected = selectedOperator == op,
                                onClick = { selectedOperator = op },
                                label = { Text(op, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("recharge_op_$op")
                            )
                        }
                    }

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
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(planCategories) { cat ->
                    FilterChip(
                        selected = selectedPlanCat == cat,
                        onClick = { selectedPlanCat = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        items(filteredPlans, key = { it.id }) { plan ->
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
                        Text(
                            text = "${plan.data} • Validity: ${plan.validity}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = plan.perks,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RadioButton(selected = isSelected, onClick = { selectedPlan = plan })
                }
            }
        }

        item {
            Button(
                onClick = {
                    onPerformRecharge(
                        mobileNumber,
                        selectedOperator,
                        selectedCircle,
                        "${selectedPlan.category} (${selectedPlan.data})",
                        selectedPlan.priceInr,
                        selectedPlan.validity,
                        isPostpaid
                    )
                    latestReceipt = selectedPlan
                },
                enabled = validNumber,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("recharge_pay_button")
            ) {
                Icon(Icons.Filled.Bolt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("${strings.rechargeNow} • ₹${selectedPlan.priceInr}")
            }
        }

        if (history.isNotEmpty()) {
            item {
                SectionHeaderRow(title = if (language == AppLanguage.HINDI) "पिछले रिचार्ज" else "Recent Recharges")
            }
            items(history.take(8), key = { it.id }) { rec ->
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Success", tint = SemanticSuccess)
                            Column {
                                Text("+91 ${rec.mobileNumber} • ${rec.operator}", style = MaterialTheme.typography.titleSmall)
                                Text("${rec.planName} • ${rec.validity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("₹${rec.amountInr}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    latestReceipt?.let { plan ->
        AlertDialog(
            onDismissRequest = { latestReceipt = null },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SemanticSuccess, modifier = Modifier.size(36.dp)) },
            title = { Text(strings.rechargeSuccess) },
            text = {
                Text("+91 $mobileNumber ($selectedOperator • $selectedCircle)\nPlan: ₹${plan.priceInr} • ${plan.data} (${plan.validity})")
            },
            confirmButton = {
                Button(onClick = { latestReceipt = null }) { Text("Done") }
            }
        )
    }
}
