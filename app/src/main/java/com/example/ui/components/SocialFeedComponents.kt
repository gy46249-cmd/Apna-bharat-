package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.*
import com.example.data.location.IndianCities
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SocialPostCard(
    post: SocialPostEntity,
    currentUser: UserEntity,
    authorUser: UserEntity?,
    isLiked: Boolean,
    language: AppLanguage,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onEditPost: () -> Unit,
    onDeletePost: () -> Unit,
    onInspectAuthor: () -> Unit,
    onMessageAuthor: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val isOwnPost = post.authorId == currentUser.id
    val photos = remember(post.photoUri, post.galleryUris) {
        MediaStorageHelper.parsePhotoGallery(post.photoUri, post.galleryUris)
    }
    val timeFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("social_post_card_${post.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Author Header Row (tappable to view full profile)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onInspectAuthor)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UserAvatarBadge(
                        name = authorUser?.fullName ?: post.authorName,
                        isVerified = authorUser?.isVerified == true,
                        isAdmin = authorUser?.isAdmin == true,
                        sizeDp = 44,
                        photoUri = authorUser?.profilePhotoUri
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = authorUser?.fullName ?: post.authorName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${IndianCities.formatCityWithDistrictAndState(post.authorCity, post.authorState, language)} • ${timeFormat.format(Date(post.createdAt))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isOwnPost) {
                    IconButton(
                        onClick = onEditPost,
                        modifier = Modifier.testTag("social_post_edit_${post.id}")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = strings.editPostAction)
                    }
                    IconButton(
                        onClick = onDeletePost,
                        modifier = Modifier.testTag("social_post_delete_${post.id}")
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = strings.deletePostAction, tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (post.caption.isNotBlank()) {
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (photos.isNotEmpty()) {
                val pagerState = rememberPagerState(pageCount = { photos.size })
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        AsyncImage(
                            model = Uri.parse(photos[page]),
                            contentDescription = "Post photo ${page + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (photos.size > 1) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xAA000000),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1}/${photos.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Like, Comment, Share, Contact Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onToggleLike,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("social_post_like_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = strings.likeAction,
                        tint = if (isLiked) Color(0xFFE91E63) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("${post.likesCount}")
                }

                TextButton(
                    onClick = onOpenComments,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("social_post_comment_${post.id}")
                ) {
                    Icon(
                        Icons.Filled.ChatBubbleOutline,
                        contentDescription = strings.commentAction,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("${post.commentsCount}")
                }

                TextButton(
                    onClick = {
                        val shareBody = if (language == AppLanguage.HINDI) {
                            "अपना भारत पर ${post.authorName} (${post.authorCity}) की पोस्ट देखें:\n\n\"${post.caption}\"\n\n#अपनाभारत"
                        } else {
                            "Post by ${post.authorName} (${post.authorCity}) on Apna Bharat:\n\n\"${post.caption}\"\n\n#ApnaBharat"
                        }
                        shareViaAndroidSheet(context, strings.shareAction, shareBody)
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("social_post_share_${post.id}")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = strings.shareAction, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.shareAction, maxLines = 1)
                }

                if (!isOwnPost) {
                    TextButton(
                        onClick = onMessageAuthor,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("social_post_contact_${post.id}")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = strings.contactAction, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.messageSeller, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun CreateOrEditPostDialog(
    initialPost: SocialPostEntity? = null,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (String, List<String>) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var caption by remember(initialPost?.id) { mutableStateOf(initialPost?.caption.orEmpty()) }
    val initialUris = remember(initialPost?.id) {
        if (initialPost != null) {
            MediaStorageHelper.parsePhotoGallery(initialPost.photoUri, initialPost.galleryUris).map { Uri.parse(it) }
        } else {
            emptyList()
        }
    }
    var selectedUris by remember(initialPost?.id) { mutableStateOf(initialUris) }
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
            Text(if (initialPost == null) strings.createPostAction else strings.editPostAction)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text(strings.postPlaceholderHint) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_caption_input")
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (language == AppLanguage.HINDI) "फ़ोटो जोड़ें (अधिकतम 4)" else "Photos (Up to 4)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text("${selectedUris.size}/4", style = MaterialTheme.typography.labelSmall)
                        }
                        if (selectedUris.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(selectedUris) { idx, uri ->
                                    Box(
                                        modifier = Modifier
                                            .size(88.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                    ) {
                                        AsyncImage(
                                            model = uri,
                                            contentDescription = "Post image ${idx + 1}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = { selectedUris = selectedUris.filterIndexed { i, _ -> i != idx } },
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) {
                                            Surface(shape = CircleShape, color = Color(0xAA000000)) {
                                                Icon(
                                                    Icons.Filled.Close,
                                                    contentDescription = strings.deletePostAction,
                                                    tint = Color.White,
                                                    modifier = Modifier
                                                        .padding(3.dp)
                                                        .size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                multiPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("post_pick_photos_button")
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.addPhotosAction)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isSaving) return@Button
                    isSaving = true
                    scope.launch {
                        val saved = if (selectedUris.isNotEmpty()) {
                            MediaStorageHelper.persistPickedPhotos(context, selectedUris, "post_photos")
                        } else {
                            emptyList()
                        }
                        isSaving = false
                        onSubmit(caption, saved)
                    }
                },
                enabled = !isSaving && (caption.isNotBlank() || selectedUris.isNotEmpty()),
                modifier = Modifier.testTag("post_submit_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (initialPost == null) strings.submit else strings.saveChanges)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text(strings.cancel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCommentsBottomSheet(
    comments: List<SocialPostCommentEntity>,
    usersById: Map<Long, UserEntity>,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit
) {
    val strings = LocalStrings.current
    var draft by remember { mutableStateOf("") }
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (language == AppLanguage.HINDI) "टिप्पणियां (${comments.size})" else "Comments (${comments.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (comments.isEmpty()) {
                Text(
                    text = if (language == AppLanguage.HINDI) "अभी कोई टिप्पणी नहीं है। पहली टिप्पणी लिखें!" else "No comments yet. Be the first to comment!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        val commenter = usersById[comment.authorId]
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            UserAvatarBadge(
                                name = commenter?.fullName ?: comment.authorName,
                                isVerified = commenter?.isVerified == true,
                                sizeDp = 34,
                                photoUri = commenter?.profilePhotoUri
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = commenter?.fullName ?: comment.authorName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = timeFormat.format(Date(comment.createdAt)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(comment.text, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (language == AppLanguage.HINDI) "टिप्पणी लिखें..." else "Write a comment...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("post_comment_input")
                )
                FilledIconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onAddComment(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier.testTag("post_comment_send")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.sendMessage)
                }
            }
        }
    }
}
