package com.khoavo.kvsynology.presentation.permissions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.domain.model.FolderUserAccess
import com.khoavo.kvsynology.presentation.adaptive.LocalBottomChromePadding
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.common.UiState
import com.khoavo.kvsynology.presentation.components.*
import com.khoavo.kvsynology.presentation.i18n.LocalAppStrings
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun PermissionsScreen(
    viewModel: PermissionsViewModel,
    onOpenDrawer: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val bottomChromePadding = LocalBottomChromePadding.current
    val hPad = windowState.contentHorizontalPaddingDp.dp

    val aclState by viewModel.aclState.collectAsState()
    val sharedFolders by viewModel.foldersState.collectAsState()
    val saveStatus by viewModel.saveStatus.collectAsState()
    var selectedPath by remember { mutableStateOf("/docker") }
    var showAddDialog by remember { mutableStateOf(false) }
    var accessToEdit by remember { mutableStateOf<FolderUserAccess?>(null) }

    LaunchedEffect(sharedFolders) {
        if (sharedFolders.isNotEmpty() && !sharedFolders.contains(selectedPath)) {
            selectedPath = sharedFolders.first()
            viewModel.loadAcl(selectedPath)
        }
    }

    SynoAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                SynoScreenTopBar(
                    title = strings.aclPermissions,
                    subtitle = "Quản lý phân quyền thư mục chia sẻ",
                    onOpenDrawer = onOpenDrawer,
                    actions = {
                        IconButton(onClick = { viewModel.loadFoldersAndAcl(selectedPath) }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = strings.refresh, tint = syno.textPrimary)
                        }
                    }
                )

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = hPad, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(sharedFolders) { folder ->
                        SynoFilterChip(
                            label = folder,
                            selected = selectedPath == folder,
                            leadingIcon = if (selectedPath == folder) Icons.Rounded.Check else Icons.Rounded.Folder,
                            onClick = {
                                selectedPath = folder
                                viewModel.loadAcl(folder)
                            }
                        )
                    }
                }

                saveStatus?.let { status ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = syno.signalGreen.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = syno.signalGreen, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(status, fontSize = 13.sp, color = syno.signalGreen, fontWeight = FontWeight.Medium)
                            }
                            IconButton(onClick = { viewModel.clearSaveStatus() }, modifier = Modifier.size(44.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Đóng", tint = syno.signalGreen, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (val state = aclState) {
                        is UiState.Loading -> SynoStateLoading()
                        is UiState.Error -> SynoStateError(
                            message = state.message,
                            onRetry = { viewModel.loadFoldersAndAcl(selectedPath) }
                        )
                        is UiState.Empty -> SynoStateEmpty(
                            message = "Không có phân quyền ACL",
                            icon = Icons.Rounded.VerifiedUser
                        )
                        is UiState.Success -> {
                            val acl = state.data
                            SynoResponsiveContentContainer {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(start = hPad, end = hPad, top = 8.dp, bottom = bottomChromePadding + 84.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    item {
                                        SynoCard {
                                            Text(strings.inspectingFolder, style = MaterialTheme.typography.labelSmall, color = syno.textSecondary)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(acl.path, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = syno.accentBright)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                                Text("${strings.owner}: ${acl.owner}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = syno.textPrimary)
                                                Text("${strings.adminGroup}: ${acl.group}", fontSize = 13.sp, color = syno.textSecondary)
                                            }
                                        }
                                    }

                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "${strings.accessList} (${acl.accessList.size})",
                                                fontWeight = FontWeight.SemiBold,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = syno.textPrimary
                                            )
                                            Button(
                                                onClick = { viewModel.saveChanges() },
                                                shape = CircleShape,
                                                modifier = Modifier.heightIn(min = 44.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                            ) {
                                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Áp dụng ACL", fontSize = 13.sp)
                                            }
                                        }
                                    }

                                    adaptiveGridItems(
                                        items = acl.accessList,
                                        columns = windowState.cardGridColumns
                                    ) { access ->
                                        AclAccessCard(
                                            access = access,
                                            onClick = { accessToEdit = access },
                                            onDelete = { viewModel.deletePermission(access.targetName) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = CircleShape,
                containerColor = syno.accent,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = bottomChromePadding + 14.dp)
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = strings.addPermission)
            }
        }
    }

    if (showAddDialog) {
        AclPermissionDialog(
            initialAccess = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { newAccess ->
                viewModel.addPermission(newAccess)
                showAddDialog = false
            }
        )
    }

    accessToEdit?.let { access ->
        AclPermissionDialog(
            initialAccess = access,
            onDismiss = { accessToEdit = null },
            onConfirm = { updatedAccess ->
                viewModel.updatePermission(updatedAccess)
                accessToEdit = null
            }
        )
    }
}

@Composable
fun AclPermissionDialog(
    initialAccess: FolderUserAccess?,
    onDismiss: () -> Unit,
    onConfirm: (FolderUserAccess) -> Unit
) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    var targetName by remember { mutableStateOf(initialAccess?.targetName ?: "") }
    var isGroup by remember { mutableStateOf(initialAccess?.isGroup ?: false) }
    var level by remember { mutableStateOf(initialAccess?.level ?: "read_only") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = syno.chromeElevated,
        title = {
            Text(
                if (initialAccess == null) strings.addPermission else strings.editPermission,
                fontWeight = FontWeight.Bold,
                color = syno.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = targetName,
                    onValueChange = { targetName = it },
                    label = { Text(strings.userOrGroup) },
                    placeholder = { Text("vo.kn / administrators / guest") },
                    colors = synoOutlinedTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = initialAccess == null
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Loại:", fontSize = 12.sp, color = syno.textSecondary)
                    SynoFilterChip(label = "Người dùng", selected = !isGroup, onClick = { isGroup = false })
                    SynoFilterChip(label = "Nhóm", selected = isGroup, onClick = { isGroup = true })
                }

                Text(strings.permissionLevel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = syno.textPrimary)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        "full_control" to strings.fullControl,
                        "read_write" to strings.readAndWrite,
                        "read_only" to strings.readOnly,
                        "deny" to strings.deny
                    ).forEach { (lvlKey, lvlLabel) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = level == lvlKey,
                                onClick = { level = lvlKey }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(lvlLabel, fontSize = 14.sp, color = syno.textPrimary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (targetName.isNotBlank()) {
                        onConfirm(
                            FolderUserAccess(
                                targetName = targetName.trim(),
                                isGroup = isGroup,
                                level = level
                            )
                        )
                    }
                },
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = CircleShape, modifier = Modifier.heightIn(min = 44.dp)) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun AclAccessCard(
    access: FolderUserAccess,
    onClick: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    val syno = SynoTheme.colors
    val badgeColor = when (access.level) {
        "full_control" -> syno.signalBlue
        "read_write" -> syno.signalOrange
        "read_only" -> syno.signalGreen
        "deny" -> syno.signalRed
        else -> syno.textSecondary
    }
    SynoCard(
        onClick = onClick,
        contentPadding = PaddingValues(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                SynoIconBadgeTile(
                    icon = if (access.isGroup) Icons.Rounded.Group else Icons.Rounded.Person,
                    tint = badgeColor,
                    size = 36.dp,
                    cornerRadius = 10.dp,
                    iconSize = 19.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        access.targetName,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = syno.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (access.isGroup) "Nhóm" else "Người dùng",
                        fontSize = 12.sp,
                        color = syno.textSecondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                SynoStatusBadge(
                    text = access.level.replace('_', ' ').uppercase(),
                    color = badgeColor
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xóa", tint = syno.signalRed, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
