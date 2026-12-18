package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.AppLanguage
import com.example.data.local.UserEntity
import com.example.data.repository.NearbyPersonUi
import com.example.ui.components.EmptyModuleState
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalStrings
import java.util.Locale

@Composable
fun NearbyScreen(
    language: AppLanguage,
    nearbyPeople: List<NearbyPersonUi>,
    hasGpsCoords: Boolean,
    onRefreshLocation: () -> Unit,
    onInspectUser: (UserEntity) -> Unit,
    onMessagePerson: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var maxKmFilter by remember { mutableStateOf(3000) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
        if (granted) {
            onRefreshLocation()
        }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission && !hasGpsCoords) {
            onRefreshLocation()
        }
    }

    val filtered = remember(nearbyPeople, maxKmFilter) {
        nearbyPeople.filter { it.distanceKm <= maxKmFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Filled.MyLocation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.nearbyPeople, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (hasLocationPermission) {
                                    if (language == AppLanguage.HINDI) "लोकेशन सक्रिय • दूरी किलोमीटर में" else "Location active • Sorted by distance"
                                } else {
                                    strings.locationPermissionHint
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (hasLocationPermission) onRefreshLocation()
                            else permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        modifier = Modifier.testTag("nearby_gps_button")
                    ) {
                        Icon(Icons.Filled.NearMe, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.detectLocation)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(25 to "25 km", 250 to "250 km", 800 to "800 km", 3000 to "All India").forEach { (km, label) ->
                    FilterChip(
                        selected = maxKmFilter == km,
                        onClick = { maxKmFilter = km },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyModuleState(
                    icon = Icons.Filled.PeopleOutline,
                    title = if (language == AppLanguage.HINDI) "इस दायरे में कोई सदस्य नहीं" else "No members in this radius",
                    subtitle = if (language == AppLanguage.HINDI) "अधिक दूरी या 'All India' चुनें।" else "Expand the distance filter to discover people across India."
                )
            }
        } else {
            items(filtered, key = { it.user.id }) { item ->
                val user = item.user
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            UserAvatarBadge(name = user.fullName, isVerified = user.isVerified, isAdmin = user.isAdmin, sizeDp = 48)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                                    StatusPill(
                                        text = if (user.isPrivateProfile) strings.privateProfile else strings.publicProfile,
                                        containerColor = if (user.isPrivateProfile) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = if (user.isPrivateProfile) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", item.distanceKm)} km away • ${user.city}, ${user.state}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (user.isPrivateProfile) {
                            Text(
                                text = strings.privateLockedNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "${user.profession} — ${user.bio}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onInspectUser(user) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (language == AppLanguage.HINDI) "प्रोफ़ाइल" else "View Profile")
                            }
                            Button(
                                onClick = { onMessagePerson(user.id, user.fullName, "Nearby (${user.city})") },
                                modifier = Modifier.weight(1f)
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
}
