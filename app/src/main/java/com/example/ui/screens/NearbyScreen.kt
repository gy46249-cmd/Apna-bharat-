package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.AppLanguage
import com.example.data.local.UserEntity
import com.example.data.location.IndianCities
import com.example.data.repository.FriendRelationStatus
import com.example.data.repository.NearbyPersonUi
import com.example.ui.components.EmptyModuleState
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalStrings
import java.util.Locale

private enum class FriendsTabFilter { ALL, FRIENDS, REQUESTS }

@Composable
fun NearbyScreen(
    language: AppLanguage,
    nearbyPeople: List<NearbyPersonUi>,
    hasGpsCoords: Boolean,
    friendStatusByUserId: Map<Long, FriendRelationStatus>,
    friendCounts: Map<Long, Int>,
    blockedUserIds: Set<Long> = emptySet(),
    onRefreshLocation: () -> Unit,
    onSendFriendRequest: (Long, String) -> Unit,
    onAcceptFriendRequest: (Long, String) -> Unit,
    onCancelOrUnfriend: (Long, String) -> Unit,
    onInspectUser: (UserEntity) -> Unit,
    onMessagePerson: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var maxKmFilter by remember { mutableStateOf(3000) }
    var activeTab by remember { mutableStateOf(FriendsTabFilter.ALL) }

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

    val friendsCount = remember(nearbyPeople, friendStatusByUserId) {
        nearbyPeople.count { friendStatusByUserId[it.user.id] == FriendRelationStatus.FRIENDS }
    }
    val requestsCount = remember(nearbyPeople, friendStatusByUserId) {
        nearbyPeople.count {
            val st = friendStatusByUserId[it.user.id]
            st == FriendRelationStatus.REQUEST_RECEIVED || st == FriendRelationStatus.REQUEST_SENT
        }
    }

    val filtered = remember(nearbyPeople, maxKmFilter, activeTab, friendStatusByUserId, blockedUserIds) {
        nearbyPeople.filter { item ->
            if (item.user.id in blockedUserIds) return@filter false
            val st = friendStatusByUserId[item.user.id] ?: FriendRelationStatus.NONE
            when (activeTab) {
                FriendsTabFilter.ALL -> item.user.hideExactLocation || item.distanceKm <= maxKmFilter
                FriendsTabFilter.FRIENDS -> st == FriendRelationStatus.FRIENDS
                FriendsTabFilter.REQUESTS -> st == FriendRelationStatus.REQUEST_RECEIVED || st == FriendRelationStatus.REQUEST_SENT
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("nearby_lazy_column"),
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
                            Icons.Filled.GroupAdd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (language == AppLanguage.HINDI) "${strings.nearbyPeople} • ${strings.friendsLabel}" else "${strings.nearbyPeople} • ${strings.friendsLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (hasLocationPermission) {
                                    if (language == AppLanguage.HINDI) "लोकेशन सक्रिय • आस-पास मित्र बनाएं" else "Location active • Connect & make friends near you"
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

        // Facebook-style Friends Navigation Pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = activeTab == FriendsTabFilter.ALL,
                        onClick = { activeTab = FriendsTabFilter.ALL },
                        leadingIcon = { Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.discoverFriendsLabel) },
                        modifier = Modifier.testTag("friends_tab_all")
                    )
                }
                item {
                    FilterChip(
                        selected = activeTab == FriendsTabFilter.FRIENDS,
                        onClick = { activeTab = FriendsTabFilter.FRIENDS },
                        leadingIcon = { Icon(Icons.Filled.People, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("${strings.friendsLabel} ($friendsCount)") },
                        modifier = Modifier.testTag("friends_tab_friends")
                    )
                }
                item {
                    FilterChip(
                        selected = activeTab == FriendsTabFilter.REQUESTS,
                        onClick = { activeTab = FriendsTabFilter.REQUESTS },
                        leadingIcon = { Icon(Icons.Filled.PersonAddAlt1, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("${strings.friendRequestsLabel} ($requestsCount)") },
                        modifier = Modifier.testTag("friends_tab_requests")
                    )
                }
            }
        }

        if (activeTab == FriendsTabFilter.ALL) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(25 to "25 km", 250 to "250 km", 800 to "800 km", 3000 to "All India")) { (km, label) ->
                        FilterChip(
                            selected = maxKmFilter == km,
                            onClick = { maxKmFilter = km },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                val (emptyTitle, emptySubtitle) = when (activeTab) {
                    FriendsTabFilter.FRIENDS -> if (language == AppLanguage.HINDI) {
                        "अभी कोई मित्र नहीं जुड़ा है" to "'सभी लोग' टैब से सदस्यों को 'मित्र बनाएं' पर दबाकर जुड़ें।"
                    } else {
                        "No friends yet" to "Switch to 'All People' and tap Add Friend to connect."
                    }
                    FriendsTabFilter.REQUESTS -> if (language == AppLanguage.HINDI) {
                        "कोई पेंडिंग मित्र अनुरोध नहीं" to "आपके भेजे गए या प्राप्त मित्र अनुरोध यहाँ दिखेंगे।"
                    } else {
                        "No pending friend requests" to "Sent or incoming friend requests will appear here."
                    }
                    FriendsTabFilter.ALL -> if (language == AppLanguage.HINDI) {
                        "इस दायरे में कोई सदस्य नहीं" to "अधिक दूरी या 'All India' चुनें।"
                    } else {
                        "No members in this radius" to "Expand the distance filter to discover people across India."
                    }
                }
                EmptyModuleState(
                    icon = Icons.Filled.PeopleOutline,
                    title = emptyTitle,
                    subtitle = emptySubtitle
                )
            }
        } else {
            items(filtered, key = { it.user.id }) { item ->
                val user = item.user
                val relationStatus = friendStatusByUserId[user.id] ?: FriendRelationStatus.NONE
                val totalFriends = friendCounts[user.id] ?: 0
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nearby_member_card_${user.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            UserAvatarBadge(
                                name = user.fullName,
                                isVerified = user.isVerified,
                                isAdmin = user.isAdmin,
                                sizeDp = 50,
                                photoUri = user.profilePhotoUri
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(user.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    if (relationStatus == FriendRelationStatus.FRIENDS) {
                                        StatusPill(
                                            text = "${strings.friendsLabel} ✓",
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    } else {
                                        StatusPill(
                                            text = if (user.isPrivateProfile) strings.privateProfile else strings.publicProfile,
                                            containerColor = if (user.isPrivateProfile) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.tertiaryContainer,
                                            contentColor = if (user.isPrivateProfile) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                                Text(
                                    text = if (user.hideExactLocation) {
                                        val hiddenLabel = if (language == AppLanguage.HINDI) "सटीक स्थान छिपा है" else "Location hidden"
                                        "$hiddenLabel • ${IndianCities.formatCityWithDistrictAndState(user.city, user.state, language)}"
                                    } else {
                                        "${String.format(Locale.US, "%.1f", item.distanceKm)} km away • ${IndianCities.formatCityWithDistrictAndState(user.city, user.state, language)}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "$totalFriends ${strings.friendsLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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

                        // Facebook-style Primary Friend Action Row
                        when (relationStatus) {
                            FriendRelationStatus.NONE -> {
                                Button(
                                    onClick = { onSendFriendRequest(user.id, user.fullName) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("friend_add_${user.id}")
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.addFriendAction)
                                }
                            }
                            FriendRelationStatus.REQUEST_SENT -> {
                                OutlinedButton(
                                    onClick = { onCancelOrUnfriend(user.id, user.fullName) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("friend_cancel_${user.id}")
                                ) {
                                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("${strings.requestSentLabel} • ${strings.cancelRequestAction}")
                                }
                            }
                            FriendRelationStatus.REQUEST_RECEIVED -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { onAcceptFriendRequest(user.id, user.fullName) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("friend_accept_${user.id}")
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.acceptFriendAction)
                                    }
                                    OutlinedButton(
                                        onClick = { onCancelOrUnfriend(user.id, user.fullName) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("friend_decline_${user.id}")
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.declineFriendAction)
                                    }
                                }
                            }
                            FriendRelationStatus.FRIENDS -> {
                                FilledTonalButton(
                                    onClick = { onCancelOrUnfriend(user.id, user.fullName) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("friend_unfriend_${user.id}")
                                ) {
                                    Icon(Icons.Filled.HowToReg, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("${strings.friendsLabel} ✓ • ${strings.unfriendAction}")
                                }
                            }
                        }

                        // Secondary Profile + Chat Actions
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onInspectUser(user) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("nearby_view_profile_${user.id}")
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.viewProfileLabel)
                            }
                            FilledTonalButton(
                                onClick = { onMessagePerson(user.id, user.fullName, "Nearby (${user.city})") },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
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
