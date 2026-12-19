package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ConversationEntity
import com.example.data.local.UserEntity
import com.example.ui.components.EmptyModuleState
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StatusPill
import com.example.ui.components.UserAvatarBadge
import com.example.ui.i18n.LocalStrings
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
    onSelectConversation: (Long?) -> Unit,
    onSendMessage: (Long, String) -> Unit,
    onInspectUser: (UserEntity) -> Unit = {}
) {
    val strings = LocalStrings.current
    val activeConv = remember(conversations, activeConversationId) {
        conversations.firstOrNull { it.id == activeConversationId }
    }

    if (activeConv != null) {
        BackHandler { onSelectConversation(null) }
        val otherUserId = if (activeConv.participantAId == currentUser.id) {
            activeConv.participantBId
        } else {
            activeConv.participantAId
        }
        val otherUser = usersById[otherUserId]
        val otherName = otherUser?.fullName ?: if (activeConv.participantAId == currentUser.id) {
            activeConv.participantBName
        } else {
            activeConv.participantAName
        }
        var draft by remember { mutableStateOf("") }
        val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
        val listState = rememberLazyListState()

        LaunchedEffect(activeMessages.size) {
            if (activeMessages.isNotEmpty()) {
                listState.animateScrollToItem(activeMessages.lastIndex)
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .clickable { if (otherUser != null) onInspectUser(otherUser) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = { onSelectConversation(null) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to chats")
                    }
                    UserAvatarBadge(
                        name = otherName,
                        isVerified = otherUser?.isVerified == true,
                        isAdmin = otherUser?.isAdmin == true,
                        sizeDp = 42,
                        photoUri = otherUser?.profilePhotoUri
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(otherName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        StatusPill(text = activeConv.contextTag)
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(activeMessages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == currentUser.id
                    val senderLabel = if (isMine) {
                        if (language == AppLanguage.HINDI) "आप" else "You"
                    } else {
                        usersById[msg.senderId]?.fullName ?: msg.senderName
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                    ) {
                        Text(
                            text = senderLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isMine) 18.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 18.dp
                            ),
                            color = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .widthIn(max = 290.dp)
                                .testTag("chat_message_${msg.id}")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = timeFormat.format(Date(msg.createdAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMine) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text(strings.typeMessageHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )
                    FilledIconButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSendMessage(activeConv.id, draft)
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
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeaderRow(title = strings.chatMessaging)
            }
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectConversation(conv.id) }
                            .testTag("chat_conversation_${conv.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            UserAvatarBadge(
                                name = otherName,
                                isVerified = otherUser?.isVerified == true,
                                isAdmin = otherUser?.isAdmin == true,
                                sizeDp = 46,
                                photoUri = otherUser?.profilePhotoUri
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(otherName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    StatusPill(text = conv.contextTag)
                                }
                                Text(
                                    text = conv.lastMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
