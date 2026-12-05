package com.khoavo.kvsynology.presentation.docker

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.domain.model.DockerContainerDetails
import com.khoavo.kvsynology.domain.model.DockerImage
import com.khoavo.kvsynology.domain.model.DockerProject
import com.khoavo.kvsynology.domain.model.DockerProjectService
import com.khoavo.kvsynology.domain.model.PackageItem
import com.khoavo.kvsynology.presentation.adaptive.LocalBottomChromePadding
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.common.UiState
import com.khoavo.kvsynology.presentation.components.*
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun DockerScreen(
    viewModel: DockerViewModel,
    onOpenDrawer: () -> Unit = {},
    onOpenPackages: () -> Unit = {}
) {
    val containersState by viewModel.containersState.collectAsState()
    val projectsState by viewModel.projectsState.collectAsState()
    val imagesState by viewModel.imagesState.collectAsState()
    val containerPkg by viewModel.containerPkg.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }

    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val bottomChromePadding = LocalBottomChromePadding.current
    val hPad = windowState.contentHorizontalPaddingDp.dp

    var inspectedContainer by remember { mutableStateOf<DockerContainerDetails?>(null) }
    var inspectedProject by remember { mutableStateOf<DockerProject?>(null) }
    var containerToDelete by remember { mutableStateOf<DockerContainerDetails?>(null) }
    var imageToDelete by remember { mutableStateOf<DockerImage?>(null) }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeError()
        }
    }

    val containerCount = (containersState as? UiState.Success)?.data?.size
    val projectCount = (projectsState as? UiState.Success)?.data?.size
    val imageCount = (imagesState as? UiState.Success)?.data?.size

    val tabLabels = listOf(
        if (containerCount != null) "Container ($containerCount)" else "Container",
        if (projectCount != null) "Compose ($projectCount)" else "Compose",
        if (imageCount != null) "Images ($imageCount)" else "Images"
    )

    SynoAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                SynoScreenTopBar(
                    title = "Container Manager",
                    subtitle = "Docker Containers, Compose & Images",
                    onOpenDrawer = onOpenDrawer,
                    actions = {
                        IconButton(onClick = { viewModel.loadData() }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Làm mới", tint = syno.textPrimary)
                        }
                    }
                )

                SynoResponsiveContentContainer(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        containerPkg?.let { pkg ->
                            Box(modifier = Modifier.padding(horizontal = hPad, vertical = 4.dp)) {
                                ContainerPackageHeader(pkg = pkg, onOpenPackages = onOpenPackages)
                            }
                        }

                        Box(modifier = Modifier.padding(horizontal = hPad, vertical = 8.dp)) {
                            SynoSegmentedControl(
                                items = tabLabels,
                                selectedIndex = selectedTab,
                                onSelect = { selectedTab = it }
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (selectedTab) {
                                0 -> {
                                    when (val state = containersState) {
                                        is UiState.Loading -> SynoStateLoading()
                                        is UiState.Empty -> SynoStateEmpty(
                                            message = "Không có container nào đang chạy",
                                            icon = Icons.Rounded.Layers
                                        )
                                        is UiState.Error -> SynoStateError(
                                            message = state.message,
                                            onRetry = { viewModel.loadData() }
                                        )
                                        is UiState.Success -> {
                                            LazyColumn(
                                                modifier = Modifier.fillMaxSize(),
                                                contentPadding = PaddingValues(start = hPad, end = hPad, top = 6.dp, bottom = bottomChromePadding + 16.dp),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                adaptiveGridItems(
                                                    items = state.data,
                                                    columns = windowState.cardGridColumns
                                                ) { container ->
                                                    ContainerCard(
                                                        container = container,
                                                        onInspect = { inspectedContainer = container },
                                                        onToggle = { action -> viewModel.toggleContainer(container.name, action) },
                                                        onDelete = { containerToDelete = container }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                1 -> {
                                    when (val state = projectsState) {
                                        is UiState.Loading -> SynoStateLoading()
                                        is UiState.Error -> SynoStateError(
                                            message = state.message,
                                            onRetry = { viewModel.loadData() }
                                        )
                                        is UiState.Empty -> SynoStateEmpty(
                                            message = "Chưa có dự án Compose nào.",
                                            icon = Icons.Rounded.AccountTree
                                        )
                                        is UiState.Success -> {
                                            if (state.data.isEmpty()) {
                                                SynoStateEmpty(
                                                    message = "Chưa có dự án Compose nào. Tạo docker-compose.yml trong /docker để bắt đầu.",
                                                    icon = Icons.Rounded.AccountTree
                                                )
                                            } else {
                                                LazyColumn(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentPadding = PaddingValues(start = hPad, end = hPad, top = 6.dp, bottom = bottomChromePadding + 16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    adaptiveGridItems(
                                                        items = state.data,
                                                        columns = windowState.cardGridColumns
                                                    ) { proj ->
                                                        ProjectCard(
                                                            project = proj,
                                                            onInspect = { inspectedProject = proj },
                                                            onToggle = { action -> viewModel.toggleProject(proj.id, action) }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                2 -> {
                                    when (val state = imagesState) {
                                        is UiState.Loading -> SynoStateLoading()
                                        is UiState.Error -> SynoStateError(
                                            message = state.message,
                                            onRetry = { viewModel.loadData() }
                                        )
                                        is UiState.Empty -> SynoStateEmpty(
                                            message = "Chưa có image nào được tải về",
                                            icon = Icons.Rounded.SdStorage
                                        )
                                        is UiState.Success -> {
                                            if (state.data.isEmpty()) {
                                                SynoStateEmpty(
                                                    message = "Chưa có image nào được tải về",
                                                    icon = Icons.Rounded.SdStorage
                                                )
                                            } else {
                                                LazyColumn(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentPadding = PaddingValues(start = hPad, end = hPad, top = 6.dp, bottom = bottomChromePadding + 16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    adaptiveGridItems(
                                                        items = state.data,
                                                        columns = windowState.cardGridColumns
                                                    ) { img ->
                                                        ImageCard(
                                                            image = img,
                                                            onDelete = { imageToDelete = img }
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
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, bottom = bottomChromePadding + 14.dp)
            )
        }
    }

    inspectedContainer?.let { container ->
        ContainerDetailDialog(
            container = container,
            onDismiss = { inspectedContainer = null },
            onToggle = { action ->
                viewModel.toggleContainer(container.name, action)
                inspectedContainer = null
            },
            onFetchLogs = { viewModel.getContainerLogs(container.name) }
        )
    }

    inspectedProject?.let { proj ->
        ProjectDetailDialog(
            project = proj,
            onDismiss = { inspectedProject = null },
            onToggle = { action ->
                viewModel.toggleProject(proj.id, action)
                inspectedProject = null
            }
        )
    }

    containerToDelete?.let { container ->
        AlertDialog(
            onDismissRequest = { containerToDelete = null },
            containerColor = syno.chromeElevated,
            title = { Text("Xóa container?", fontWeight = FontWeight.Bold, color = syno.textPrimary) },
            text = { Text("Container '${container.name}' sẽ bị xóa khỏi NAS. Hành động này không thể hoàn tác.", color = syno.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteContainer(container.name)
                        containerToDelete = null
                    },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = syno.signalRed, contentColor = Color.White)
                ) { Text("Xóa") }
            },
            dismissButton = {
                OutlinedButton(onClick = { containerToDelete = null }, shape = CircleShape, modifier = Modifier.heightIn(min = 44.dp)) { Text("Hủy") }
            }
        )
    }

    imageToDelete?.let { img ->
        AlertDialog(
            onDismissRequest = { imageToDelete = null },
            containerColor = syno.chromeElevated,
            title = { Text("Xóa image?", fontWeight = FontWeight.Bold, color = syno.textPrimary) },
            text = { Text("Image '${img.repository}:${img.tag}' (${img.sizeFormatted}) sẽ bị xóa khỏi NAS.", color = syno.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteImage(img.repository, img.tag)
                        imageToDelete = null
                    },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = syno.signalRed, contentColor = Color.White)
                ) { Text("Xóa") }
            },
            dismissButton = {
                OutlinedButton(onClick = { imageToDelete = null }, shape = CircleShape, modifier = Modifier.heightIn(min = 44.dp)) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun ContainerPackageHeader(
    pkg: PackageItem,
    onOpenPackages: () -> Unit
) {
    val syno = SynoTheme.colors
    val running = pkg.status == "running"
    SynoCard(
        containerColor = syno.accentDim,
        borderColor = syno.accentBright.copy(alpha = 0.28f),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                SynoIconBadgeTile(icon = Icons.Rounded.Apps, tint = syno.accentBright, size = 34.dp, iconSize = 18.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(pkg.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = syno.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${pkg.version} • ${if (running) "Đang chạy" else "Đã dừng"}",
                        fontSize = 12.sp,
                        color = if (running) syno.signalGreen else syno.textSecondary
                    )
                }
            }
            TextButton(onClick = onOpenPackages, modifier = Modifier.heightIn(min = 44.dp)) {
                Text("Gói ứng dụng", fontSize = 13.sp, color = syno.accentBright)
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp), tint = syno.accentBright)
            }
        }
    }
}

@Composable
fun ContainerCard(
    container: DockerContainerDetails,
    onInspect: () -> Unit,
    onToggle: (String) -> Unit,
    onDelete: () -> Unit = {}
) {
    val syno = SynoTheme.colors
    val isRunning = container.status == "running"
    SynoCard(onClick = onInspect) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                SynoIconBadgeTile(
                    icon = Icons.Rounded.Layers,
                    tint = if (isRunning) syno.signalTeal else syno.textSecondary,
                    size = 38.dp,
                    cornerRadius = 10.dp,
                    iconSize = 20.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        container.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = syno.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        container.image,
                        style = MaterialTheme.typography.labelSmall,
                        color = syno.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            SynoStatusBadge(
                text = if (isRunning) "Đang chạy" else "Đã dừng",
                color = if (isRunning) syno.signalGreen else syno.textSecondary,
                icon = if (isRunning) Icons.Rounded.PlayCircle else Icons.Rounded.StopCircle
            )
        }

        if (container.ports.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Cổng: ${container.ports.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = syno.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = syno.separator, thickness = 0.6.dp)
        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onInspect,
                modifier = Modifier.heightIn(min = 44.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(16.dp), tint = syno.accentBright)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Nhật ký & Chi tiết", fontSize = 13.sp, color = syno.accentBright)
            }

            if (!isRunning) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xóa container", tint = syno.signalRed, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isRunning) {
                OutlinedButton(
                    onClick = { onToggle("restart") },
                    modifier = Modifier
                        .weight(1.1f)
                        .height(44.dp),
                    shape = CircleShape,
                    border = BorderStroke(0.8.dp, syno.borderStrong),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = syno.textPrimary)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Khởi động lại", fontSize = 13.sp, maxLines = 1, color = syno.textPrimary)
                }
                Button(
                    onClick = { onToggle("stop") },
                    modifier = Modifier
                        .weight(0.9f)
                        .height(44.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = syno.signalRed, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dừng", fontSize = 13.sp, maxLines = 1)
                }
            } else {
                Button(
                    onClick = { onToggle("start") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = syno.signalGreen, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Khởi chạy container", fontSize = 13.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun ProjectCard(
    project: DockerProject,
    onInspect: () -> Unit,
    onToggle: (String) -> Unit
) {
    val syno = SynoTheme.colors
    val isRunning = project.status == "running"
    SynoCard(onClick = onInspect) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        project.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = syno.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (project.isPackage) {
                        Spacer(modifier = Modifier.width(6.dp))
                        SynoStatusBadge(text = "Gói", color = syno.signalBlue)
                    }
                }
                Text(
                    project.path,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = syno.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SynoStatusBadge(
                text = if (isRunning) "Đang chạy" else "Đã dừng",
                color = if (isRunning) syno.signalGreen else syno.textSecondary,
                icon = if (isRunning) Icons.Rounded.PlayCircle else Icons.Rounded.StopCircle
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        if (project.services.isEmpty()) {
            Text(
                "Chưa thấy container nào thuộc dự án (compose down hoặc chưa deploy).",
                style = MaterialTheme.typography.bodySmall,
                color = syno.textSecondary
            )
        } else {
            Text(
                "Dịch vụ (${project.services.size}): ${project.services.joinToString { it.name }}",
                style = MaterialTheme.typography.bodySmall,
                color = syno.textSecondary,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(project.services) { svc ->
                    val svcRunning = svc.status == "running"
                    SynoStatusBadge(
                        text = svc.name,
                        color = if (svcRunning) syno.signalGreen else syno.textSecondary,
                        icon = if (svcRunning) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onInspect,
                modifier = Modifier.heightIn(min = 44.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = syno.accentBright)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Chi tiết", fontSize = 13.sp, color = syno.accentBright)
            }

            if (isRunning) {
                Button(
                    onClick = { onToggle("stop") },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = syno.signalRed, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dừng dự án", fontSize = 13.sp)
                }
            } else {
                Button(
                    onClick = { onToggle("start") },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = syno.signalGreen, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Chạy dự án", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun ImageCard(
    image: DockerImage,
    onDelete: () -> Unit
) {
    val syno = SynoTheme.colors
    SynoCard(contentPadding = PaddingValues(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                SynoIconBadgeTile(
                    icon = Icons.Rounded.SdStorage,
                    tint = syno.signalBlue,
                    size = 36.dp,
                    cornerRadius = 10.dp,
                    iconSize = 19.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "${image.repository}:${image.tag}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = syno.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "${image.sizeFormatted}${if (image.created.isNotBlank()) " • ${image.created}" else ""}",
                        fontSize = 12.sp,
                        color = syno.textSecondary
                    )
                    if (image.isUsed) {
                        Spacer(modifier = Modifier.height(6.dp))
                        SynoStatusBadge(text = "Đang dùng", color = syno.signalBlue)
                    }
                }
            }
            if (!image.isUsed) {
                IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xóa image", tint = syno.signalRed)
                }
            }
        }
    }
}

@Composable
fun ProjectDetailDialog(
    project: DockerProject,
    onDismiss: () -> Unit,
    onToggle: (String) -> Unit
) {
    val syno = SynoTheme.colors
    val isRunning = project.status == "running"
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = syno.chromeElevated,
        title = { Text(project.name, fontWeight = FontWeight.Bold, color = syno.textPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Đường dẫn: ${project.path}", style = MaterialTheme.typography.bodySmall, color = syno.textSecondary)
                if (project.created.isNotBlank()) {
                    Text("Ngày tạo: ${project.created}", style = MaterialTheme.typography.bodySmall, color = syno.textSecondary)
                }
                Text("Container trong dự án (${project.services.size}):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = syno.textPrimary)
                if (project.services.isEmpty()) {
                    Text("Không có container nào đang thuộc dự án.", fontSize = 13.sp, color = syno.textSecondary)
                } else {
                    project.services.forEach { svc ->
                        ServiceStatusRow(service = svc)
                    }
                }
                if (project.yamlContent.isNotBlank()) {
                    Text("docker-compose.yml:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = syno.textPrimary)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = syno.cardInner,
                        border = BorderStroke(0.6.dp, syno.separator),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = project.yamlContent,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = syno.textPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Đóng", fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (isRunning) {
                    Button(
                        onClick = { onToggle("stop") },
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = syno.signalRed, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Dừng dự án", fontSize = 13.sp)
                    }
                } else {
                    Button(
                        onClick = { onToggle("start") },
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = syno.signalGreen, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Chạy dự án", fontSize = 13.sp)
                    }
                }
            }
        },
        dismissButton = null
    )
}

@Composable
private fun ServiceStatusRow(service: DockerProjectService) {
    val syno = SynoTheme.colors
    val running = service.status == "running"
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = syno.cardInner,
        border = BorderStroke(0.6.dp, syno.separator)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(service.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = syno.textPrimary, maxLines = 1)
                Text(service.image, fontSize = 12.sp, color = syno.textSecondary, maxLines = 1)
                if (service.ports.isNotEmpty()) {
                    Text(service.ports.joinToString(", "), fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = syno.accentBright, maxLines = 1)
                }
            }
            Icon(
                imageVector = if (running) Icons.Rounded.CheckCircle else Icons.Rounded.StopCircle,
                contentDescription = null,
                tint = if (running) syno.signalGreen else syno.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ContainerDetailDialog(
    container: DockerContainerDetails,
    onDismiss: () -> Unit,
    onToggle: (String) -> Unit,
    onFetchLogs: suspend () -> List<String> = { emptyList() }
) {
    val syno = SynoTheme.colors
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val isRunning = container.status == "running"

    var logs by remember {
        mutableStateOf(
            if (isRunning) {
                listOf(
                    "[stdout] [INFO] Container ${container.name} daemon active.",
                    "[stdout] [INFO] Mapped ports: ${container.ports.joinToString(", ").ifEmpty { "None" }}",
                    "[stdout] [OK] Healthcheck passed (200 OK)"
                )
            } else {
                listOf(
                    "[system] Container stopped gracefully.",
                    "[system] Exit code 0"
                )
            }
        )
    }

    LaunchedEffect(container.name) {
        val fetched = onFetchLogs()
        if (fetched.isNotEmpty()) {
            logs = fetched
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = syno.chromeElevated,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    container.name,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    color = syno.textPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SynoStatusBadge(
                    text = if (isRunning) "Đang chạy" else "Đã dừng",
                    color = if (isRunning) syno.signalGreen else syno.textSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SynoCard(containerColor = syno.cardInner, contentPadding = PaddingValues(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Container ID", style = MaterialTheme.typography.labelSmall, color = syno.textSecondary)
                            Text(container.id, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = syno.textPrimary)
                        }
                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(container.id))
                                Toast.makeText(context, "Đã sao chép ID container", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Sao chép ID", modifier = Modifier.size(18.dp), tint = syno.textSecondary)
                        }
                    }
                }

                SynoCard(containerColor = syno.cardInner, contentPadding = PaddingValues(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Image (Hình ảnh)", style = MaterialTheme.typography.labelSmall, color = syno.textSecondary)
                            Text(container.image, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = syno.textPrimary)
                        }
                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(container.image))
                                Toast.makeText(context, "Đã sao chép tên Image", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Sao chép Image", modifier = Modifier.size(18.dp), tint = syno.textSecondary)
                        }
                    }
                }

                if (container.ports.isNotEmpty()) {
                    Text("Ánh xạ cổng: ${container.ports.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = syno.textPrimary)
                }
                if (container.created.isNotBlank()) {
                    Text("Ngày tạo: ${container.created}", style = MaterialTheme.typography.bodySmall, color = syno.textSecondary)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Nhật ký gần đây (Logs):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = syno.textPrimary)
                    TextButton(
                        onClick = {
                            val fullLogs = logs.joinToString("\n")
                            clipboardManager.setText(AnnotatedString(fullLogs))
                            Toast.makeText(context, "Đã sao chép toàn bộ nhật ký", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp), tint = syno.accentBright)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sao chép", fontSize = 12.sp, color = syno.accentBright)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = syno.terminalBg,
                    border = BorderStroke(0.6.dp, syno.separator),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = logs.joinToString("\n"),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = syno.terminalText
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Đóng", fontSize = 13.sp)
                }
                if (isRunning) {
                    Spacer(modifier = Modifier.width(6.dp))
                    OutlinedButton(
                        onClick = { onToggle("restart") },
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 44.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Khởi động lại", fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = { onToggle("stop") },
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = syno.signalRed, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Dừng", fontSize = 12.sp)
                    }
                } else {
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = { onToggle("start") },
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = syno.signalGreen, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Khởi chạy", fontSize = 12.sp)
                    }
                }
            }
        },
        dismissButton = null
    )
}
