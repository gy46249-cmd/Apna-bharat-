package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.data.local.AppLanguage
import com.example.data.local.MediaStorageHelper
import com.example.data.local.SocialPostEntity
import com.example.data.local.UserEntity
import com.example.data.location.IndianCities
import com.example.data.repository.FriendRelationStatus
import com.example.ui.i18n.LocalStrings

@Composable
fun PosterInfoBar(
    posterName: String,
    posterUser: UserEntity?,
    isOwnPost: Boolean,
    locationText: String,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val strings = LocalStrings.current
    val resolvedName = posterUser?.fullName?.ifBlank { posterName } ?: posterName
    val youTag = if (isOwnPost) (if (language == AppLanguage.HINDI) " (आप)" else " (You)") else ""

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("poster_info_bar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UserAvatarBadge(
                name = resolvedName,
                isVerified = posterUser?.isVerified == true,
                isAdmin = posterUser?.isAdmin == true,
                sizeDp = 36,
                photoUri = posterUser?.profilePhotoUri
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${strings.postedByLabel}: $resolvedName$youTag",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = locationText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill(
                text = strings.viewProfileLabel,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = strings.viewProfileLabel,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ContactPosterButton(
    isOwnPost: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val strings = LocalStrings.current
    if (isOwnPost) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = 48.dp)
        ) {
            Icon(Icons.Filled.ContactPhone, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.myContactPreview, maxLines = 1)
        }
    } else {
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = 48.dp)
        ) {
            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.contactAction, maxLines = 1)
        }
    }
}

@Composable
fun PosterContactDialog(
    posterUser: UserEntity?,
    fallbackName: String,
    contextTag: String,
    currentUserId: Long,
    isFollowing: Boolean = false,
    followerCount: Int = 0,
    followingCount: Int = 0,
    friendCount: Int = 0,
    friendStatus: FriendRelationStatus = FriendRelationStatus.NONE,
    userPosts: List<SocialPostEntity> = emptyList(),
    language: AppLanguage,
    onToggleFollow: (() -> Unit)? = null,
    onSendFriendRequest: (() -> Unit)? = null,
    onAcceptFriendRequest: (() -> Unit)? = null,
    onCancelOrUnfriend: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onStartChat: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val name = posterUser?.fullName?.ifBlank { fallbackName } ?: fallbackName
    val isOwnPost = posterUser?.id == currentUserId
    val isPrivate = posterUser?.isPrivateProfile == true
    val contactValue = posterUser?.phoneOrEmail.orEmpty()
    val isEmail = contactValue.contains("@")
    val isPhone = contactValue.isNotBlank() && !isEmail && contactValue.count { it.isDigit() } >= 6
    val canShowContact = contactValue.isNotBlank() && (!isPrivate || isOwnPost)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .testTag("poster_contact_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.contactDetailsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val cityPart = posterUser?.city?.let { " ($it)" } ?: ""
                            val shareText = if (language == AppLanguage.HINDI) {
                                "अपना भारत पर $name$cityPart की प्रोफ़ाइल देखें! $contextTag #अपनाभारत"
                            } else {
                                "Check out $name$cityPart on Apna Bharat! $contextTag #ApnaBharat"
                            }
                            shareViaAndroidSheet(context, strings.shareAction, shareText)
                        },
                        modifier = Modifier.testTag("poster_share_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = strings.shareAction)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.cancel)
                    }
                }

                // Poster Identity Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UserAvatarBadge(
                        name = name,
                        isVerified = posterUser?.isVerified == true,
                        isAdmin = posterUser?.isAdmin == true,
                        sizeDp = 56,
                        photoUri = posterUser?.profilePhotoUri
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (posterUser != null) {
                            Text(
                                text = IndianCities.formatCityWithDistrictAndState(posterUser.city, posterUser.state, language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                text = if (isPrivate) strings.privateProfile else strings.publicProfile,
                                containerColor = if (isPrivate) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = if (isPrivate) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            if (posterUser?.isVerified == true) {
                                StatusPill(text = strings.verifiedBadge)
                            }
                        }
                    }
                }

                // Social Stats (Friends, Followers, Following) + Follow / Add Friend Controls
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${userPosts.size}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(strings.postsLabel, style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$friendCount", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(strings.friendsLabel, style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$followerCount", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(strings.followersLabel, style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$followingCount", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(strings.followingCountLabel, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                if (!isOwnPost && posterUser != null && (onToggleFollow != null || onSendFriendRequest != null)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onSendFriendRequest != null) {
                            when (friendStatus) {
                                FriendRelationStatus.NONE -> {
                                    Button(
                                        onClick = onSendFriendRequest,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("poster_add_friend_button")
                                    ) {
                                        Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.addFriendAction, maxLines = 1)
                                    }
                                }
                                FriendRelationStatus.REQUEST_SENT -> {
                                    OutlinedButton(
                                        onClick = { onCancelOrUnfriend?.invoke() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("poster_add_friend_button")
                                    ) {
                                        Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.requestSentLabel, maxLines = 1)
                                    }
                                }
                                FriendRelationStatus.REQUEST_RECEIVED -> {
                                    Button(
                                        onClick = { onAcceptFriendRequest?.invoke() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("poster_add_friend_button")
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.acceptFriendAction, maxLines = 1)
                                    }
                                }
                                FriendRelationStatus.FRIENDS -> {
                                    FilledTonalButton(
                                        onClick = { onCancelOrUnfriend?.invoke() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("poster_add_friend_button")
                                    ) {
                                        Icon(Icons.Filled.HowToReg, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("${strings.friendsLabel} ✓", maxLines = 1)
                                    }
                                }
                            }
                        }

                        if (onToggleFollow != null) {
                            if (isFollowing) {
                                OutlinedButton(
                                    onClick = onToggleFollow,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("poster_follow_button")
                                ) {
                                    Icon(Icons.Filled.PersonRemove, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.unfollowAction, maxLines = 1)
                                }
                            } else {
                                FilledTonalButton(
                                    onClick = onToggleFollow,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("poster_follow_button")
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.followAction, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                if (contextTag.isNotBlank()) {
                    Text(
                        text = contextTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                if (posterUser != null && (!isPrivate || isOwnPost)) {
                    if (posterUser.profession.isNotBlank()) {
                        Text(
                            text = "${strings.professionLabel}: ${posterUser.profession}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (posterUser.bio.isNotBlank()) {
                        Text(
                            text = posterUser.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // User's Posts Showcase (respects Private Profile settings!)
                if (userPosts.isNotEmpty() && (!isPrivate || isOwnPost || friendStatus == FriendRelationStatus.FRIENDS)) {
                    Text(
                        text = "${strings.postsLabel} (${userPosts.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    userPosts.take(3).forEach { post ->
                        val photos = MediaStorageHelper.parsePhotoGallery(post.photoUri, post.galleryUris)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (photos.isNotEmpty()) {
                                    AsyncImage(
                                        model = Uri.parse(photos.first()),
                                        contentDescription = post.caption,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                }
                                if (post.caption.isNotBlank()) {
                                    Text(
                                        text = post.caption,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "❤ ${post.likesCount} • 💬 ${post.commentsCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()

                if (isOwnPost) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isPrivate) {
                                if (language == AppLanguage.HINDI)
                                    "आपकी प्रोफ़ाइल प्राइवेट है — खरीदार आपको केवल इन-ऐप चैट से संपर्क कर सकते हैं। फ़ोन/ईमेल दिखाने के लिए प्रोफ़ाइल को पब्लिक करें।"
                                else "Your profile is Private — buyers can only message you via in-app Chat. Switch to Public in Profile to show your phone/email."
                            } else {
                                if (language == AppLanguage.HINDI)
                                    "खरीदार को आपका नाम, शहर, $contactValue पर कॉल/ईमेल व इन-ऐप चैट विकल्प दिखते हैं।"
                                else "Buyers see your name, location, direct Call/Email ($contactValue), and in-app Chat."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else if (isPrivate) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(
                                text = strings.privateLockedNotice,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                if (canShowContact) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.phoneOrEmail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = contactValue,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            TextButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(contactValue))
                                    Toast.makeText(
                                        context,
                                        if (language == AppLanguage.HINDI) "संपर्क कॉपी हो गया" else "Contact copied",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = strings.copyContact, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.copyContact)
                            }
                        }
                    }
                }

                // Action Buttons: Call / Email + In-App Chat
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (canShowContact && isPhone) {
                        OutlinedButton(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contactValue"))
                                runCatching { context.startActivity(dialIntent) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("poster_call_button")
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.callNow)
                        }
                    } else if (canShowContact && isEmail) {
                        OutlinedButton(
                            onClick = {
                                val emailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$contactValue"))
                                runCatching { context.startActivity(emailIntent) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("poster_email_button")
                        ) {
                            Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.sendEmail)
                        }
                    }

                    if (!isOwnPost) {
                        Button(
                            onClick = onStartChat,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("poster_chat_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.messageSeller)
                        }
                    }
                }
            }
        }
    }
}
