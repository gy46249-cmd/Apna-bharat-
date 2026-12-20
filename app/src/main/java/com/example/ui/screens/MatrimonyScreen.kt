package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppLanguage
import com.example.data.local.MatrimonyInterestEntity
import com.example.data.local.MatrimonyProfileEntity
import com.example.data.local.MediaStorageHelper
import com.example.data.local.UserEntity
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.ui.components.ContactPosterButton
import com.example.ui.components.EmptyModuleState
import com.example.ui.components.PosterInfoBar
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StateDistrictCityField
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun MatrimonyScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    locationFilter: LocationFilter,
    profiles: List<MatrimonyProfileEntity>,
    sentInterests: List<MatrimonyInterestEntity>,
    receivedInterests: List<MatrimonyInterestEntity> = emptyList(),
    usersById: Map<Long, UserEntity>,
    onSendInterest: (MatrimonyProfileEntity) -> Unit,
    onRespondInterest: (MatrimonyInterestEntity, String) -> Unit = { _, _ -> },
    onReportProfile: (Long, String, String) -> Unit = { _, _, _ -> },
    onCreateProfile: (String, String, Int, String, String, String, String, String, String, List<String>) -> Unit,
    onUpdateProfilePhotos: (MatrimonyProfileEntity, List<String>) -> Unit,
    onInspectPoster: (Long, String, String) -> Unit,
    onMessageFamily: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    var genderFilter by remember { mutableStateOf("ALL") }
    var showCreate by remember { mutableStateOf(false) }
    var editingPhotosProfile by remember { mutableStateOf<MatrimonyProfileEntity?>(null) }
    var lightboxState by remember { mutableStateOf<Pair<MatrimonyProfileEntity, Int>?>(null) }
    var reportTarget by remember { mutableStateOf<MatrimonyProfileEntity?>(null) }
    val sentIds = remember(sentInterests) { sentInterests.map { it.profileId }.toSet() }
    val matchedUserIds = remember(sentInterests, receivedInterests) {
        buildSet {
            sentInterests.filter { it.status == "ACCEPTED" }.forEach { add(it.toUserId) }
            receivedInterests.filter { it.status == "ACCEPTED" }.forEach { add(it.fromUserId) }
        }
    }

    val filtered = remember(profiles, genderFilter, locationFilter) {
        profiles.filter { p ->
            val gOk = genderFilter == "ALL" || p.gender == genderFilter
            val locOk = IndianCities.matchesLocation(p.city, p.state, locationFilter)
            gOk && locOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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

        if (receivedInterests.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    title = if (language == AppLanguage.HINDI) "प्राप्त विवाह अनुरोध (${receivedInterests.size})" else "Incoming Interests (${receivedInterests.size})"
                )
            }
            items(receivedInterests, key = { "in_${it.id}" }) { interest ->
                val sender = usersById[interest.fromUserId]
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sender?.fullName ?: "Member #${interest.fromUserId}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            StatusPill(text = interest.status)
                        }
                        if (interest.status == "SENT") {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { onRespondInterest(interest, "ACCEPTED") }) { Text("Accept") }
                                TextButton(
                                    onClick = { onRespondInterest(interest, "REJECTED") },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) { Text("Reject") }
                            }
                        } else if (interest.status == "ACCEPTED") {
                            FilledTonalButton(onClick = {
                                onMessageFamily(interest.fromUserId, sender?.fullName ?: "Match", "Matrimony Match")
                            }) { Text("Chat") }
                        }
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
                    FilterChip(
                        selected = genderFilter == key,
                        onClick = { genderFilter = key },
                        label = { Text(label) },
                        modifier = Modifier.testTag("matrimony_filter_$key")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyModuleState(
                    icon = Icons.Filled.Favorite,
                    title = if (language == AppLanguage.HINDI) "कोई विवाह प्रोफ़ाइल नहीं मिली" else "No matrimony profiles found",
                    subtitle = if (language == AppLanguage.HINDI) "अपनी फोटो व बायोडाटा जोड़ने के लिए '+ नया जोड़ें' दबाएं।" else "Tap '+ Post New' to add a biodata with photos."
                )
            }
        } else {
            items(filtered, key = { it.id }) { profile ->
                val sent = profile.id in sentIds
                val isOwnPost = profile.userId == currentUser.id
                val isMatched = profile.userId in matchedUserIds
                val photos = remember(profile.photoUri, profile.galleryUris) {
                    MediaStorageHelper.parsePhotoGallery(profile.photoUri, profile.galleryUris)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ShaadiProfileCard(
                        profile = profile,
                        photos = photos,
                        language = language,
                        posterUser = usersById[profile.userId],
                        isOwnPost = isOwnPost,
                        sent = sent,
                        onSendInterest = { onSendInterest(profile) },
                        onOpenPhotosEditor = { editingPhotosProfile = profile },
                        onOpenLightbox = { index -> lightboxState = profile to index },
                        onInspectPoster = {
                            onInspectPoster(profile.userId, profile.fullName, "Matrimony: ${profile.fullName}")
                        }
                    )
                    if (!isOwnPost) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isMatched) {
                                FilledTonalButton(onClick = { onMessageFamily(profile.userId, profile.fullName, "Matrimony Match") }) {
                                    Text(if (language == AppLanguage.HINDI) "मैच चैट खोलें" else "Mutual Match • Chat")
                                }
                            } else {
                                Text(
                                    text = if (language == AppLanguage.HINDI) "चैट के लिए आपसी स्वीकृति आवश्यक" else "Mutual match unlocks direct chat",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { reportTarget = profile }) {
                                Text(if (language == AppLanguage.HINDI) "रिपोर्ट" else "Report", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    reportTarget?.let { target ->
        com.example.ui.components.ReportContentDialog(
            targetLabel = "Matrimony Profile: ${target.fullName}",
            language = language,
            onDismiss = { reportTarget = null },
            onSubmit = { reason ->
                onReportProfile(target.id, target.fullName, reason)
                reportTarget = null
            }
        )
    }

    if (showCreate) {
        CreateMatrimonyBiodataDialog(
            currentUser = currentUser,
            language = language,
            onDismiss = { showCreate = false },
            onCreateProfile = { name, gender, age, height, education, occupation, city, community, about, photos ->
                onCreateProfile(name, gender, age, height, education, occupation, city, community, about, photos)
                showCreate = false
            }
        )
    }

    editingPhotosProfile?.let { targetProfile ->
        EditMatrimonyPhotosDialog(
            profile = targetProfile,
            language = language,
            onDismiss = { editingPhotosProfile = null },
            onSavePhotos = { updatedPhotos ->
                onUpdateProfilePhotos(targetProfile, updatedPhotos)
                editingPhotosProfile = null
            }
        )
    }

    lightboxState?.let { (profile, startIndex) ->
        val photos = remember(profile.photoUri, profile.galleryUris) {
            MediaStorageHelper.parsePhotoGallery(profile.photoUri, profile.galleryUris)
        }
        if (photos.isNotEmpty()) {
            ShaadiPhotoLightboxDialog(
                profile = profile,
                photos = photos,
                initialIndex = startIndex.coerceIn(0, photos.lastIndex),
                language = language,
                onDismiss = { lightboxState = null }
            )
        }
    }
}

@Composable
private fun ShaadiProfileCard(
    profile: MatrimonyProfileEntity,
    photos: List<String>,
    language: AppLanguage,
    posterUser: UserEntity?,
    isOwnPost: Boolean,
    sent: Boolean,
    onSendInterest: () -> Unit,
    onOpenPhotosEditor: () -> Unit,
    onOpenLightbox: (Int) -> Unit,
    onInspectPoster: () -> Unit
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val contextTag = "Matrimony: ${profile.fullName}"
    val genderLabel = when (profile.gender) {
        "BRIDE" -> if (language == AppLanguage.HINDI) "वधू • BRIDE" else "BRIDE"
        "GROOM" -> if (language == AppLanguage.HINDI) "वर • GROOM" else "GROOM"
        else -> profile.gender
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("matrimony_card_${profile.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (photos.isNotEmpty()) {
                val pagerState = rememberPagerState(pageCount = { photos.size })
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        AsyncImage(
                            model = Uri.parse(photos[page]),
                            contentDescription = "${profile.fullName} photo ${page + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { onOpenLightbox(page) }
                        )
                    }

                    // Bottom Shaadi-style dark plum gradient scrim for crisp details
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xCC2E0618), Color(0xEE1F0410))
                                )
                            )
                    )

                    // Top bar badges (Verified, Gender, Photo Count / Edit Photos)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (profile.isVerified) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xCC115E34)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.Verified, contentDescription = strings.verifiedBadge, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Text(strings.verifiedBadge, style = MaterialTheme.typography.labelSmall, color = Color.White)
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xCC7B1E45)
                            ) {
                                Text(
                                    text = genderLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xAA000000)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Collections, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "${pagerState.currentPage + 1}/${photos.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                            if (isOwnPost) {
                                FilledTonalButton(
                                    onClick = onOpenPhotosEditor,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("matrimony_edit_photo_${profile.id}")
                                ) {
                                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.editPhotosAction, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    // Bottom Shaadi identity overlay
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${profile.fullName}, ${profile.age}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (profile.isVerified) {
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(
                            text = "${profile.height} • ${IndianCities.formatCityWithDistrictAndState(profile.city, profile.state, language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Text(
                            text = "${profile.education} • ${profile.occupation}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFFD6E5)
                        )
                    }
                }

                // Thumbnail strip for multi-photo gallery
                if (photos.size > 1) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(photos) { idx, uriStr ->
                            val isSelected = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(idx) }
                                    }
                            ) {
                                AsyncImage(
                                    model = Uri.parse(uriStr),
                                    contentDescription = "Thumbnail ${idx + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            } else {
                // Shaadi-style Portrait Header when no photo is uploaded yet
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF7B1E45), Color(0xFFB5335E), Color(0xFFD9643A))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                UserAvatarBadge(name = profile.fullName, isVerified = profile.isVerified, sizeDp = 60)
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "${profile.fullName}, ${profile.age}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    if (profile.isVerified) {
                                        Icon(Icons.Filled.Verified, contentDescription = strings.verifiedBadge, tint = Color(0xFF86EFAC), modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(
                                    text = "${profile.height} • ${profile.city}, ${profile.state}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = "${profile.education} • ${profile.occupation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFFFD6E5)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = genderLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        if (isOwnPost) {
                            Button(
                                onClick = onOpenPhotosEditor,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF7B1E45)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("matrimony_add_photo_${profile.id}")
                            ) {
                                Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.HINDI)
                                        "शादी प्रोफ़ाइल फोटो अपलोड करें (अधिकतम 4)"
                                    else "Add Shaadi Profile Photos (Up to 4)",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Black.copy(alpha = 0.22f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                                    Text(
                                        text = strings.noPhotoYetLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Body section: Community, Bio, Poster Info, Action Buttons
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (profile.community.isNotBlank()) {
                    StatusPill(
                        text = profile.community,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                val bioText = if (language == AppLanguage.HINDI) profile.aboutHi else profile.aboutEn
                if (bioText.isNotBlank()) {
                    Text(
                        text = bioText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PosterInfoBar(
                    posterName = posterUser?.fullName ?: profile.fullName,
                    posterUser = posterUser,
                    isOwnPost = isOwnPost,
                    locationText = IndianCities.formatCityWithDistrictAndState(profile.city, profile.state, language),
                    language = language,
                    onClick = onInspectPoster
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isOwnPost) {
                        Button(
                            onClick = onSendInterest,
                            enabled = !sent,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("matrimony_interest_${profile.id}")
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (sent) strings.interestSent else strings.expressInterest, maxLines = 1)
                        }
                    }
                    ContactPosterButton(
                        isOwnPost = isOwnPost,
                        language = language,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("matrimony_contact_${profile.id}"),
                        onClick = onInspectPoster
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateMatrimonyBiodataDialog(
    currentUser: UserEntity,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onCreateProfile: (String, String, Int, String, String, String, String, String, String, List<String>) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(currentUser.fullName) }
    var gender by remember { mutableStateOf("BRIDE") }
    var ageText by remember { mutableStateOf("25") }
    var height by remember { mutableStateOf("5'5\"") }
    var education by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var city by remember { mutableStateOf(currentUser.city) }
    var community by remember { mutableStateOf("") }
    var about by remember { mutableStateOf("") }
    var selectedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isSaving by remember { mutableStateOf(false) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedUris = (selectedUris + uris).distinct().take(4)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("${strings.postListing} • ${strings.matrimony}")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShaadiPhotoPickerGrid(
                    photoModels = selectedUris,
                    language = language,
                    onAddPhotosClick = {
                        multiPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemoveAt = { idx ->
                        selectedUris = selectedUris.filterIndexed { i, _ -> i != idx }
                    },
                    onMakePrimary = { idx ->
                        if (idx > 0 && idx < selectedUris.size) {
                            val chosen = selectedUris[idx]
                            selectedUris = listOf(chosen) + selectedUris.filterIndexed { i, _ -> i != idx }
                        }
                    }
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (language == AppLanguage.HINDI) "पूरा नाम" else "Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = gender == "BRIDE",
                        onClick = { gender = "BRIDE" },
                        label = { Text(if (language == AppLanguage.HINDI) "वधू (Bride)" else "Bride") }
                    )
                    FilterChip(
                        selected = gender == "GROOM",
                        onClick = { gender = "GROOM" },
                        label = { Text(if (language == AppLanguage.HINDI) "वर (Groom)" else "Groom") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { c -> c.isDigit() } },
                        label = { Text(if (language == AppLanguage.HINDI) "उम्र" else "Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it },
                        label = { Text(if (language == AppLanguage.HINDI) "कद (Height)" else "Height") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = education,
                    onValueChange = { education = it },
                    label = { Text(if (language == AppLanguage.HINDI) "शिक्षा (Education)" else "Education") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = occupation,
                    onValueChange = { occupation = it },
                    label = { Text(if (language == AppLanguage.HINDI) "नौकरी / व्यवसाय" else "Occupation") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                StateDistrictCityField(
                    selectedCity = city,
                    onCitySelected = { city = it },
                    label = strings.cityLabel,
                    language = language
                )
                OutlinedTextField(
                    value = community,
                    onValueChange = { community = it },
                    label = { Text(if (language == AppLanguage.HINDI) "समुदाय / भाषा" else "Community / Language") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = about,
                    onValueChange = { about = it },
                    label = { Text(if (language == AppLanguage.HINDI) "परिवार व स्वयं के बारे में" else "About & Family") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isSaving) return@Button
                    isSaving = true
                    scope.launch {
                        val savedPaths = if (selectedUris.isNotEmpty()) {
                            MediaStorageHelper.persistPickedPhotos(context, selectedUris)
                        } else {
                            emptyList()
                        }
                        isSaving = false
                        onCreateProfile(
                            name,
                            gender,
                            ageText.toIntOrNull() ?: 25,
                            height,
                            education,
                            occupation,
                            city,
                            community,
                            about,
                            savedPaths
                        )
                    }
                },
                enabled = !isSaving && name.isNotBlank() && education.isNotBlank(),
                modifier = Modifier.testTag("matrimony_submit_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(strings.submit)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text(strings.cancel) }
        }
    )
}

@Composable
private fun EditMatrimonyPhotosDialog(
    profile: MatrimonyProfileEntity,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSavePhotos: (List<String>) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val existingPhotos = remember(profile.id, profile.photoUri, profile.galleryUris) {
        MediaStorageHelper.parsePhotoGallery(profile.photoUri, profile.galleryUris).map { Uri.parse(it) }
    }
    var photoUris by remember(profile.id) { mutableStateOf(existingPhotos) }
    var isSaving by remember { mutableStateOf(false) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            photoUris = (photoUris + uris).distinct().take(4)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("${strings.editPhotosAction} • ${profile.fullName}")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.HINDI)
                        "शादी प्रोफ़ाइल को आकर्षक बनाने के लिए अधिकतम 4 साफ़ फ़ोटो जोड़ें। पहली फ़ोटो मुख्य प्रोफ़ाइल फ़ोटो होगी।"
                    else "Upload up to 4 clear photos for your Shaadi profile. Tap the star on any photo to make it your main photo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ShaadiPhotoPickerGrid(
                    photoModels = photoUris,
                    language = language,
                    onAddPhotosClick = {
                        multiPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemoveAt = { idx ->
                        photoUris = photoUris.filterIndexed { i, _ -> i != idx }
                    },
                    onMakePrimary = { idx ->
                        if (idx > 0 && idx < photoUris.size) {
                            val chosen = photoUris[idx]
                            photoUris = listOf(chosen) + photoUris.filterIndexed { i, _ -> i != idx }
                        }
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isSaving) return@Button
                    isSaving = true
                    scope.launch {
                        val saved = MediaStorageHelper.persistPickedPhotos(context, photoUris)
                        isSaving = false
                        onSavePhotos(saved)
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.testTag("matrimony_save_photos_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(strings.saveChanges)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text(strings.cancel) }
        }
    )
}

@Composable
private fun ShaadiPhotoPickerGrid(
    photoModels: List<Uri>,
    language: AppLanguage,
    onAddPhotosClick: () -> Unit,
    onRemoveAt: (Int) -> Unit,
    onMakePrimary: (Int) -> Unit
) {
    val strings = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.shaadiPhotosLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${photoModels.size}/4",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (photoModels.isEmpty()) {
                OutlinedButton(
                    onClick = onAddPhotosClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .testTag("matrimony_pick_photos_button")
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (language == AppLanguage.HINDI)
                            "गैलरी से फ़ोटो चुनें (शादी स्टाइल एल्बम)"
                        else "Choose Photos from Gallery (1–4)"
                    )
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(photoModels) { idx, uri ->
                        Box(
                            modifier = Modifier
                                .size(110.dp, 136.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (idx == 0) 2.5.dp else 1.dp,
                                    color = if (idx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = "Selected photo ${idx + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (idx == 0) {
                                Surface(
                                    shape = RoundedCornerShape(bottomEnd = 10.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.align(Alignment.TopStart)
                                ) {
                                    Text(
                                        text = strings.mainPhotoLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = { onMakePrimary(idx) },
                                    modifier = Modifier.align(Alignment.TopStart)
                                ) {
                                    Surface(shape = CircleShape, color = Color(0x99000000)) {
                                        Icon(
                                            Icons.Filled.Star,
                                            contentDescription = "Set as main photo",
                                            tint = Color.White,
                                            modifier = Modifier
                                                .padding(4.dp)
                                                .size(16.dp)
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { onRemoveAt(idx) },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Surface(shape = CircleShape, color = Color(0xAA000000)) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "Remove photo",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (photoModels.size < 4) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .size(96.dp, 136.dp)
                                    .clickable(onClick = onAddPhotosClick)
                                    .testTag("matrimony_add_more_photos_button")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Filled.AddAPhoto, contentDescription = strings.addPhotosAction, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = strings.addPhotosAction,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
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
private fun ShaadiPhotoLightboxDialog(
    profile: MatrimonyProfileEntity,
    photos: List<String>,
    initialIndex: Int,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { photos.size })

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                AsyncImage(
                    model = Uri.parse(photos[page]),
                    contentDescription = "${profile.fullName} full photo ${page + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color(0x88000000))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${profile.fullName}, ${profile.age}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${pagerState.currentPage + 1} / ${photos.size} • ${IndianCities.formatCityWithDistrictAndState(profile.city, profile.state, language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = strings.cancel, tint = Color.White)
                }
            }
        }
    }
}
