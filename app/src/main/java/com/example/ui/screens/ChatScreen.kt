package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChatScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    conversations: List<ConversationEntity>,
    activeConversationId: Long?,
    activeMessages: List<ChatMessageEntity>,
    usersById: Map<Long, UserEntity> = emptyMap(),
    blockedUserIds: Set<Long> = emptySet(),
    onSelectConversation: (Long?) -> Unit,
    onSendMessage: (Long, String) -> Unit,
    onSendRichMessage: (Long, String, String?, String?) -> Unit = { id, text, _, _ -> onSendMessage(id, text) },
    onToggleBlockUser: (Long, String) -> Unit = { _, _ -> },
    onReportUser: (Long, String, String) -> Unit = { _, _, _ -> },
    onInspectUser: (UserEntity) -> Unit = {}
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val activeConv = remember(conversations, activeConversationId) {
        conversations.firstOrNull { it.id == activeConversationId }
    }
    var showReportDialog by remember { mutableStateOf(false) }

    if (activeConv != null) {
        BackHandler { onSelectConversation(null) }
        val otherUserId = if (activeConv.participantAId == currentUser.id) activeConv.participantBId else activeConv.participantAId
        val otherUser = usersById[otherUserId]
        val otherName = otherUser?.fullName ?: if (activeConv.participantAId == currentUser.id) activeConv.participantBName else activeConv.participantAName
        val isBlocked = otherUserId in blockedUserIds
        var draft by remember { mutableStateOf("") }
        val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
        val listState = rememberLazyListState()

        val imagePicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->
            if (uri != null && !isBlocked) {
                scope.launch {
                    val saved = MediaStorageHelper.persistPickedPhotos(context, listOf(uri), "chat_photos").firstOrNull()
                    if (saved != null) onSendRichMessage(activeConv.id, draft, saved, null)
                    draft = ""
                }
            }
        }

        val audioPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri != null && !isBlocked) {
                scope.launch {
                    val saved = MediaStorageHelper.persistDocument(context, uri, "chat_voice", "m4a")
                    if (saved != null) {
                        onSendRichMessage(activeConv.id, "Voice clip: ${saved.second}", null, saved.first)
                    }
                }
            }
        }

        LaunchedEffect(activeMessages.size) {
            if (activeMessages.isNotEmpty()) listState.animateScrollToItem(activeMessages.lastIndex)
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = { onSelectConversation(null) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to chats")
                    }
                    Row(
                        modifier = Modifier.weight(1f).clickable { if (otherUser != null) onInspectUser(otherUser) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserAvatarBadge(name = otherName, isVerified = otherUser?.isVerified == true, isAdmin = otherUser?.isAdmin == true, sizeDp = 40, photoUri = otherUser?.profilePhotoUri)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(otherName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            StatusPill(text = if (isBlocked) "BLOCKED" else activeConv.contextTag)
                        }
                    }
                    IconButton(onClick = { onToggleBlockUser(otherUserId, otherName) }) {
                        Icon(
                            Icons.Filled.Block,
                            contentDescription = if (isBlocked) "Unblock user" else "Block user",
                            tint = if (isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showReportDialog = true }) {
                        Icon(Icons.Filled.Flag, contentDescription = "Report user")
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(activeMessages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == currentUser.id
                    val senderLabel = if (isMine) (if (language == AppLanguage.HINDI) "आप" else "You") else (usersById[msg.senderId]?.fullName ?: msg.senderName)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                    ) {
                        Text(senderLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        Surface(
                            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = if (isMine) 18.dp else 4.dp, bottomEnd = if (isMine) 4.dp else 18.dp),
                            color = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.widthIn(max = 290.dp).testTag("chat_message_${msg.id}")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (!msg.imageUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = Uri.parse(msg.imageUri),
                                        contentDescription = "Shared chat photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                if (!msg.voiceUri.isNullOrBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(
                                            Icons.Filled.GraphicEq,
                                            contentDescription = "Voice message",
                                            tint = if (isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (language == AppLanguage.HINDI) "ऑडियो संदेश संलग्न" else "Voice audio attached",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (msg.text.isNotBlank()) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = timeFormat.format(Date(msg.createdAt)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                    if (isMine) {
                                        Text(
                                            text = if (msg.isRead) "✓✓" else "✓",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                if (isBlocked) {
                    Text(
                        text = if (language == AppLanguage.HINDI) "आपने इस उपयोगकर्ता को ब्लॉक किया है।" else "You blocked this user. Tap the block icon above to unblock.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(14.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Share image")
                        }
                        IconButton(onClick = { audioPicker.launch(arrayOf("audio/*")) }) {
                            Icon(Icons.Filled.Mic, contentDescription = "Attach voice message")
                        }
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text(strings.typeMessageHint) },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(1f).testTag("chat_message_input")
                        )
                        FilledIconButton(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    onSendRichMessage(activeConv.id, draft, null, null)
                                    draft = ""
                                }
                            },
                            modifier = Modifier.testTag("chat_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.sendMessage)
                        }
                    }
                }
            }
        }

        if (showReportDialog) {
            ReportContentDialog(
                targetLabel = "User / Chat: $otherName",
                language = language,
                onDismiss = { showReportDialog = false },
                onSubmit = { reason ->
                    onReportUser(otherUserId, otherName, reason)
                    showReportDialog = false
                }
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionHeaderRow(title = strings.chatMessaging) }
            if (conversations.isEmpty()) {
                item {
                    EmptyModuleState(
                        icon = Icons.Filled.ChatBubbleOutline,
                        title = if (language == AppLanguage.HINDI) "कोई संदेश नहीं" else "No active chats",
                        subtitle = strings.emptyChats
                    )
                }
            } else {
                items(conversations, key = { it.id }) { conv ->
                    val otherUserId = if (conv.participantAId == currentUser.id) conv.participantBId else conv.participantAId
                    val otherUser = usersById[otherUserId]
                    val otherName = otherUser?.fullName ?: if (conv.participantAId == currentUser.id) conv.participantBName else conv.participantAName
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth().clickable { onSelectConversation(conv.id) }.testTag("chat_conversation_${conv.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            UserAvatarBadge(name = otherName, isVerified = otherUser?.isVerified == true, isAdmin = otherUser?.isAdmin == true, sizeDp = 46, photoUri = otherUser?.profilePhotoUri)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(otherName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    StatusPill(text = if (otherUserId in blockedUserIds) "BLOCKED" else conv.contextTag)
                                }
                                Text(conv.lastMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
