package com.khoavo.kvsynology.presentation.files

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.domain.model.FileItem
import com.khoavo.kvsynology.presentation.adaptive.LocalBottomChromePadding
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.common.UiState
import com.khoavo.kvsynology.presentation.components.*
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun FileStationScreen(
    viewModel: FileStationViewModel,
    onOpenDrawer: () -> Unit = {}
) {
    val context = LocalContext.current
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val bottomChromePadding = LocalBottomChromePadding.current
    val hPad = windowState.contentHorizontalPaddingDp.dp
    val snackbarHostState = remember { SnackbarHostState() }

    val currentPath by viewModel.currentPath.collectAsState()
    val filesState by viewModel.filesState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFile by viewModel.selectedPreviewFile.collectAsState()
    val shareLink by viewModel.createdShareLink.collectAsState()
    val clipboard by viewModel.clipboard.collectAsState()
    val editingFile by viewModel.editingFile.collectAsState()
    val editingContent by viewModel.editingContent.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    var itemToRename by remember { mutableStateOf<FileItem?>(null) }
    var renameText by remember { mutableStateOf("") }

    var itemToDelete by remember { mutableStateOf<FileItem?>(null) }

    LaunchedEffect(Unit) {
        viewModel.userMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    SynoAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                SynoScreenTopBar(
                    title = "File Station",
                    subtitle = "Duyệt tệp, phát đa phương tiện & chỉnh sửa cấu hình",
                    onOpenDrawer = onOpenDrawer,
                    actions = {
                        if (clipboard != null) {
                            IconButton(onClick = { viewModel.pasteClipboard() }, modifier = Modifier.size(44.dp)) {
                                Icon(Icons.Rounded.ContentPaste, contentDescription = "Dán vào đây", tint = syno.accentBright)
                            }
                        }
                        IconButton(onClick = { showCreateFolderDialog = true }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.CreateNewFolder, contentDescription = "Tạo thư mục", tint = syno.textPrimary)
                        }
                        IconButton(onClick = { viewModel.loadDirectory(currentPath) }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Tải lại", tint = syno.textPrimary)
                        }
                    }
                )

                SynoResponsiveContentContainer(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Interactive Apple Files.app Breadcrumb Bar
                        val segments = remember(currentPath) {
                            currentPath.split("/").filter { it.isNotBlank() }
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = hPad)
                                .border(0.5.dp, syno.separator, RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp),
                            color = syno.cardInner
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (currentPath != "/" && currentPath.isNotEmpty()) {
                                    IconButton(
                                        onClick = { viewModel.navigateUp() },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Lên thư mục cha",
                                            tint = syno.accentBright,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier.size(40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.FolderOpen,
                                            contentDescription = null,
                                            tint = syno.signalOrange,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                LazyRow(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    item {
                                        Surface(
                                            onClick = { viewModel.loadDirectory("/") },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (segments.isEmpty()) syno.accentDim else Color.Transparent,
                                            modifier = Modifier.heightIn(min = 36.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "NAS",
                                                    fontSize = 13.sp,
                                                    fontWeight = if (segments.isEmpty()) FontWeight.SemiBold else FontWeight.Medium,
                                                    color = if (segments.isEmpty()) syno.accentBright else syno.textSecondary
                                                )
                                            }
                                        }
                                    }
                                    itemsIndexed(segments) { idx, seg ->
                                        val isLast = idx == segments.lastIndex
                                        val targetPath = "/" + segments.take(idx + 1).joinToString("/")
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = syno.textTertiary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Surface(
                                                onClick = { if (!isLast) viewModel.loadDirectory(targetPath) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isLast) syno.accentDim else Color.Transparent,
                                                modifier = Modifier.heightIn(min = 36.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = seg,
                                                        fontSize = 13.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = if (isLast) FontWeight.SemiBold else FontWeight.Medium,
                                                        color = if (isLast) syno.accentBright else syno.textPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        SynoSearchBar(
                            value = searchQuery,
                            onValueChange = { viewModel.setSearch(it) },
                            placeholder = "Tìm kiếm tệp trong thư mục...",
                            modifier = Modifier.padding(horizontal = hPad)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(modifier = Modifier.weight(1f)) {
                            when (val state = filesState) {
                                is UiState.Loading -> SynoStateLoading()
                                is UiState.Empty -> SynoStateEmpty(
                                    message = "Thư mục trống",
                                    icon = Icons.Rounded.FolderOff
                                )
                                is UiState.Error -> SynoStateError(
                                    message = state.message,
                                    onRetry = { viewModel.loadDirectory(currentPath) }
                                )
                                is UiState.Success -> {
                                    val filtered = state.data.filter {
                                        if (searchQuery.isBlank()) true else it.name.contains(searchQuery, ignoreCase = true)
                                    }

                                    if (filtered.isEmpty()) {
                                        SynoStateEmpty(
                                            message = "Không tìm thấy tệp phù hợp",
                                            icon = Icons.Rounded.SearchOff
                                        )
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize(),
                                            contentPadding = PaddingValues(start = hPad, end = hPad, top = 6.dp, bottom = bottomChromePadding + 84.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            adaptiveGridItems(
                                                items = filtered,
                                                columns = windowState.cardGridColumns
                                            ) { file ->
                                                FileRowItem(
                                                    file = file,
                                                    onClick = { viewModel.navigateInto(file) },
                                                    onDownload = { viewModel.downloadFile(context, file) },
                                                    onEdit = if (!file.isdir) { { viewModel.startEditing(file) } } else null,
                                                    onCut = { viewModel.cutItem(file) },
                                                    onCopy = { viewModel.copyItem(file) },
                                                    onShareLink = { viewModel.createShareLink(file) },
                                                    onRename = {
                                                        itemToRename = file
                                                        renameText = file.name
                                                    },
                                                    onDelete = { itemToDelete = file }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (clipboard == null) {
                FloatingActionButton(
                    onClick = { showCreateFolderDialog = true },
                    shape = CircleShape,
                    containerColor = syno.accent,
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = bottomChromePadding + 14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Thêm thư mục")
                }
            }

            // Floating Liquid Glass Clipboard Action Bar
            AnimatedVisibility(
                visible = clipboard != null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, bottom = bottomChromePadding + 14.dp)
                    .widthIn(max = 560.dp),
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                clipboard?.let { clip ->
                    AppleGlassSurface(
                        shape = RoundedCornerShape(22.dp),
                        tinted = syno.chromeElevated
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SynoIconBadgeTile(
                                    icon = if (clip.isCut) Icons.Rounded.ContentCut else Icons.Rounded.ContentCopy,
                                    tint = syno.accentBright,
                                    size = 36.dp,
                                    iconSize = 18.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (clip.isCut) "Đang cắt: ${clip.item.name}" else "Đang sao chép: ${clip.item.name}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = syno.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Đích: $currentPath",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = syno.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { viewModel.pasteClipboard() },
                                    colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White),
                                    shape = CircleShape,
                                    modifier = Modifier.heightIn(min = 44.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Dán", fontSize = 13.sp)
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(onClick = { viewModel.clearClipboard() }, modifier = Modifier.size(44.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Hủy", tint = syno.textSecondary)
                                }
                            }
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomChromePadding + 78.dp, start = 16.dp, end = 16.dp)
            )
        }
    }

    selectedFile?.let { file ->
        FilePreviewDialog(
            file = file,
            streamUrl = viewModel.getStreamUrl(file),
            onDismiss = { viewModel.dismissPreview() },
            onEdit = if (!file.isdir) { {
                viewModel.dismissPreview()
                viewModel.startEditing(file)
            } } else null,
            onDownload = { viewModel.downloadFile(context, file) }
        )
    }

    editingFile?.let { file ->
        FileEditorDialog(
            file = file,
            initialContent = editingContent,
            isSaving = isSaving,
            onSave = { updatedContent -> viewModel.saveEditingContent(updatedContent) },
            onDismiss = { viewModel.cancelEditing() }
        )
    }

    shareLink?.let { link ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissShareDialog() },
            containerColor = syno.chromeElevated,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Link, contentDescription = null, tint = syno.accentBright)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Liên kết chia sẻ", color = syno.textPrimary, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Liên kết công khai cho:",
                        style = MaterialTheme.typography.bodySmall,
                        color = syno.textSecondary
                    )
                    Text(
                        text = link.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = syno.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = syno.cardInner,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.6.dp, syno.separator),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = link.url,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = syno.textPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Row {
                    OutlinedButton(
                        onClick = {
                            val clipboardMgr = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboardMgr?.setPrimaryClip(ClipData.newPlainText("Share Link", link.url))
                            Toast.makeText(context, "Đã sao chép liên kết vào bộ nhớ tạm", Toast.LENGTH_SHORT).show()
                        },
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sao chép")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, link.name)
                                putExtra(Intent.EXTRA_TEXT, link.url)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ liên kết qua:"))
                        },
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Chia sẻ")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissShareDialog() }, modifier = Modifier.heightIn(min = 44.dp)) {
                    Text("Đóng")
                }
            }
        )
    }

    if (showCreateFolderDialog) {
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            containerColor = syno.chromeElevated,
            title = { Text("Tạo thư mục mới", color = syno.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("Tên thư mục") },
                    singleLine = true,
                    colors = synoOutlinedTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newFolderName.isNotBlank()) {
                            viewModel.createFolder(newFolderName.trim())
                            newFolderName = ""
                            showCreateFolderDialog = false
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White)
                ) {
                    Text("Tạo")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCreateFolderDialog = false }, shape = CircleShape, modifier = Modifier.heightIn(min = 44.dp)) {
                    Text("Hủy")
                }
            }
        )
    }

    itemToRename?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToRename = null },
            containerColor = syno.chromeElevated,
            title = { Text("Đổi tên", color = syno.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    colors = synoOutlinedTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (renameText.isNotBlank()) {
                            viewModel.renameItem(item, renameText.trim())
                            itemToRename = null
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White)
                ) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { itemToRename = null }, shape = CircleShape, modifier = Modifier.heightIn(min = 44.dp)) {
                    Text("Hủy")
                }
            }
        )
    }

    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            containerColor = syno.chromeElevated,
            title = { Text("Xác nhận xóa", color = syno.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Bạn có chắc chắn muốn xóa \"${item.name}\" không?", color = syno.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteItem(item)
                        itemToDelete = null
                    },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = syno.signalRed, contentColor = Color.White)
                ) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { itemToDelete = null }, shape = CircleShape, modifier = Modifier.heightIn(min = 44.dp)) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
fun FileRowItem(
    file: FileItem,
    onClick: () -> Unit,
    onDownload: () -> Unit,
    onEdit: (() -> Unit)?,
    onCut: () -> Unit,
    onCopy: () -> Unit,
    onShareLink: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val syno = SynoTheme.colors
    var expandedMenu by remember { mutableStateOf(false) }

    val (iconTint, iconVec) = when {
        file.isdir -> syno.signalOrange to Icons.Rounded.Folder
        file.isVideo -> syno.signalRed to Icons.Rounded.Videocam
        file.isAudio -> syno.signalGreen to Icons.Rounded.AudioFile
        file.isImage -> syno.signalTeal to Icons.Rounded.Image
        else -> syno.signalBlue to Icons.Rounded.Description
    }

    SynoCard(
        onClick = onClick,
        contentPadding = PaddingValues(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SynoIconBadgeTile(
                    icon = iconVec,
                    tint = iconTint,
                    size = 40.dp,
                    cornerRadius = 11.dp,
                    iconSize = 22.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Text(
                        text = file.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = syno.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (file.isdir) "Thư mục" else "${file.size / 1024} KB",
                        style = SynoCaption03.copy(
                            color = syno.textSecondary,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }

            Box {
                IconButton(onClick = { expandedMenu = true }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Tùy chọn", tint = syno.textSecondary)
                }
                DropdownMenu(
                    expanded = expandedMenu,
                    onDismissRequest = { expandedMenu = false },
                    containerColor = syno.chromeElevated
                ) {
                    if (!file.isdir) {
                        DropdownMenuItem(
                            text = { Text("Tải xuống") },
                            onClick = {
                                expandedMenu = false
                                onDownload()
                            },
                            leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null, tint = syno.accentBright) }
                        )
                        if (onEdit != null) {
                            DropdownMenuItem(
                                text = { Text("Chỉnh sửa nội dung") },
                                onClick = {
                                    expandedMenu = false
                                    onEdit()
                                },
                                leadingIcon = { Icon(Icons.Rounded.EditNote, contentDescription = null) }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Chia sẻ liên kết DSM") },
                            onClick = {
                                expandedMenu = false
                                onShareLink()
                            },
                            leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) }
                        )
                        HorizontalDivider(color = syno.separator)
                    }

                    DropdownMenuItem(
                        text = { Text("Cắt") },
                        onClick = {
                            expandedMenu = false
                            onCut()
                        },
                        leadingIcon = { Icon(Icons.Rounded.ContentCut, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Sao chép") },
                        onClick = {
                            expandedMenu = false
                            onCopy()
                        },
                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Đổi tên") },
                        onClick = {
                            expandedMenu = false
                            onRename()
                        },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) }
                    )
                    HorizontalDivider(color = syno.separator)
                    DropdownMenuItem(
                        text = { Text("Xóa", color = syno.signalRed) },
                        onClick = {
                            expandedMenu = false
                            onDelete()
                        },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = syno.signalRed) }
                    )
                }
            }
        }
    }
}
