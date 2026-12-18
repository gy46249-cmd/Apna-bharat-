package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppLanguage
import com.example.data.local.MatrimonyInterestEntity
import com.example.data.local.MatrimonyProfileEntity
import com.example.data.local.UserEntity
import com.example.ui.components.CityDropdownField
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalStrings

@Composable
fun MatrimonyScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    selectedCity: String,
    profiles: List<MatrimonyProfileEntity>,
    sentInterests: List<MatrimonyInterestEntity>,
    onSendInterest: (MatrimonyProfileEntity) -> Unit,
    onCreateProfile: (String, String, Int, String, String, String, String, String, String) -> Unit,
    onMessageFamily: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    var genderFilter by remember { mutableStateOf("ALL") }
    var showCreate by remember { mutableStateOf(false) }
    val sentIds = remember(sentInterests) { sentInterests.map { it.profileId }.toSet() }

    val filtered = remember(profiles, genderFilter, selectedCity) {
        profiles.filter { p ->
            val gOk = genderFilter == "ALL" || p.gender == genderFilter
            val cOk = selectedCity == "All India" || p.city.equals(selectedCity, ignoreCase = true)
            gOk && cOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_matrimony_banner),
                    contentDescription = "Apna Bharat Matrimony banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0x11000000), Color(0xCC5A0B2D))))
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text(
                            text = strings.matrimony,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI)
                                "सत्यापित भारतीय परिवार व शुभ विवाह रिश्ते"
                            else "Verified Indian Families & Trusted Matches",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        item {
            SectionHeaderRow(
                title = if (language == AppLanguage.HINDI) "पसंद चुनें" else "Browse Matches",
                actionLabel = "+ ${strings.postListing}",
                onActionClick = { showCreate = true }
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All", "BRIDE" to "Bride / वधू", "GROOM" to "Groom / वर").forEach { (key, label) ->
                    FilterChip(selected = genderFilter == key, onClick = { genderFilter = key }, label = { Text(label) })
                }
            }
        }

        items(filtered, key = { it.id }) { profile ->
            val sent = profile.id in sentIds
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatarBadge(name = profile.fullName, isVerified = profile.isVerified, sizeDp = 50)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(profile.fullName, style = MaterialTheme.typography.titleMedium)
                                if (profile.isVerified) {
                                    Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = "${profile.age} yrs • ${profile.height} • ${profile.city}, ${profile.state}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${profile.education} • ${profile.occupation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(text = profile.gender)
                    }

                    Text(
                        text = profile.community,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = if (language == AppLanguage.HINDI) profile.aboutHi else profile.aboutEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onSendInterest(profile) },
                            enabled = !sent && profile.userId != currentUser.id,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (sent) strings.interestSent else strings.expressInterest)
                        }
                        if (profile.userId != currentUser.id) {
                            OutlinedButton(
                                onClick = { onMessageFamily(profile.userId, profile.fullName, "Matrimony: ${profile.fullName}") }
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

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var gender by remember { mutableStateOf("BRIDE") }
        var ageText by remember { mutableStateOf("26") }
        var height by remember { mutableStateOf("5'5\"") }
        var education by remember { mutableStateOf("") }
        var occupation by remember { mutableStateOf("") }
        var city by remember { mutableStateOf(currentUser.city) }
        var community by remember { mutableStateOf("") }
        var about by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("${strings.postListing} • ${strings.matrimony}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("BRIDE", "GROOM").forEach { g ->
                            FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter { c -> c.isDigit() } },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = education, onValueChange = { education = it }, label = { Text("Education") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = occupation, onValueChange = { occupation = it }, label = { Text("Occupation") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    CityDropdownField(selectedCity = city, onCitySelected = { city = it }, label = strings.cityLabel)
                    OutlinedTextField(value = community, onValueChange = { community = it }, label = { Text("Community / Language") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = about, onValueChange = { about = it }, label = { Text("About & Family") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateProfile(name, gender, ageText.toIntOrNull() ?: 26, height, education, occupation, city, community, about)
                        showCreate = false
                    },
                    enabled = name.isNotBlank() && education.isNotBlank()
                ) { Text(strings.submit) }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(strings.cancel) } }
        )
    }
}
