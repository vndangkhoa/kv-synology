package com.khoavo.kvsynology.presentation.notifications

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.domain.model.NotificationItem
import com.khoavo.kvsynology.presentation.adaptive.LocalBottomChromePadding
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.common.UiState
import com.khoavo.kvsynology.presentation.components.*
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel,
    onOpenDrawer: () -> Unit = {}
) {
    val notifState by viewModel.notificationsState.collectAsState()
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val bottomChromePadding = LocalBottomChromePadding.current
    val hPad = windowState.contentHorizontalPaddingDp.dp

    SynoAmbientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SynoScreenTopBar(
                title = "Trung tâm thông báo",
                subtitle = "Cảnh báo hệ thống, bảo mật & dịch vụ DSM",
                onOpenDrawer = onOpenDrawer,
                actions = {
                    IconButton(onClick = { viewModel.clearAll() }, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Rounded.ClearAll, contentDescription = "Xóa tất cả", tint = syno.textPrimary)
                    }
                }
            )

            Box(modifier = Modifier.weight(1f)) {
                when (val state = notifState) {
                    is UiState.Loading -> SynoStateLoading()
                    is UiState.Empty -> SynoStateEmpty(
                        message = "Không có thông báo mới",
                        icon = Icons.Rounded.NotificationsNone
                    )
                    is UiState.Error -> SynoStateError(message = state.message)
                    is UiState.Success -> {
                        if (state.data.isEmpty()) {
                            SynoStateEmpty(
                                message = "Không có thông báo mới",
                                icon = Icons.Rounded.NotificationsNone
                            )
                        } else {
                            SynoResponsiveContentContainer {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(start = hPad, end = hPad, top = 8.dp, bottom = bottomChromePadding + 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    adaptiveGridItems(
                                        items = state.data,
                                        columns = windowState.cardGridColumns
                                    ) { item ->
                                        NotificationCard(item = item)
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

@Composable
fun NotificationCard(item: NotificationItem) {
    val syno = SynoTheme.colors
    val (levelColor, levelIcon) = when (item.level.lowercase()) {
        "success" -> syno.signalGreen to Icons.Rounded.CheckCircle
        "warning" -> syno.signalOrange to Icons.Rounded.Warning
        "error", "danger" -> syno.signalRed to Icons.Rounded.Error
        else -> syno.signalBlue to Icons.Rounded.Info
    }

    SynoCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            SynoIconBadgeTile(
                icon = levelIcon,
                tint = levelColor,
                size = 36.dp,
                cornerRadius = 10.dp,
                iconSize = 20.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.displayTitle,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = syno.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (item.messages.isNotEmpty()) {
                    Text(
                        item.messages.joinToString("\n"),
                        fontSize = 13.sp,
                        color = syno.textSecondary,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                SynoStatusBadge(text = item.category.uppercase(), color = levelColor)
            }
        }
    }
}
