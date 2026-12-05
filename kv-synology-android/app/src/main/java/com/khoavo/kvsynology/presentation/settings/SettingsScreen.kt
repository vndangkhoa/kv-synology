package com.khoavo.kvsynology.presentation.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.BuildConfig
import com.khoavo.kvsynology.presentation.adaptive.LocalBottomChromePadding
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.common.UiState
import com.khoavo.kvsynology.presentation.components.*
import com.khoavo.kvsynology.presentation.i18n.LocalAppStrings
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onLogout: () -> Unit,
    onOpenDrawer: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val bottomChromePadding = LocalBottomChromePadding.current
    val hPad = windowState.contentHorizontalPaddingDp.dp

    val language by viewModel.language.collectAsState()
    val theme by viewModel.theme.collectAsState()
    val expMode by viewModel.experienceMode.collectAsState()
    val showAiBubble by viewModel.showAiBubble.collectAsState()
    val aiModel by viewModel.aiModel.collectAsState()
    val sessionIsDemo by viewModel.sessionIsDemo.collectAsState()
    val sessionHost by viewModel.sessionHost.collectAsState()
    val updateState by viewModel.updateState.collectAsState()

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showChangelogDialog by remember { mutableStateOf(false) }

    val sections: List<@Composable () -> Unit> = listOf(
        // 1. Appearance & Language (Grouped Apple System Settings Card)
        {
            SynoGroupedListSection(
                title = "Giao diện & Ngôn ngữ",
                footer = "Chọn ngôn ngữ hiển thị và giao diện Sáng / Tối đồng bộ với hệ thống."
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SynoIconBadgeTile(icon = Icons.Rounded.Translate, tint = syno.signalBlue)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(strings.languageSetting, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = syno.textPrimary)
                    }
                    SynoSegmentedControl(
                        items = listOf("Tiếng Việt", "English"),
                        selectedIndex = if (language == "en") 1 else 0,
                        onSelect = { idx -> viewModel.setLanguage(if (idx == 1) "en" else "vi") }
                    )

                    HorizontalDivider(color = syno.separator, thickness = 0.6.dp)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SynoIconBadgeTile(icon = Icons.Rounded.Palette, tint = syno.signalPurple)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(strings.themeSetting, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = syno.textPrimary)
                    }
                    val themeIndex = when (theme) {
                        "system" -> 1
                        "light" -> 2
                        else -> 0
                    }
                    SynoSegmentedControl(
                        items = listOf(strings.themeDark, strings.themeSystem, strings.themeLight),
                        selectedIndex = themeIndex,
                        onSelect = { idx ->
                            val target = when (idx) {
                                1 -> "system"
                                2 -> "light"
                                else -> "dark"
                            }
                            viewModel.setTheme(target)
                        }
                    )
                }
            }
        },
        // 2. Experience Mode & Session Status
        {
            val liveDemo = sessionIsDemo
            SynoGroupedListSection(
                title = "Chế độ & Phiên kết nối",
                footer = if (expMode == "beginner") strings.expBeginnerDesc else strings.expAdvancedDesc
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SynoIconBadgeTile(icon = Icons.Rounded.Tune, tint = syno.signalTeal)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(strings.experienceMode, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = syno.textPrimary)
                    }
                    SynoSegmentedControl(
                        items = listOf(
                            strings.expBeginner.substringBefore(" ("),
                            strings.expAdvanced.substringBefore(" (")
                        ),
                        selectedIndex = if (expMode == "beginner") 0 else 1,
                        onSelect = { idx -> viewModel.setExperienceMode(if (idx == 0) "beginner" else "advance") }
                    )
                }

                HorizontalDivider(color = syno.separator, thickness = 0.6.dp)

                SynoInsetRow(
                    title = "Trạng thái phiên làm việc",
                    subtitle = if (liveDemo == true) {
                        "Chế độ Demo mô phỏng. Đăng xuất để kết nối Synology NAS thật."
                    } else {
                        "Kết nối bảo mật trực tiếp với máy chủ Synology NAS."
                    },
                    icon = Icons.Rounded.Dns,
                    iconTint = when (liveDemo) {
                        true -> syno.signalOrange
                        false -> syno.signalGreen
                        null -> syno.textSecondary
                    },
                    showDivider = false,
                    trailingContent = {
                        SynoStatusBadge(
                            text = when (liveDemo) {
                                true -> "DEMO"
                                false -> if (sessionHost.isNotBlank()) sessionHost else "NAS THẬT"
                                null -> "Chưa kết nối"
                            },
                            color = when (liveDemo) {
                                true -> syno.signalOrange
                                false -> syno.signalGreen
                                null -> syno.textSecondary
                            }
                        )
                    }
                )
            }
        },
        // 3. Local AI Assistant
        {
            SynoGroupedListSection(
                title = "Trợ lý AI",
                footer = strings.aiLocalModeDesc
            ) {
                SynoInsetRow(
                    title = strings.aiChatBubbleToggle,
                    subtitle = strings.aiChatBubbleDesc,
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = syno.signalBlue,
                    showDivider = true,
                    onClick = { viewModel.setShowAiBubble(!showAiBubble) },
                    trailingContent = {
                        Switch(
                            checked = showAiBubble,
                            onCheckedChange = { viewModel.setShowAiBubble(it) }
                        )
                    }
                )
                SynoInsetRow(
                    title = strings.aiLocalMode,
                    subtitle = strings.aiLocalReady,
                    icon = Icons.Rounded.Memory,
                    iconTint = syno.signalGreen,
                    trailingText = aiModel,
                    showDivider = false
                )
            }
        },
        // 4. App Updates & Changelog
        {
            SynoGroupedListSection(
                title = "Cập nhật ứng dụng",
                footer = "Kiểm tra phiên bản APK mới nhất từ syno.vndns.net."
            ) {
                SynoInsetRow(
                    title = "Phiên bản hiện tại",
                    subtitle = "v${BuildConfig.VERSION_NAME}",
                    icon = Icons.Rounded.SystemUpdate,
                    iconTint = syno.signalGreen,
                    showDivider = true,
                    trailingContent = {
                        SynoStatusBadge(text = "v${BuildConfig.VERSION_NAME}", color = syno.signalGreen)
                    }
                )
                SynoInsetRow(
                    title = "Nhật ký thay đổi",
                    icon = Icons.Rounded.HistoryEdu,
                    iconTint = syno.signalOrange,
                    showChevron = true,
                    showDivider = true,
                    onClick = { showChangelogDialog = true }
                )
                SynoInsetRow(
                    title = "Tải APK trực tiếp",
                    subtitle = "syno.vndns.net",
                    icon = Icons.Rounded.Download,
                    iconTint = syno.signalBlue,
                    showChevron = true,
                    showDivider = true,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SettingsViewModel.DIRECT_APK_URL)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }
                    }
                )
                Box(modifier = Modifier.padding(14.dp)) {
                    Button(
                        onClick = { viewModel.checkForUpdate() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White),
                        enabled = updateState !is UiState.Loading
                    ) {
                        if (updateState is UiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Đang kiểm tra...", fontSize = 14.sp)
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kiểm tra cập nhật", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
        // 5. About & Ecosystem Links
        {
            SynoGroupedListSection(
                title = "Thông tin & Hỗ trợ",
                footer = "KV Synology Manager • Hỗ trợ Mobile, Foldable, Tablet & Desktop."
            ) {
                SynoInsetRow(
                    title = "KV Synology Manager",
                    subtitle = "v${BuildConfig.VERSION_NAME}",
                    icon = Icons.Rounded.Info,
                    iconTint = syno.signalBlue,
                    showDivider = true
                )
                SynoInsetRow(
                    title = "Cổng ứng dụng KV (Portal)",
                    subtitle = "https://syno.vndns.net",
                    icon = Icons.Rounded.Public,
                    iconTint = syno.signalTeal,
                    showChevron = true,
                    showDivider = true,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://syno.vndns.net")).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }
                    }
                )
                SynoInsetRow(
                    title = "Facebook Fanpage",
                    subtitle = "fb.com/syno.vndns.net",
                    icon = Icons.Rounded.ThumbUp,
                    iconTint = syno.signalBlue,
                    showChevron = true,
                    showDivider = false,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://fb.com/syno.vndns.net")).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }
                    }
                )
            }
        }
    )

    SynoAmbientBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            SynoScreenTopBar(
                title = strings.systemSettings,
                subtitle = "Giao diện, ngôn ngữ, chế độ & cập nhật ứng dụng",
                onOpenDrawer = onOpenDrawer
            )

            SynoResponsiveContentContainer(
                modifier = Modifier.weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = hPad, end = hPad, top = 8.dp, bottom = bottomChromePadding + 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    adaptiveGridItems(
                        items = sections,
                        columns = windowState.cardGridColumns.coerceAtMost(2)
                    ) { renderSection ->
                        renderSection()
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        SynoGroupedListSection {
                            SynoInsetRow(
                                title = strings.logout,
                                icon = Icons.Rounded.Logout,
                                iconTint = syno.signalRed,
                                titleColor = syno.signalRed,
                                showDivider = false,
                                onClick = { showLogoutDialog = true }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = syno.chromeElevated,
            title = { Text(strings.logoutConfirmTitle, color = syno.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(strings.logoutConfirmMsg, color = syno.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.logout {
                            showLogoutDialog = false
                            onLogout()
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = syno.signalRed, contentColor = Color.White)
                ) {
                    Text(strings.logout)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLogoutDialog = false },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    when (val state = updateState) {
        is UiState.Success -> {
            val info = state.data
            AlertDialog(
                onDismissRequest = { viewModel.dismissUpdateDialog() },
                containerColor = syno.chromeElevated,
                icon = {
                    Icon(
                        if (info.isUpdateAvailable) Icons.Rounded.NewReleases else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (info.isUpdateAvailable) syno.signalOrange else syno.signalGreen,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        text = if (info.isUpdateAvailable) "Đã có bản cập nhật mới!" else "Phiên bản mới nhất",
                        fontWeight = FontWeight.Bold,
                        color = syno.textPrimary
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Phiên bản hiện tại:", fontSize = 13.sp, color = syno.textSecondary)
                            Text("v${info.currentVersion}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = syno.textPrimary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bản mới nhất:", fontSize = 13.sp, color = syno.textSecondary)
                            Text("v${info.latestVersion}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (info.isUpdateAvailable) syno.signalOrange else syno.signalGreen)
                        }
                        if (info.releaseDate.isNotBlank()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ngày phát hành:", fontSize = 13.sp, color = syno.textSecondary)
                                Text(info.releaseDate, fontSize = 12.sp, color = syno.textPrimary)
                            }
                        }
                        HorizontalDivider(color = syno.separator)
                        Text("Điểm nổi bật trong bản v${info.latestVersion}:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = syno.textPrimary)
                        val latestNotes = info.changelog.firstOrNull()?.highlights ?: emptyList()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            latestNotes.take(4).forEach { note ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("•", color = syno.accentBright, fontWeight = FontWeight.Bold)
                                    Text(note, fontSize = 12.sp, color = syno.textSecondary, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val targetUrl = if (info.isUpdateAvailable) info.apkDownloadUrl else info.packagePortalUrl
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(intent) }
                            viewModel.dismissUpdateDialog()
                        },
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (info.isUpdateAvailable) syno.signalOrange else syno.accent,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (info.isUpdateAvailable) "Tải bản mới" else "Mở trang tải")
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { viewModel.dismissUpdateDialog() },
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Text("Đóng")
                    }
                }
            )
        }
        is UiState.Error -> {
            AlertDialog(
                onDismissRequest = { viewModel.dismissUpdateDialog() },
                containerColor = syno.chromeElevated,
                icon = { Icon(Icons.Rounded.Warning, contentDescription = null, tint = syno.signalRed) },
                title = { Text("Lỗi kiểm tra cập nhật", color = syno.textPrimary) },
                text = { Text(state.message, color = syno.textSecondary) },
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissUpdateDialog() },
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) { Text("Đóng") }
                }
            )
        }
        else -> {}
    }

    if (showChangelogDialog) {
        AlertDialog(
            onDismissRequest = { showChangelogDialog = false },
            containerColor = syno.chromeElevated,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.HistoryEdu, contentDescription = null, tint = syno.accentBright, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Nhật ký thay đổi", fontWeight = FontWeight.Bold, color = syno.textPrimary)
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(viewModel.changelogs) { ver ->
                        SynoCard(containerColor = syno.cardInner, contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Phiên bản v${ver.version}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = syno.accentBright
                                )
                                Text(
                                    text = ver.releaseDate,
                                    fontSize = 11.sp,
                                    color = syno.textSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = syno.separator)
                            Spacer(modifier = Modifier.height(6.dp))
                            ver.highlights.forEach { h ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 2.dp)) {
                                    Text("✓", fontSize = 12.sp, color = syno.signalGreen, fontWeight = FontWeight.Bold)
                                    Text(h, fontSize = 12.sp, lineHeight = 17.sp, color = syno.textPrimary)
                                }
                            }
                            if (ver.details.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                ver.details.forEach { d ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 1.dp)) {
                                        Text("–", fontSize = 12.sp, color = syno.textSecondary)
                                        Text(d, fontSize = 12.sp, color = syno.textSecondary, lineHeight = 16.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showChangelogDialog = false },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White)
                ) {
                    Text("Đóng")
                }
            }
        )
    }
}
