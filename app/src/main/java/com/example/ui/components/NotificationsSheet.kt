package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.AppLanguage
import com.example.data.local.NotificationEntity
import com.example.data.local.UserEntity
import com.example.data.repository.FriendRelationStatus
import com.example.ui.i18n.LocalStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsDialog(
    notifications: List<NotificationEntity>,
    usersById: Map<Long, UserEntity>,
    friendStatusByUserId: Map<Long, FriendRelationStatus>,
    language: AppLanguage,
    onMarkRead: (Long) -> Unit,
    onMarkAllRead: () -> Unit,
    onAcceptFriend: (Long, String) -> Unit,
    onDeclineFriend: (Long, String) -> Unit,
    onOpenActorProfile: (Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val timeFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 620.dp)
                .widthIn(max = 540.dp)
                .testTag("notifications_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "${strings.notificationsTitle}${if (unreadCount > 0) " ($unreadCount)" else ""}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (unreadCount > 0) {
                        TextButton(
                            onClick = onMarkAllRead,
                            modifier = Modifier.testTag("notifications_mark_all_read")
                        ) {
                            Text(strings.markAllReadAction)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.cancel)
                    }
                }

                HorizontalDivider()

                if (notifications.isEmpty()) {
                    EmptyModuleState(
                        icon = Icons.Filled.NotificationsNone,
                        title = strings.noNotificationsLabel,
                        subtitle = if (language == AppLanguage.HINDI)
                            "मित्र अनुरोध, नए फ़ॉलोअर्स और पोस्ट अपडेट यहाँ दिखेंगे।"
                        else "Friend requests, acceptances, and new followers appear here."
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        items(notifications, key = { it.id }) { notif ->
                            val actor = usersById[notif.actorId]
                            val actorName = actor?.fullName ?: notif.actorName
                            val friendStatus = friendStatusByUserId[notif.actorId] ?: FriendRelationStatus.NONE

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (notif.isRead) {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onMarkRead(notif.id)
                                        onOpenActorProfile(notif.actorId, actorName)
                                    }
                                    .testTag("notification_item_${notif.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        UserAvatarBadge(
                                            name = actorName,
                                            isVerified = actor?.isVerified == true,
                                            sizeDp = 42,
                                            photoUri = actor?.profilePhotoUri
                                        )
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = if (language == AppLanguage.HINDI) notif.messageHi else notif.messageEn,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (notif.isRead) FontWeight.Normal else FontWeight.SemiBold
                                            )
                                            Text(
                                                text = timeFormat.format(Date(notif.createdAt)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (!notif.isRead) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(10.dp)
                                            ) {}
                                        }
                                    }

                                    if (notif.type == "FRIEND_REQUEST" && friendStatus == FriendRelationStatus.REQUEST_RECEIVED) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Button(
                                                onClick = {
                                                    onMarkRead(notif.id)
                                                    onAcceptFriend(notif.actorId, actorName)
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                            ) {
                                                Text(strings.acceptFriendAction)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    onMarkRead(notif.id)
                                                    onDeclineFriend(notif.actorId, actorName)
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                            ) {
                                                Text(strings.declineFriendAction)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
