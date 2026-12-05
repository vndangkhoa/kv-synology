package com.khoavo.kvsynology.presentation.notifications

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.khoavo.kvsynology.domain.model.NotificationItem
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.common.UiState
import com.khoavo.kvsynology.presentation.components.AppleGlassSurface
import com.khoavo.kvsynology.presentation.components.SynoCard
import com.khoavo.kvsynology.presentation.components.SynoIconBadgeTile
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun NotificationsPopup(
    notificationsState: UiState<List<NotificationItem>>,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onNavigateToFullNotifications: () -> Unit
) {
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AppleGlassSurface(
            modifier = Modifier
                .fillMaxWidth(if (windowState.isWide) 0.68f else 0.92f)
                .widthIn(max = 540.dp)
                .fillMaxHeight(0.74f),
            shape = RoundedCornerShape(24.dp),
            tinted = syno.card.copy(alpha = 0.97f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                val unreadCount = if (notificationsState is UiState.Success) {
                    notificationsState.data.count { !it.read }
                } else 0

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SynoIconBadgeTile(
                            icon = Icons.Rounded.Notifications,
                            tint = syno.signalBlue,
                            size = 38.dp,
                            cornerRadius = 11.dp,
                            iconSize = 20.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Thông báo DSM",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = syno.textPrimary
                            )
                            Text(
                                text = if (unreadCount > 0) "$unreadCount thông báo chưa đọc" else "Đã cập nhật",
                                fontSize = 12.sp,
                                color = if (unreadCount > 0) syno.signalOrange else syno.textSecondary,
                                fontWeight = if (unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (unreadCount > 0) {
                            IconButton(onClick = onMarkAllRead, modifier = Modifier.size(44.dp)) {
                                Icon(
                                    Icons.Rounded.DoneAll,
                                    contentDescription = "Đã đọc tất cả",
                                    tint = syno.signalGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        IconButton(onClick = onClearAll, modifier = Modifier.size(44.dp)) {
                            Icon(
                                Icons.Rounded.DeleteSweep,
                                contentDescription = "Xóa tất cả",
                                tint = syno.signalRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Đóng",
                                tint = syno.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = syno.separator, thickness = 0.6.dp)

                Box(modifier = Modifier.weight(1f)) {
                    when (notificationsState) {
                        is UiState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = syno.accentBright, modifier = Modifier.size(32.dp))
                            }
                        }
                        is UiState.Empty -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.NotificationsNone, contentDescription = null, tint = syno.textSecondary, modifier = Modifier.size(44.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Không có thông báo mới nào", color = syno.textSecondary, fontSize = 14.sp)
                                }
                            }
                        }
                        is UiState.Error -> {
                            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text(notificationsState.message, color = syno.signalRed, fontSize = 13.sp)
                            }
                        }
                        is UiState.Success -> {
                            if (notificationsState.data.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Rounded.NotificationsNone, contentDescription = null, tint = syno.textSecondary, modifier = Modifier.size(44.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Không có thông báo nào", color = syno.textSecondary, fontSize = 14.sp)
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(notificationsState.data) { item ->
                                        PopupNotificationItem(item = item)
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = syno.separator, thickness = 0.6.dp)

                TextButton(
                    onClick = onNavigateToFullNotifications,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("Xem tất cả trong trang Thông báo", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = syno.accentBright)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp), tint = syno.accentBright)
                }
            }
        }
    }
}

@Composable
private fun PopupNotificationItem(item: NotificationItem) {
    val syno = SynoTheme.colors
    val (indicatorColor, iconVec) = when (item.level.lowercase()) {
        "warning" -> syno.signalOrange to Icons.Rounded.Warning
        "error", "danger" -> syno.signalRed to Icons.Rounded.Error
        "success" -> syno.signalGreen to Icons.Rounded.CheckCircle
        else -> syno.signalBlue to Icons.Rounded.Info
    }

    SynoCard(
        containerColor = if (item.read) syno.cardInner else syno.card,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            SynoIconBadgeTile(
                icon = iconVec,
                tint = indicatorColor,
                size = 32.dp,
                cornerRadius = 9.dp,
                iconSize = 18.dp
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        fontWeight = if (item.read) FontWeight.Medium else FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = syno.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!item.read) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = syno.signalBlue,
                            modifier = Modifier.size(8.dp)
                        ) {}
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                val messageText = item.messages.joinToString(" ").ifBlank { item.displayTitle }
                Text(
                    text = messageText,
                    fontSize = 12.sp,
                    color = syno.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
