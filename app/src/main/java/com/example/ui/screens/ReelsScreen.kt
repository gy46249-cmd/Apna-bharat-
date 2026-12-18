package com.example.ui.screens

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.AppLanguage
import com.example.data.local.ReelCommentEntity
import com.example.data.local.ReelEntity
import com.example.data.local.UserEntity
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
    onToggleLike: (Long) -> Unit,
    onOpenComments: (Long?) -> Unit,
    onAddComment: (Long, String) -> Unit,
    onUploadReel: (String, String, String?) -> Unit,
    onMessageCreator: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    var showUploadDialog by remember { mutableStateOf(false) }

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
                ReelPageCard(
                    reel = reel,
                    language = language,
                    isPlaying = isCurrentPage,
                    onToggleLike = { onToggleLike(reel.id) },
                    onOpenComments = { onOpenComments(reel.id) },
                    onMessageCreator = {
                        if (reel.creatorId != currentUser.id) {
                            onMessageCreator(reel.creatorId, reel.creatorName, "Reel: ${reel.titleEn}")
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
}

@Composable
private fun ReelPageCard(
    reel: ReelEntity,
    language: AppLanguage,
    isPlaying: Boolean,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onMessageCreator: () -> Unit
) {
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
            .background(Color(0xFF10131C))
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
                modifier = Modifier.fillMaxSize()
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

        // Bottom Scrim + Metadata
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xD9000000))
                    )
                )
                .padding(start = 16.dp, end = 80.dp, top = 40.dp, bottom = 24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UserAvatarBadge(name = reel.creatorName, isVerified = true, sizeDp = 40)
                    Column {
                        Text(reel.creatorName, style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text(reel.creatorCity, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                    StatusPill(text = reel.category)
                }
                Text(
                    text = if (language == AppLanguage.HINDI) reel.titleHi else reel.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = if (language == AppLanguage.HINDI) "अगली रील के लिए ऊपर स्वाइप करें ↑" else "Swipe up for next Bharat Reel ↑",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }

        // Right Action Column (48.dp+ touch targets)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .testTag("reel_like_${reel.id}")
                ) {
                    Icon(
                        imageVector = if (reel.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Like reel",
                        tint = if (reel.isLiked) Color(0xFFFF4D6D) else Color.White
                    )
                }
                Text("${reel.likesCount}", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onOpenComments,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .testTag("reel_comment_${reel.id}")
                ) {
                    Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Comments", tint = Color.White)
                }
                Text("${reel.commentsCount}", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }

            IconButton(
                onClick = onMessageCreator,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
            ) {
                Icon(Icons.Filled.MailOutline, contentDescription = "Message creator", tint = Color.White)
            }
        }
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
