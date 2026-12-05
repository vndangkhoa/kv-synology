package com.khoavo.kvsynology.presentation.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.domain.model.ConnectionConfig
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.common.UiState
import com.khoavo.kvsynology.presentation.components.*
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit
) {
    val host by viewModel.host.collectAsState()
    val port by viewModel.port.collectAsState()
    val https by viewModel.https.collectAsState()
    val account by viewModel.account.collectAsState()
    val password by viewModel.password.collectAsState()
    val otp by viewModel.otp.collectAsState()
    val ignoreCert by viewModel.ignoreCert.collectAsState()
    val isDemo by viewModel.isDemo.collectAsState()
    val rememberLogin by viewModel.rememberLogin.collectAsState()
    val saveFeedback by viewModel.saveFeedback.collectAsState()

    val loginState by viewModel.loginState.collectAsState()
    val profiles by viewModel.savedProfiles.collectAsState()

    var showPassword by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current

    LaunchedEffect(saveFeedback) {
        saveFeedback?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeSaveFeedback()
        }
    }

    LaunchedEffect(loginState) {
        if (loginState is UiState.Success) {
            onLoginSuccess()
        }
    }

    SynoAmbientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            if (windowState.isTwoPane) {
                val hingeGap = if (windowState.isBook && windowState.hingeWidthDp > 0f) {
                    windowState.hingeWidthDp.dp + 16.dp
                } else {
                    28.dp
                }
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1240.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = windowState.contentHorizontalPaddingDp.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Hero Pane
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        SynoBrandMark(size = 64.dp)
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "KV Synology",
                            style = SynoDisplay01.copy(color = syno.textPrimary)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Quản trị Synology DSM trên điện thoại, màn hình gập, máy tính bảng và desktop.",
                            style = SynoSubtitle01.copy(color = syno.textSecondary, lineHeight = 22.sp)
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        SynoGroupedListSection {
                            LoginFeatureRow(
                                icon = Icons.Rounded.Speed,
                                tint = syno.signalBlue,
                                text = "CPU, RAM, Nhiệt độ & S.M.A.R.T thời gian thực",
                                showDivider = true
                            )
                            LoginFeatureRow(
                                icon = Icons.Rounded.FolderOpen,
                                tint = syno.signalOrange,
                                text = "File Station: Video, Nhạc, Ảnh & Sửa mã nguồn",
                                showDivider = true
                            )
                            LoginFeatureRow(
                                icon = Icons.Rounded.Layers,
                                tint = syno.signalTeal,
                                text = "Container Manager (Docker) & Download Station",
                                showDivider = true
                            )
                            LoginFeatureRow(
                                icon = Icons.Rounded.Terminal,
                                tint = syno.signalPurple,
                                text = "Tường lửa, Reverse Proxy, SSH & Trợ lý AI",
                                showDivider = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(hingeGap))

                    // Right Form Pane
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 480.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            LoginFormCard(
                                host = host,
                                port = port,
                                https = https,
                                account = account,
                                password = password,
                                otp = otp,
                                ignoreCert = ignoreCert,
                                isDemo = isDemo,
                                rememberLogin = rememberLogin,
                                showPassword = showPassword,
                                loginState = loginState,
                                profiles = profiles,
                                onToggleShowPassword = { showPassword = !showPassword },
                                onRequestClearAll = { showClearAllDialog = true },
                                viewModel = viewModel
                            )
                        }
                    }
                }
            } else {
                // Compact Mobile Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    SynoBrandMark(size = 50.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "KV Synology",
                        style = SynoDisplay01.copy(fontSize = 30.sp, lineHeight = 36.sp, color = syno.textPrimary)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Kết nối máy chủ Synology DSM",
                        style = SynoSubtitle01.copy(color = syno.textSecondary)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 480.dp)
                    ) {
                        LoginFormCard(
                            host = host,
                            port = port,
                            https = https,
                            account = account,
                            password = password,
                            otp = otp,
                            ignoreCert = ignoreCert,
                            isDemo = isDemo,
                            rememberLogin = rememberLogin,
                            showPassword = showPassword,
                            loginState = loginState,
                            profiles = profiles,
                            onToggleShowPassword = { showPassword = !showPassword },
                            onRequestClearAll = { showClearAllDialog = true },
                            viewModel = viewModel
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }

    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            containerColor = syno.chromeElevated,
            title = { Text("Xóa toàn bộ máy chủ đã lưu?", fontWeight = FontWeight.Bold, color = syno.textPrimary) },
            text = { Text("Thao tác này sẽ xóa tất cả danh sách máy chủ và thông tin đăng nhập đã lưu khỏi thiết bị.", color = syno.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllSavedLogins()
                        showClearAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = syno.signalRed, contentColor = Color.White),
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("Xóa tất cả", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showClearAllDialog = false },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun LoginFeatureRow(
    icon: ImageVector,
    tint: Color,
    text: String,
    showDivider: Boolean
) {
    val syno = SynoTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SynoIconBadgeTile(icon = icon, tint = tint, size = 30.dp, iconSize = 17.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = syno.textPrimary
            )
        }
        if (showDivider) {
            HorizontalDivider(
                color = syno.separator,
                thickness = 0.6.dp,
                modifier = Modifier.padding(start = 56.dp)
            )
        }
    }
}

@Composable
private fun LoginFormCard(
    host: String,
    port: String,
    https: Boolean,
    account: String,
    password: String,
    otp: String,
    ignoreCert: Boolean,
    isDemo: Boolean,
    rememberLogin: Boolean,
    showPassword: Boolean,
    loginState: UiState<*>,
    profiles: List<ConnectionConfig>,
    onToggleShowPassword: () -> Unit,
    onRequestClearAll: () -> Unit,
    viewModel: LoginViewModel
) {
    val syno = SynoTheme.colors
    val fieldColors = synoOutlinedTextFieldColors()

    SynoCard(contentPadding = PaddingValues(18.dp)) {
        if (loginState is UiState.Error) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = syno.signalRed.copy(alpha = 0.14f),
                border = BorderStroke(0.8.dp, syno.signalRed.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = "Lỗi",
                        tint = syno.signalRed
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = loginState.message,
                        color = syno.textPrimary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (profiles.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Máy chủ đã lưu (${profiles.size})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = syno.textPrimary
                )
                TextButton(
                    onClick = onRequestClearAll,
                    modifier = Modifier.heightIn(min = 44.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = syno.signalRed
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Xóa tất cả", fontSize = 13.sp, color = syno.signalRed)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(profiles) { prof ->
                    val selected = host == prof.host
                    Surface(
                        onClick = { viewModel.selectProfile(prof) },
                        shape = CircleShape,
                        color = if (selected) syno.accentDim else syno.chipUnselectedBg,
                        border = BorderStroke(0.8.dp, if (selected) syno.accentBright else syno.separator),
                        modifier = Modifier.heightIn(min = 40.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = prof.host,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) syno.accentBright else syno.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { viewModel.deleteProfile(prof) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Xóa máy chủ",
                                    tint = syno.textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = host,
            onValueChange = { viewModel.host.value = it },
            label = { Text("Địa chỉ NAS hoặc QuickConnect ID") },
            leadingIcon = { Icon(Icons.Rounded.Lan, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = port,
                onValueChange = { viewModel.port.value = it },
                label = { Text("Cổng") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp)
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                color = syno.cardInner,
                border = BorderStroke(0.6.dp, syno.separator)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            val next = !https
                            viewModel.https.value = next
                            if (port == "5000" && next) viewModel.port.value = "5001"
                            if (port == "5001" && !next) viewModel.port.value = "5000"
                        }
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("HTTPS", fontWeight = FontWeight.SemiBold, color = syno.textPrimary, fontSize = 14.sp)
                    Switch(
                        checked = https,
                        onCheckedChange = {
                            viewModel.https.value = it
                            if (port == "5000" && it) viewModel.port.value = "5001"
                            if (port == "5001" && !it) viewModel.port.value = "5000"
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = account,
            onValueChange = { viewModel.account.value = it },
            label = { Text("Tài khoản DSM") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { viewModel.password.value = it },
            label = { Text("Mật khẩu") },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = onToggleShowPassword, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (showPassword) "Ẩn mật khẩu" else "Hiện mật khẩu"
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = otp,
            onValueChange = { viewModel.otp.value = it },
            label = { Text("Mã 2FA / OTP (nếu có)") },
            leadingIcon = { Icon(Icons.Rounded.VpnKey, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Grouped Apple-style Toggle Options
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = syno.cardInner,
            border = BorderStroke(0.5.dp, syno.separator),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                LoginSwitchRow(
                    title = "Ghi nhớ đăng nhập",
                    checked = rememberLogin,
                    onCheckedChange = { viewModel.rememberLogin.value = it },
                    showDivider = true
                )
                LoginSwitchRow(
                    title = "Bỏ qua lỗi chứng chỉ SSL tự ký",
                    checked = ignoreCert,
                    onCheckedChange = { viewModel.ignoreCert.value = it },
                    showDivider = true
                )
                LoginSwitchRow(
                    title = "Chế độ dùng thử Offline (Demo)",
                    checked = isDemo,
                    accentColor = syno.signalGreen,
                    onCheckedChange = { viewModel.isDemo.value = it },
                    showDivider = false
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.saveCurrentProfile() },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = CircleShape,
                border = BorderStroke(0.8.dp, syno.borderStrong),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp), tint = syno.textPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Lưu máy chủ", fontSize = 13.sp, color = syno.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            OutlinedButton(
                onClick = { viewModel.clearForm() },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = CircleShape,
                border = BorderStroke(0.8.dp, syno.borderStrong),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.ClearAll, contentDescription = null, modifier = Modifier.size(16.dp), tint = syno.textPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Xóa form", fontSize = 13.sp, color = syno.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { viewModel.login() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDemo) syno.signalGreen else syno.accent,
                contentColor = Color.White
            ),
            enabled = loginState !is UiState.Loading
        ) {
            if (loginState is UiState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = if (isDemo) "Bắt đầu trải nghiệm Demo" else "Kết nối vào Synology NAS",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun LoginSwitchRow(
    title: String,
    checked: Boolean,
    accentColor: Color? = null,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean
) {
    val syno = SynoTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = if (checked && accentColor != null) FontWeight.SemiBold else FontWeight.Medium,
                color = if (checked && accentColor != null) accentColor else syno.textPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
        if (showDivider) {
            HorizontalDivider(
                color = syno.separator,
                thickness = 0.6.dp,
                modifier = Modifier.padding(start = 14.dp)
            )
        }
    }
}
