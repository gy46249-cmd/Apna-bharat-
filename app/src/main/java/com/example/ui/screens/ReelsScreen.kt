package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.AppLanguage
import com.example.data.local.ReelCommentEntity
import com.example.data.local.ReelEntity
import com.example.data.local.UserEntity
import com.example.ui.components.ReportContentDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    reels: List<ReelEntity>,
    activeReelComments: List<ReelCommentEntity>,
    activeReelIdForComments: Long?,
    usersById: Map<Long, UserEntity>,
    followingUserIds: Set<Long>,
    followerCounts: Map<Long, Int>,
    savedReelIds: Set<Long> = emptySet(),
    onToggleLike: (Long) -> Unit,
    onToggleSaveReel: (Long, Boolean) -> Unit = { _, _ -> },
    onReportReel: (Long, String, String) -> Unit = { _, _, _ -> },
    onOpenComments: (Long?) -> Unit,
    onAddComment: (Long, String) -> Unit,
    onUploadReel: (String, String, String?) -> Unit,
    onToggleFollow: (Long, String) -> Unit,
    onInspectPoster: (Long, String, String) -> Unit,
    onMessageCreator: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var showUploadDialog by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<ReelEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (reels.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Button(onClick = { showUploadDialog = true }) {
                    Icon(Icons.Filled.VideoCall, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.uploadReel)
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { reels.size })
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val reel = reels[page]
                val isCurrentPage = pagerState.currentPage == page
                val creatorUser = usersById[reel.creatorId]
                val resolvedName = creatorUser?.fullName?.ifBlank { reel.creatorName } ?: reel.creatorName
                val isOwnReel = reel.creatorId == currentUser.id
                val isFollowing = reel.creatorId in followingUserIds
                val isSaved = reel.id in savedReelIds
                val creatorFollowers = followerCounts[reel.creatorId] ?: 0

                ReelPageCard(
                    reel = reel,
                    creatorUser = creatorUser,
                    isOwnReel = isOwnReel,
                    isFollowing = isFollowing,
                    isSaved = isSaved,
                    creatorFollowerCount = creatorFollowers,
                    language = language,
                    isPlaying = isCurrentPage,
                    onToggleLike = { onToggleLike(reel.id) },
                    onToggleSave = { onToggleSaveReel(reel.id, isSaved) },
                    onReportReel = { reportTarget = reel },
                    onOpenComments = { onOpenComments(reel.id) },
                    onToggleFollow = { onToggleFollow(reel.creatorId, resolvedName) },
                    onShareReel = {
                        val reelTitle = if (language == AppLanguage.HINDI) reel.titleHi else reel.titleEn
                        val shareText = if (language == AppLanguage.HINDI) {
                            "अपना भारत रील्स पर देखें: \"$reelTitle\" — $resolvedName (${reel.creatorCity}) #अपनाभारत"
                        } else {
                            "Watch on Apna Bharat Reels: \"$reelTitle\" by $resolvedName (${reel.creatorCity}) #ApnaBharat"
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, reelTitle)
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        val chooser = Intent.createChooser(sendIntent, strings.shareAction)
                        runCatching { context.startActivity(chooser) }
                    },
                    onInspectCreator = {
                        onInspectPoster(reel.creatorId, resolvedName, "Reel: ${reel.titleEn}")
                    },
                    onMessageCreator = {
                        if (!isOwnReel) {
                            onMessageCreator(reel.creatorId, resolvedName, "Reel: ${reel.titleEn}")
                        } else {
                            onInspectPoster(reel.creatorId, resolvedName, "Reel: ${reel.titleEn}")
                        }
                    }
                )
            }
        }

        // Top Upload Reel Action Button
        FilledTonalButton(
            onClick = { showUploadDialog = true },
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .testTag("reels_upload_button")
        ) {
            Icon(Icons.Filled.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.uploadReel)
        }
    }

    if (showUploadDialog) {
        UploadReelDialog(
            onDismiss = { showUploadDialog = false },
            onSubmit = { title, cat, uri ->
                onUploadReel(title, cat, uri)
                showUploadDialog = false
            }
        )
    }

    if (activeReelIdForComments != null) {
        var commentText by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { onOpenComments(null) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.HINDI) "टिप्पणियां" else "Comments",
                    style = MaterialTheme.typography.titleLarge
                )
                if (activeReelComments.isEmpty()) {
                    Text(
                        text = if (language == AppLanguage.HINDI) "पहली टिप्पणी लिखें!" else "Be the first to comment!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(activeReelComments, key = { it.id }) { c ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(c.authorName, style = MaterialTheme.typography.labelMedium)
                                    Text(c.text, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text(if (language == AppLanguage.HINDI) "टिप्पणी लिखें..." else "Write a comment...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (commentText.isNotBlank()) {
                                onAddComment(activeReelIdForComments, commentText)
                                commentText = ""
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Post comment")
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
    reportTarget?.let { target ->
        ReportContentDialog(
            targetLabel = if (language == AppLanguage.HINDI) target.titleHi else target.titleEn,
            language = language,
            onDismiss = { reportTarget = null },
            onSubmit = { fullReason ->
                onReportReel(target.id, target.titleEn, fullReason)
                reportTarget = null
            }
        )
    }
}

@Composable
private fun ReelPageCard(
    reel: ReelEntity,
    creatorUser: UserEntity?,
    isOwnReel: Boolean,
    isFollowing: Boolean,
    isSaved: Boolean,
    creatorFollowerCount: Int,
    language: AppLanguage,
    isPlaying: Boolean,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit,
    onReportReel: () -> Unit,
    onOpenComments: () -> Unit,
    onToggleFollow: () -> Unit,
    onShareReel: () -> Unit,
    onInspectCreator: () -> Unit,
    onMessageCreator: () -> Unit
) {
    val strings = LocalStrings.current
    val accent = Color(reel.accentHex)
    val infiniteTransition = rememberInfiniteTransition(label = "reel_motion")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E111A))
    ) {
        if (!reel.videoUri.isNullOrBlank()) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).also { videoView ->
                        videoView.setVideoURI(Uri.parse(reel.videoUri))
                        val controller = MediaController(ctx).apply {
                            setAnchorView(videoView)
                        }
                        videoView.setMediaController(controller)
                        videoView.setOnErrorListener { _, _, _ -> true }
                        videoView.setOnPreparedListener { mp ->
                            mp.isLooping = true
                            if (isPlaying) videoView.start()
                        }
                    }
                },
                update = { view ->
                    if (isPlaying && !view.isPlaying) view.start()
                    else if (!isPlaying && view.isPlaying) view.pause()
                },
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.85f), Color(0xFF10131C), Color(0xFF1D3557))
                    )
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.12f),
                    radius = size.minDimension * (0.28f + 0.08f * pulse),
                    center = Offset(size.width * 0.5f, size.height * 0.36f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.minDimension * (0.42f - 0.05f * pulse),
                    center = Offset(size.width * 0.72f, size.height * 0.55f)
                )
            }
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.16f),
                modifier = Modifier
                    .size(84.dp)
                    .align(Alignment.Center)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = "Reel visual",
                        tint = Color.White,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }
        }

        // Bottom Scrim + Instagram/Facebook Style Creator Row, Follow, View Profile & Caption
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0x99000000), Color(0xE6000000))
                    )
                )
                .padding(start = 16.dp, end = 86.dp, top = 48.dp, bottom = 22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Creator Avatar + Name + Verified + Follow/Unfollow Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(min = 48.dp)
                            .clickable { onInspectCreator() }
                    ) {
                        UserAvatarBadge(
                            name = reel.creatorName,
                            isVerified = creatorUser?.isVerified == true,
                            isAdmin = creatorUser?.isAdmin == true,
                            sizeDp = 42,
                            photoUri = creatorUser?.profilePhotoUri
                        )
                        Column {
                            Text(
                                text = reel.creatorName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${reel.creatorCity} • $creatorFollowerCount ${strings.followersLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (!isOwnReel) {
                        Surface(
                            onClick = onToggleFollow,
                            shape = RoundedCornerShape(50),
                            color = if (isFollowing) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primary,
                            border = if (isFollowing) BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)) else null,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reel_follow_${reel.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFollowing) Icons.Filled.Check else Icons.Filled.PersonAdd,
                                    contentDescription = if (isFollowing) strings.unfollowAction else strings.followAction,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isFollowing) strings.followingAction else strings.followAction,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Category + View Profile pill row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(text = reel.category)
                    Surface(
                        onClick = onInspectCreator,
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("reel_view_profile_${reel.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = strings.viewProfileLabel,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.viewProfileLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }

                Text(
                    text = if (language == AppLanguage.HINDI) reel.titleHi else reel.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = if (language == AppLanguage.HINDI) "अगली रील के लिए ऊपर स्वाइप करें ↑" else "Swipe up for next Bharat Reel ↑",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
        }

        // Right Vertical Social Action Column (Instagram/Facebook Reels Style, 48.dp+ touch targets)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReelActionCircle(
                icon = if (reel.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                iconTint = if (reel.isLiked) Color(0xFFFF4D6D) else Color.White,
                label = "${reel.likesCount}",
                contentDescription = "Like reel",
                modifier = Modifier.testTag("reel_like_${reel.id}"),
                onClick = onToggleLike
            )

            ReelActionCircle(
                icon = Icons.Filled.ChatBubbleOutline,
                iconTint = Color.White,
                label = "${reel.commentsCount}",
                contentDescription = "Comments",
                modifier = Modifier.testTag("reel_comment_${reel.id}"),
                onClick = onOpenComments
            )

            ReelActionCircle(
                icon = Icons.Filled.Share,
                iconTint = Color.White,
                label = strings.shareAction,
                contentDescription = strings.shareAction,
                modifier = Modifier.testTag("reel_share_${reel.id}"),
                onClick = onShareReel
            )

            ReelActionCircle(
                icon = Icons.Filled.Person,
                iconTint = Color.White,
                label = strings.navProfile,
                contentDescription = strings.viewProfileLabel,
                modifier = Modifier.testTag("reel_profile_${reel.id}"),
                onClick = onInspectCreator
            )

            ReelActionCircle(
                icon = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                iconTint = if (isSaved) MaterialTheme.colorScheme.secondary else Color.White,
                label = if (language == AppLanguage.HINDI) {
                    if (isSaved) "सहेजा" else "सहेजें"
                } else {
                    if (isSaved) "Saved" else "Save"
                },
                contentDescription = "Save reel",
                modifier = Modifier.testTag("reel_save_${reel.id}"),
                onClick = onToggleSave
            )

            ReelActionCircle(
                icon = if (isOwnReel) Icons.Filled.ContactPhone else Icons.Filled.MailOutline,
                iconTint = Color.White,
                label = strings.contactAction,
                contentDescription = strings.contactAction,
                modifier = Modifier.testTag("reel_contact_${reel.id}"),
                onClick = onMessageCreator
            )

            if (!isOwnReel) {
                ReelActionCircle(
                    icon = Icons.Filled.Flag,
                    iconTint = Color.White.copy(alpha = 0.85f),
                    label = if (language == AppLanguage.HINDI) "रिपोर्ट" else "Report",
                    contentDescription = "Report reel",
                    modifier = Modifier.testTag("reel_report_${reel.id}"),
                    onClick = onReportReel
                )
            }
        }
    }
}

@Composable
private fun ReelActionCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun UploadReelDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String?) -> Unit
) {
    val strings = LocalStrings.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Craft") }
    var pickedVideoUri by remember { mutableStateOf<Uri?>(null) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> pickedVideoUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.uploadReel) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Reel Title / Caption") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Craft", "Kisan", "Business", "Food", "Tech").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                OutlinedButton(
                    onClick = {
                        videoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.VideoLibrary, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (pickedVideoUri == null) "Choose Video (Photo Picker)" else "Video Attached ✓")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, category, pickedVideoUri?.toString()) },
                enabled = title.isNotBlank()
            ) { Text(strings.submit) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
