package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import com.example.data.local.*
import com.example.data.location.IndianCities
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    darkTheme: Boolean,
    hasExistingAdmin: Boolean,
    friendCount: Int = 0,
    followerCount: Int = 0,
    followingCount: Int = 0,
    myPosts: List<SocialPostEntity> = emptyList(),
    likedPostIds: Set<Long> = emptySet(),
    wishlistCount: Int = 0,
    ordersCount: Int = 0,
    savedReelsCount: Int = 0,
    applicationsCount: Int = 0,
    usersById: Map<Long, UserEntity> = emptyMap(),
    onTogglePrivacy: (Boolean) -> Unit,
    onToggleHideExactLocation: (Boolean) -> Unit = {},
    onOpenWalletAffiliate: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onUpdateProfile: (String, String, String, String) -> Unit,
    onUpdateProfilePhoto: (String?) -> Unit = {},
    onCreatePost: (String, List<String>) -> Unit = { _, _ -> },
    onUpdatePost: (Long, String, List<String>) -> Unit = { _, _, _ -> },
    onDeletePost: (Long) -> Unit = {},
    onTogglePostLike: (Long) -> Unit = {},
    onOpenPostComments: (Long) -> Unit = {},
    onToggleLanguage: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onClaimFirstRunAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showEditDialog by remember { mutableStateOf(false) }
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<SocialPostEntity?>(null) }

    val profilePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val persisted = MediaStorageHelper.persistPickedPhotos(context, listOf(uri), "profile_photos")
                onUpdateProfilePhoto(persisted.firstOrNull())
            }
        }
    }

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
                        sizeDp = 72,
                        photoUri = currentUser.profilePhotoUri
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

                // Upload / Change Profile Photo Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            profilePhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("profile_upload_photo_button")
                    ) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.changeProfilePhoto, maxLines = 1)
                    }
                    if (!currentUser.profilePhotoUri.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onUpdateProfilePhoto(null) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("profile_remove_photo_button")
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = strings.deletePostAction, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (currentUser.bio.isNotBlank()) {
                    Text(
                        text = currentUser.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${myPosts.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(strings.postsLabel, style = MaterialTheme.typography.labelSmall)
                        }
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
                            shareViaAndroidSheet(context, strings.shareAction, shareText)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.HINDI) "सटीक स्थान छिपाएं" else "Hide Exact Location",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (currentUser.hideExactLocation)
                                (if (language == AppLanguage.HINDI) "दूरी किमी में नहीं दिखाई जाएगी" else "Exact distance hidden in Nearby people")
                            else
                                (if (language == AppLanguage.HINDI) "आस-पास के लोगों को दूरी दिखेगी" else "Approximate distance visible in Nearby"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = currentUser.hideExactLocation,
                        onCheckedChange = onToggleHideExactLocation,
                        modifier = Modifier.testTag("profile_hide_location_switch")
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

        // Quick Activity Summary & Wallet/Affiliate Shortcut
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (language == AppLanguage.HINDI) "मेरी गतिविधि" else "My Activity",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$wishlistCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(if (language == AppLanguage.HINDI) "विशलिस्ट" else "Wishlist", style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$ordersCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(if (language == AppLanguage.HINDI) "ऑर्डर" else "Orders", style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$savedReelsCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(if (language == AppLanguage.HINDI) "सहेजी रील" else "Saved Reels", style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$applicationsCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(if (language == AppLanguage.HINDI) "आवेदन" else "Job Apps", style = MaterialTheme.typography.labelSmall)
                    }
                }
                FilledTonalButton(
                    onClick = onOpenWalletAffiliate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("profile_wallet_affiliate_button")
                ) {
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (language == AppLanguage.HINDI) "वॉलेट, रेफरल व एफिलिएट (₹0.00)"
                        else "Wallet, Referrals & Affiliate (₹0.00)"
                    )
                }
            }
        }

        // User's Own Posts (Create / Edit / Delete / Like / Comment / Share)
        SectionHeaderRow(
            title = if (language == AppLanguage.HINDI) "मेरी पोस्ट (${myPosts.size})" else "My Posts (${myPosts.size})",
            actionLabel = "+ ${strings.createPostAction}",
            onActionClick = { showCreatePostDialog = true }
        )

        if (myPosts.isEmpty()) {
            EmptyModuleState(
                icon = Icons.Filled.PostAdd,
                title = if (language == AppLanguage.HINDI) "अभी कोई पोस्ट नहीं" else "No posts yet",
                subtitle = if (language == AppLanguage.HINDI) "अपनी पहली फ़ोटो या अपडेट साझा करने के लिए '+ पोस्ट लिखें' दबाएं।" else "Tap '+ Create Post' to share photos and updates."
            )
        } else {
            myPosts.forEach { post ->
                SocialPostCard(
                    post = post,
                    currentUser = currentUser,
                    authorUser = usersById[post.authorId] ?: currentUser,
                    isLiked = post.id in likedPostIds,
                    language = language,
                    onToggleLike = { onTogglePostLike(post.id) },
                    onOpenComments = { onOpenPostComments(post.id) },
                    onEditPost = { editingPost = post },
                    onDeletePost = { onDeletePost(post.id) },
                    onInspectAuthor = {},
                    onMessageAuthor = {}
                )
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

        TextButton(
            onClick = { showDeleteAccountDialog = true },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("profile_delete_account_button")
        ) {
            Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (language == AppLanguage.HINDI) "मेरा खाता हटाएं" else "Delete My Account")
        }
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(if (language == AppLanguage.HINDI) "खाता स्थायी रूप से हटाएं?" else "Delete Account Permanently?") },
            text = {
                Text(
                    if (language == AppLanguage.HINDI)
                        "यह आपके स्थानीय प्रोफ़ाइल रिकॉर्ड को हटा देगा और आपको साइन आउट कर देगा। इसे पूर्ववत नहीं किया जा सकता।"
                    else "This removes your local user account and signs you out immediately. This action cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text(if (language == AppLanguage.HINDI) "हाँ, हटाएं" else "Yes, Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) { Text(strings.cancel) }
            }
        )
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

    if (showCreatePostDialog) {
        CreateOrEditPostDialog(
            initialPost = null,
            language = language,
            onDismiss = { showCreatePostDialog = false },
            onSubmit = { caption, photos ->
                onCreatePost(caption, photos)
                showCreatePostDialog = false
            }
        )
    }

    editingPost?.let { target ->
        CreateOrEditPostDialog(
            initialPost = target,
            language = language,
            onDismiss = { editingPost = null },
            onSubmit = { caption, photos ->
                onUpdatePost(target.id, caption, photos)
                editingPost = null
            }
        )
    }
}
