package com.khoavo.kvsynology.presentation.download

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.domain.model.DownloadTask
import com.khoavo.kvsynology.domain.model.DownloadTaskStatus
import com.khoavo.kvsynology.presentation.adaptive.LocalBottomChromePadding
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.common.UiState
import com.khoavo.kvsynology.presentation.components.*
import com.khoavo.kvsynology.presentation.i18n.LocalAppStrings
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun DownloadScreen(
    viewModel: DownloadViewModel,
    onOpenDrawer: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val bottomChromePadding = LocalBottomChromePadding.current
    val hPad = windowState.contentHorizontalPaddingDp.dp

    val tasksState by viewModel.tasksState.collectAsState()
    val filterStatus by viewModel.filterStatus.collectAsState()

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var newTaskUrl by remember { mutableStateOf("") }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var inspectedTask by remember { mutableStateOf<DownloadTask?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val name = it.lastPathSegment?.substringAfterLast("/") ?: "torrent_file.torrent"
            selectedFileName = name
            newTaskUrl = it.toString()
        }
    }

    val filterOptions = listOf(
        null to strings.all,
        DownloadTaskStatus.DOWNLOADING to strings.downloading,
        DownloadTaskStatus.PAUSED to strings.paused,
        DownloadTaskStatus.FINISHED to strings.finished
    )
    val selectedIdx = filterOptions.indexOfFirst { it.first == filterStatus }.coerceAtLeast(0)

    SynoAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                SynoScreenTopBar(
                    title = strings.downloadStation,
                    subtitle = "Quản lý tác vụ tải torrent, HTTP & magnet",
                    onOpenDrawer = onOpenDrawer,
                    actions = {
                        IconButton(onClick = { showAddTaskDialog = true }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = strings.addDownloadTask, tint = syno.accentBright)
                        }
                        IconButton(onClick = { viewModel.loadTasks() }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = strings.refresh, tint = syno.textPrimary)
                        }
                    }
                )

                SynoResponsiveContentContainer {
                    Box(modifier = Modifier.padding(horizontal = hPad, vertical = 6.dp)) {
                        SynoSegmentedControl(
                            items = filterOptions.map { it.second },
                            selectedIndex = selectedIdx,
                            onSelect = { idx -> viewModel.setFilter(filterOptions[idx].first) }
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (val state = tasksState) {
                        is UiState.Loading -> SynoStateLoading()
                        is UiState.Empty -> SynoStateEmpty(
                            message = "Không có tác vụ tải xuống nào",
                            icon = Icons.Rounded.Download
                        )
                        is UiState.Error -> SynoStateError(
                            message = state.message,
                            onRetry = { viewModel.loadTasks() }
                        )
                        is UiState.Success -> {
                            val filtered = state.data.filter {
                                filterStatus == null || it.status == filterStatus
                            }
                            if (filtered.isEmpty()) {
                                SynoStateEmpty(
                                    message = "Không có tác vụ khớp bộ lọc",
                                    icon = Icons.Rounded.DownloadDone
                                )
                            } else {
                                SynoResponsiveContentContainer {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(start = hPad, end = hPad, top = 8.dp, bottom = bottomChromePadding + 84.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        adaptiveGridItems(
                                            items = filtered,
                                            columns = windowState.cardGridColumns
                                        ) { task ->
                                            DownloadTaskCard(
                                                task = task,
                                                onPause = { viewModel.toggleTask(task.id, "pause") },
                                                onResume = { viewModel.toggleTask(task.id, "resume") },
                                                onDelete = { viewModel.toggleTask(task.id, "delete") },
                                                onViewFile = { inspectedTask = task }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showAddTaskDialog = true },
                shape = CircleShape,
                containerColor = syno.accent,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = bottomChromePadding + 14.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.addDownloadTask)
            }
        }
    }

    if (showAddTaskDialog) {
        val fieldColors = synoOutlinedTextFieldColors()
        AlertDialog(
            onDismissRequest = {
                showAddTaskDialog = false
                selectedFileName = null
                newTaskUrl = ""
            },
            containerColor = syno.chromeElevated,
            title = { Text(strings.addDownloadTask, fontWeight = FontWeight.Bold, color = syno.textPrimary) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = newTaskUrl,
                        onValueChange = {
                            newTaskUrl = it
                            selectedFileName = null
                        },
                        label = { Text(strings.enterUrlOrMagnet) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 3
                    )

                    if (selectedFileName != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = syno.accentDim,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AttachFile, contentDescription = null, tint = syno.accentBright)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Đã chọn tệp: $selectedFileName",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = syno.accentBright
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { filePickerLauncher.launch("*/*") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.selectTorrentFile)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTaskUrl.isNotBlank()) {
                            viewModel.addTask(newTaskUrl.trim())
                            newTaskUrl = ""
                            selectedFileName = null
                            showAddTaskDialog = false
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White)
                ) {
                    Text(strings.startDownload)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showAddTaskDialog = false
                        selectedFileName = null
                        newTaskUrl = ""
                    },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    inspectedTask?.let { task ->
        CompletedFileDetailDialog(
            task = task,
            onDismiss = { inspectedTask = null }
        )
    }
}

@Composable
fun CompletedFileDetailDialog(
    task: DownloadTask,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val destinationFolder = task.destination ?: "/volume1/downloads"
    val fullFilePath = if (destinationFolder.endsWith("/")) "$destinationFolder${task.title}" else "$destinationFolder/${task.title}"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = syno.chromeElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = syno.signalGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.completedFileTitle, fontWeight = FontWeight.Bold, color = syno.textPrimary)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(task.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = syno.textPrimary)

                SynoCard(containerColor = syno.cardInner, contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.fileSize, fontSize = 13.sp, color = syno.textSecondary)
                        Text("${(task.size / (1024 * 1024))} MB", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = syno.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.status + ":", fontSize = 13.sp, color = syno.textSecondary)
                        Text("${strings.finished} (100%)", fontSize = 13.sp, color = syno.signalGreen, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.fileType, fontSize = 13.sp, color = syno.textSecondary)
                        Text(task.type.uppercase(), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = syno.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = syno.separator)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(strings.storageLocation, fontSize = 12.sp, color = syno.textSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(fullFilePath, fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = syno.textPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(fullFilePath))
                    Toast.makeText(context, "${strings.copied}: $fullFilePath", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.copyPath)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = CircleShape, modifier = Modifier.heightIn(min = 44.dp)) {
                Text(strings.close)
            }
        }
    )
}

@Composable
fun DownloadTaskCard(
    task: DownloadTask,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onDelete: () -> Unit,
    onViewFile: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    val statusColor = when (task.status) {
        DownloadTaskStatus.DOWNLOADING -> syno.signalBlue
        DownloadTaskStatus.FINISHED -> syno.signalGreen
        DownloadTaskStatus.ERROR -> syno.signalRed
        else -> syno.textSecondary
    }
    val statusIcon = when (task.status) {
        DownloadTaskStatus.DOWNLOADING -> Icons.Rounded.Downloading
        DownloadTaskStatus.FINISHED -> Icons.Rounded.CheckCircle
        DownloadTaskStatus.ERROR -> Icons.Rounded.Error
        else -> Icons.Rounded.PauseCircle
    }
    val statusText = when (task.status) {
        DownloadTaskStatus.DOWNLOADING -> strings.downloading
        DownloadTaskStatus.FINISHED -> strings.finished
        DownloadTaskStatus.PAUSED -> strings.paused
        else -> task.status.name
    }

    SynoCard(contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = syno.textPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            SynoStatusBadge(text = statusText, color = statusColor, icon = statusIcon)
        }

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { (task.progress / 100f).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 8.dp)
                .height(6.dp)
                .clip(CircleShape),
            color = statusColor,
            trackColor = syno.cardInner
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${task.progress.toInt()}% • ${(task.size / (1024 * 1024))} MB",
                style = SynoCaption02.copy(
                    color = syno.textSecondary,
                    fontFeatureSettings = "tnum"
                )
            )
            if (task.status == DownloadTaskStatus.DOWNLOADING) {
                Text(
                    text = "↓ ${task.downloadSpeed / 1024} KB/s",
                    style = SynoCaption02.copy(
                        color = syno.signalBlue,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = syno.separator, thickness = 0.6.dp, modifier = Modifier.padding(end = 8.dp))
        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (task.status == DownloadTaskStatus.FINISHED) {
                TextButton(
                    onClick = onViewFile,
                    modifier = Modifier.heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = syno.signalGreen)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.viewCompletedFile, fontSize = 13.sp, color = syno.signalGreen, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Row {
                if (task.status == DownloadTaskStatus.DOWNLOADING) {
                    IconButton(onClick = onPause, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Rounded.Pause, contentDescription = strings.paused, tint = syno.textPrimary)
                    }
                } else if (task.status == DownloadTaskStatus.PAUSED) {
                    IconButton(onClick = onResume, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Tiếp tục", tint = syno.signalGreen)
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = syno.signalRed)
                }
            }
        }
    }
}
