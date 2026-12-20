package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage

@Composable
fun ReportContentDialog(
    targetLabel: String,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val reasons = if (language == AppLanguage.HINDI) {
        listOf("स्पैम / धोखाधड़ी", "अनुचित सामग्री", "गलत जानकारी", "उत्पीड़न / दुर्व्यवहार", "अन्य शिकायत")
    } else {
        listOf("Spam / Fraud", "Inappropriate Content", "Misleading Info", "Harassment / Abuse", "Other Complaint")
    }
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var extraNote by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
        title = {
            Text(if (language == AppLanguage.HINDI) "रिपोर्ट / शिकायत दर्ज करें" else "Report / Submit Complaint")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = targetLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                reasons.forEach { reason ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason },
                            label = { Text(reason) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                OutlinedTextField(
                    value = extraNote,
                    onValueChange = { extraNote = it },
                    label = { Text(if (language == AppLanguage.HINDI) "अतिरिक्त विवरण (वैकल्पिक)" else "Details (optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val combined = if (extraNote.isBlank()) selectedReason else "$selectedReason: ${extraNote.trim()}"
                    onSubmit(combined)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("report_submit_button")
            ) {
                Text(if (language == AppLanguage.HINDI) "रिपोर्ट भेजें" else "Submit Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (language == AppLanguage.HINDI) "रद्द करें" else "Cancel")
            }
        }
    )
}
