package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.UserEntity
import com.example.data.location.IndianCities
import com.example.ui.components.StateDistrictCityField
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalStrings

@Composable
fun ProfileScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    darkTheme: Boolean,
    hasExistingAdmin: Boolean,
    friendCount: Int = 0,
    followerCount: Int = 0,
    followingCount: Int = 0,
    onTogglePrivacy: (Boolean) -> Unit,
    onUpdateProfile: (String, String, String, String) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onClaimFirstRunAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    UserAvatarBadge(
                        name = currentUser.fullName,
                        isVerified = currentUser.isVerified,
                        isAdmin = currentUser.isAdmin,
                        sizeDp = 64
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(currentUser.fullName, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "${currentUser.profession} • ${IndianCities.formatCityWithDistrictAndState(currentUser.city, currentUser.state, language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                text = if (currentUser.isPrivateProfile) strings.privateProfile else strings.publicProfile,
                                containerColor = if (currentUser.isPrivateProfile) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = if (currentUser.isPrivateProfile) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            if (currentUser.isAdmin) {
                                StatusPill(
                                    text = strings.adminBadge,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else if (currentUser.isVerified) {
                                StatusPill(text = strings.verifiedBadge)
                            }
                        }
                    }
                }

                Text(
                    text = currentUser.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = currentUser.phoneOrEmail,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$friendCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(strings.friendsLabel, style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$followerCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(strings.followersLabel, style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$followingCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(strings.followingCountLabel, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (language == AppLanguage.HINDI) "प्रोफ़ाइल संपादित करें" else "Edit Profile", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = {
                            val shareText = if (language == AppLanguage.HINDI) {
                                "अपना भारत पर ${currentUser.fullName} (${currentUser.city}) से जुड़ें! #अपनाभारत"
                            } else {
                                "Connect with ${currentUser.fullName} (${currentUser.city}) on Apna Bharat! #ApnaBharat"
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching { context.startActivity(Intent.createChooser(intent, strings.shareAction)) }
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = strings.shareAction, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.shareAction, maxLines = 1)
                    }
                }
            }
        }

        // Public / Private Privacy Control & Settings
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.publicPrivateProfile, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (currentUser.isPrivateProfile)
                                (if (language == AppLanguage.HINDI) "प्राइवेट: संपर्क व विवरण छिपे हैं" else "Private: Phone & details hidden from strangers")
                            else
                                (if (language == AppLanguage.HINDI) "पब्लिक: सभी सदस्य आपका बायो देख सकते हैं" else "Public: Visible to community members"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = currentUser.isPrivateProfile,
                        onCheckedChange = onTogglePrivacy,
                        modifier = Modifier.testTag("profile_privacy_switch")
                    )
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall)
                    FilledTonalButton(onClick = onToggleLanguage) {
                        Text(language.label)
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.darkThemeLabel, style = MaterialTheme.typography.titleSmall)
                    Switch(checked = darkTheme, onCheckedChange = onToggleDarkTheme)
                }
            }
        }

        // Admin Access Card
        if (currentUser.isAdmin) {
            Button(
                onClick = onOpenAdminDashboard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_open_admin_button")
            ) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.adminDashboard)
            }
        } else if (!hasExistingAdmin) {
            OutlinedButton(
                onClick = onClaimFirstRunAdmin,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.claimAdminLabel)
            }
        }

        OutlinedButton(
            onClick = onSignOut,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("profile_signout_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(strings.signOut)
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(currentUser.fullName) }
        var city by remember { mutableStateOf(currentUser.city) }
        var profession by remember { mutableStateOf(currentUser.profession) }
        var bio by remember { mutableStateOf(currentUser.bio) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(if (language == AppLanguage.HINDI) "प्रोफ़ाइल अपडेट" else "Edit Profile") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.fullName) }, singleLine = true)
                    StateDistrictCityField(selectedCity = city, onCitySelected = { city = it }, label = strings.cityLabel, language = language)
                    OutlinedTextField(value = profession, onValueChange = { profession = it }, label = { Text(strings.professionLabel) }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, maxLines = 3)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(name, city, profession, bio)
                    showEditDialog = false
                }) { Text(strings.saveChanges) }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text(strings.cancel) } }
        )
    }
}

@Composable
fun InspectedProfileDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onStartChat: () -> Unit
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                UserAvatarBadge(name = user.fullName, isVerified = user.isVerified, isAdmin = user.isAdmin, sizeDp = 44)
                Column {
                    Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                    Text("${user.city}, ${user.state}", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(
                    text = if (user.isPrivateProfile) strings.privateProfile else strings.publicProfile
                )
                if (user.isPrivateProfile) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text(strings.privateLockedNotice, style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    Text("${strings.professionLabel}: ${user.profession}", style = MaterialTheme.typography.labelLarge)
                    Text(user.bio, style = MaterialTheme.typography.bodyMedium)
                    Text("Contact: ${user.phoneOrEmail}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        },
        confirmButton = {
            Button(onClick = onStartChat) {
                Text(strings.messageSeller)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
