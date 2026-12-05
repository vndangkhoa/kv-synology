package com.khoavo.kvsynology.presentation.terminal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.presentation.adaptive.LocalBottomChromePadding
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.components.SynoAmbientBackground
import com.khoavo.kvsynology.presentation.components.SynoScreenTopBar
import com.khoavo.kvsynology.presentation.components.synoOutlinedTextFieldColors
import com.khoavo.kvsynology.presentation.i18n.LocalAppStrings
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun TerminalScreen(
    viewModel: TerminalViewModel,
    onOpenDrawer: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val bottomChromePadding = LocalBottomChromePadding.current
    val lines by viewModel.outputLines.collectAsState()
    val sshStatus by viewModel.sshStatus.collectAsState()
    var inputCmd by remember { mutableStateOf("") }
    var showSshDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.size - 1)
        }
    }

    val quickCommands = remember {
        listOf("ls", "ls -la", "pwd", "whoami", "id", "hostname", "uptime", "docker ps", "df -h", "free -m", "ps", "uname -a", "cat /etc/os-release", "clear")
    }

    SynoAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            SynoScreenTopBar(
                title = strings.dsmTerminal,
                onOpenDrawer = onOpenDrawer
            )

            SshStatusBar(
                status = sshStatus,
                onConnectClick = { showSshDialog = true }
            )

            // Upper console pane (respects Tabletop hinge height)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(syno.terminalBg)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(lines) { line ->
                    val isPrompt = line.matches(Regex("^\\S+@\\S+:.+\\$ .*"))
                    Text(
                        text = line,
                        color = if (isPrompt) syno.terminalPrompt else syno.terminalText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }

            if (windowState.isTabletop && windowState.hingeHeightDp > 0f) {
                Spacer(modifier = Modifier.height(windowState.hingeHeightDp.dp))
            }

            // Quick Command Chips + Input Bar (clears floating bottom bar cleanly)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = syno.terminalToolbarBg
            ) {
                Column(modifier = Modifier.padding(bottom = bottomChromePadding)) {
                    HorizontalDivider(color = syno.separator, thickness = 0.6.dp)
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(quickCommands) { cmd ->
                            Surface(
                                onClick = { viewModel.executeCommand(cmd) },
                                shape = RoundedCornerShape(10.dp),
                                color = syno.cardInner,
                                border = BorderStroke(0.6.dp, syno.separator),
                                modifier = Modifier.heightIn(min = 38.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = cmd,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = syno.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputCmd,
                            onValueChange = { inputCmd = it },
                            placeholder = { Text(strings.typeCommand, fontSize = 13.sp, color = syno.textTertiary) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = syno.terminalText,
                                unfocusedTextColor = syno.terminalText,
                                focusedContainerColor = syno.terminalBg,
                                unfocusedContainerColor = syno.terminalBg,
                                focusedBorderColor = syno.terminalPrompt,
                                unfocusedBorderColor = syno.borderStrong
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (inputCmd.isNotBlank()) {
                                    viewModel.executeCommand(inputCmd)
                                    inputCmd = ""
                                }
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(syno.terminalPrompt.copy(alpha = 0.18f))
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = strings.sendCommand, tint = syno.terminalPrompt)
                        }
                    }
                }
            }
        }
    }

    if (showSshDialog) {
        SshConnectDialog(
            initialPort = viewModel.sshPort,
            title = strings.sshDialogTitle,
            passwordLabel = strings.sshPasswordLabel,
            portLabel = strings.sshPortLabel,
            connectLabel = strings.sshConnectBtn,
            cancelLabel = strings.close,
            onDismiss = { showSshDialog = false },
            onConfirm = { password, port ->
                viewModel.connectWithPassword(password, port)
                showSshDialog = false
            }
        )
    }
}

@Composable
private fun SshStatusBar(
    status: SshStatus,
    onConnectClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    val (dotColor, text) = when (status) {
        SshStatus.Checking -> syno.textTertiary to strings.sshChecking
        SshStatus.Demo -> syno.signalPurple to strings.sshDemo
        is SshStatus.Connected -> syno.signalGreen to "${strings.sshConnected}: ${status.user}@${status.host}:${status.port}"
        SshStatus.AuthRequired -> syno.signalOrange to "${strings.sshAuthRequired} — ${strings.sshEnableHint}"
        is SshStatus.Unavailable -> syno.signalRed to "${strings.sshUnavailable}: ${status.reason}"
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = syno.terminalToolbarBg
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    color = syno.textPrimary,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f),
                    maxLines = 2
                )
                if (status !is SshStatus.Connected && status !is SshStatus.Demo) {
                    IconButton(onClick = onConnectClick, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Rounded.Key, contentDescription = "SSH", tint = syno.terminalPrompt)
                    }
                }
            }
            HorizontalDivider(color = syno.separator, thickness = 0.6.dp)
        }
    }
}

@Composable
private fun SshConnectDialog(
    initialPort: Int,
    title: String,
    passwordLabel: String,
    portLabel: String,
    connectLabel: String,
    cancelLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    val syno = SynoTheme.colors
    val fieldColors = synoOutlinedTextFieldColors()
    var password by remember { mutableStateOf("") }
    var portText by remember { mutableStateOf(initialPort.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = syno.chromeElevated,
        title = { Text(title, fontWeight = FontWeight.Bold, color = syno.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = { Text(passwordLabel) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = portText,
                    onValueChange = { portText = it; error = null },
                    label = { Text(portLabel) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = syno.signalRed, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val port = portText.toIntOrNull()
                    when {
                        password.isBlank() -> error = passwordLabel
                        port == null || port !in 1..65535 -> error = "$portLabel (1-65535)"
                        else -> onConfirm(password, port)
                    }
                },
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White)
            ) {
                Text(connectLabel)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = CircleShape, modifier = Modifier.heightIn(min = 44.dp)) { Text(cancelLabel) }
        }
    )
}
