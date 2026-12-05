package com.khoavo.kvsynology.presentation.traffic

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.domain.model.CountryTrafficSummary
import com.khoavo.kvsynology.domain.model.NetworkConnectionItem
import com.khoavo.kvsynology.domain.model.NetworkInterfaceInfo
import com.khoavo.kvsynology.presentation.adaptive.LocalBottomChromePadding
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.common.UiState
import com.khoavo.kvsynology.presentation.common.formatSpeed
import com.khoavo.kvsynology.presentation.components.*
import com.khoavo.kvsynology.presentation.i18n.LocalAppStrings
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun TrafficScreen(
    viewModel: TrafficViewModel,
    onOpenDrawer: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val bottomChromePadding = LocalBottomChromePadding.current
    val hPad = windowState.contentHorizontalPaddingDp.dp

    val trafficState by viewModel.trafficState.collectAsState()
    val autoRefresh by viewModel.autoRefresh.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val directionFilter by viewModel.directionFilter.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedConn by remember { mutableStateOf<NetworkConnectionItem?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    SynoAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                SynoScreenTopBar(
                    title = strings.networkTrafficGeoIp,
                    subtitle = "Kết nối theo quốc gia & giao diện mạng",
                    onOpenDrawer = onOpenDrawer,
                    actions = {
                        IconButton(onClick = { viewModel.setAutoRefresh(!autoRefresh) }, modifier = Modifier.size(44.dp)) {
                            Icon(
                                if (autoRefresh) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle,
                                contentDescription = if (autoRefresh) "Tắt tự động làm mới" else "Bật tự động làm mới (5s)",
                                tint = if (autoRefresh) syno.signalGreen else syno.textSecondary
                            )
                        }
                        IconButton(onClick = { viewModel.loadTraffic() }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = strings.refresh, tint = syno.textPrimary)
                        }
                    }
                )

                SynoResponsiveContentContainer {
                    Box(modifier = Modifier.padding(horizontal = hPad, vertical = 6.dp)) {
                        SynoSegmentedControl(
                            items = listOf("Lưu lượng & GeoIP", strings.networkInterfaces),
                            selectedIndex = selectedTab,
                            onSelect = { selectedTab = it }
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (val state = trafficState) {
                        is UiState.Loading -> SynoStateLoading()
                        is UiState.Error -> SynoStateError(
                            message = state.message,
                            onRetry = { viewModel.loadTraffic() }
                        )
                        is UiState.Empty -> SynoStateEmpty(
                            message = "Không có dữ liệu lưu lượng mạng",
                            icon = Icons.Rounded.Public
                        )
                        is UiState.Success -> {
                            val data = state.data
                            SynoResponsiveContentContainer {
                                if (selectedTab == 0) {
                                    val filteredConns = data.connections.filter { c ->
                                        (directionFilter == "all" || c.direction == directionFilter) &&
                                            (searchQuery.isBlank() ||
                                                c.remoteAddress.contains(searchQuery, ignoreCase = true) ||
                                                c.processName.contains(searchQuery, ignoreCase = true))
                                    }
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(start = hPad, end = hPad, top = 8.dp, bottom = bottomChromePadding + 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        item {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(IntrinsicSize.Max),
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    SynoCard(modifier = Modifier.weight(1f).fillMaxHeight(), contentPadding = PaddingValues(14.dp)) {
                                                        Text(strings.activeConnections, style = MaterialTheme.typography.labelSmall, color = syno.textSecondary, maxLines = 1)
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Text("${data.totalConnections}", style = SynoMetricNumber.copy(fontSize = 22.sp, color = syno.signalBlue))
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            "LAN ${data.localConnections} • NET ${data.inboundConnections}",
                                                            fontSize = 12.sp,
                                                            color = syno.textSecondary,
                                                            maxLines = 1
                                                        )
                                                    }
                                                    SynoCard(modifier = Modifier.weight(1f).fillMaxHeight(), contentPadding = PaddingValues(14.dp)) {
                                                        Text("RX / TX", style = MaterialTheme.typography.labelSmall, color = syno.textSecondary, maxLines = 1)
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Text("↓ ${formatSpeed(data.currentInboundSpeed)}", style = SynoMetricNumber.copy(fontSize = 16.sp, color = syno.signalBlue), maxLines = 1)
                                                        Text("↑ ${formatSpeed(data.currentOutboundSpeed)}", style = SynoMetricNumber.copy(fontSize = 16.sp, color = syno.signalGreen), maxLines = 1)
                                                    }
                                                }
                                                if (autoRefresh) {
                                                    SynoStatusBadge(
                                                        text = "Tự động làm mới mỗi 5 giây",
                                                        color = syno.signalGreen,
                                                        icon = Icons.Rounded.Sync
                                                    )
                                                }
                                            }
                                        }

                                        item {
                                            SynoSearchBar(
                                                value = searchQuery,
                                                onValueChange = { viewModel.setSearch(it) },
                                                placeholder = "Tìm IP / tiến trình..."
                                            )
                                        }

                                        item {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                val dirs = listOf("all" to "Tất cả", "local" to "LAN", "inbound" to "Internet")
                                                items(dirs) { (key, label) ->
                                                    SynoFilterChip(
                                                        label = label,
                                                        selected = directionFilter == key,
                                                        onClick = { viewModel.setDirectionFilter(key) }
                                                    )
                                                }
                                            }
                                        }

                                        item {
                                            SynoSectionHeader(title = strings.trafficByCountry)
                                        }

                                        adaptiveGridItems(
                                            items = data.topCountries,
                                            columns = windowState.cardGridColumns
                                        ) { country ->
                                            CountryRow(country = country, total = data.totalConnections)
                                        }

                                        item {
                                            SynoSectionHeader(title = "${strings.activeConnectionsList} (${filteredConns.size})")
                                        }

                                        if (filteredConns.isEmpty()) {
                                            item {
                                                SynoStateEmpty(
                                                    message = "Không có kết nối nào khớp bộ lọc",
                                                    icon = Icons.Rounded.SearchOff
                                                )
                                            }
                                        } else {
                                            adaptiveGridItems(
                                                items = filteredConns,
                                                columns = windowState.cardGridColumns
                                            ) { conn ->
                                                ConnectionItemRow(
                                                    conn = conn,
                                                    onClick = { selectedConn = conn }
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(start = hPad, end = hPad, top = 8.dp, bottom = bottomChromePadding + 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        if (data.interfaces.isEmpty()) {
                                            item {
                                                SynoStateEmpty(
                                                    message = "Không tìm thấy giao diện mạng (NIC)",
                                                    icon = Icons.Rounded.SettingsEthernet
                                                )
                                            }
                                        } else {
                                            adaptiveGridItems(
                                                items = data.interfaces,
                                                columns = windowState.cardGridColumns
                                            ) { nic ->
                                                NetworkInterfaceCard(nic = nic)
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

    selectedConn?.let { conn ->
        ConnectionDetailsDialog(
            conn = conn,
            onDismiss = { selectedConn = null },
            onBlockIp = {
                viewModel.blockIp(conn.remoteAddress)
                selectedConn = null
            },
            onKick = {
                viewModel.kickConnection(conn.id)
                selectedConn = null
            }
        )
    }
}

@Composable
fun ConnectionItemRow(
    conn: NetworkConnectionItem,
    onClick: () -> Unit = {}
) {
    val syno = SynoTheme.colors
    SynoCard(onClick = onClick, contentPadding = PaddingValues(14.dp)) {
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
                Text(conn.geo.flagEmoji, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        conn.processName,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = syno.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${conn.remoteAddress}:${conn.remotePort}",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = syno.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            SynoStatusBadge(text = conn.protocol, color = syno.signalBlue)
        }
    }
}

@Composable
fun CountryRow(country: CountryTrafficSummary, total: Int) {
    val syno = SynoTheme.colors
    val pct = if (total > 0) (country.activeConnections * 100 / total) else 0
    SynoCard(contentPadding = PaddingValues(14.dp)) {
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
                Text(country.flagEmoji, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        country.countryName,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = syno.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${country.activeConnections} kết nối",
                        fontSize = 12.sp,
                        color = syno.textSecondary
                    )
                }
            }
            Text(
                "$pct%",
                style = SynoMetricNumber.copy(fontSize = 17.sp, color = syno.signalBlue)
            )
        }
    }
}

@Composable
fun NetworkInterfaceCard(nic: NetworkInterfaceInfo) {
    val syno = SynoTheme.colors
    val isUp = nic.status == "up"
    SynoCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                SynoIconBadgeTile(
                    icon = Icons.Rounded.Router,
                    tint = if (isUp) syno.signalGreen else syno.textSecondary,
                    size = 38.dp,
                    cornerRadius = 10.dp,
                    iconSize = 20.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(nic.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = syno.textPrimary)
                    Text(nic.ip, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = syno.textSecondary)
                }
            }
            SynoStatusBadge(
                text = if (isUp) "${nic.speedMbps} Mbps" else "OFFLINE",
                color = if (isUp) syno.signalGreen else syno.textSecondary,
                icon = if (isUp) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = syno.separator, thickness = 0.6.dp)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (nic.mac.isNotBlank()) {
                Text("MAC: ${nic.mac}", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = syno.textSecondary, maxLines = 1)
            }
            Text("Mask: ${nic.mask}", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = syno.textSecondary, maxLines = 1)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "↓ RX: ${nic.rxBytes / (1024 * 1024)} MB",
                style = SynoCaption02.copy(fontWeight = FontWeight.SemiBold, color = syno.signalBlue, fontFeatureSettings = "tnum")
            )
            Text(
                "↑ TX: ${nic.txBytes / (1024 * 1024)} MB",
                style = SynoCaption02.copy(fontWeight = FontWeight.SemiBold, color = syno.signalGreen, fontFeatureSettings = "tnum")
            )
        }
    }
}

@Composable
fun ConnectionDetailsDialog(
    conn: NetworkConnectionItem,
    onDismiss: () -> Unit,
    onBlockIp: () -> Unit,
    onKick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    val clipboard = LocalClipboardManager.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = syno.chromeElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(conn.geo.flagEmoji, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.connectionDetails, fontWeight = FontWeight.Bold, color = syno.textPrimary)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Tiến trình: ${conn.processName}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = syno.textPrimary)
                Text("Giao thức: ${conn.protocol} (${conn.state})", fontSize = 13.sp, color = syno.textSecondary)
                Text("Địa chỉ cục bộ: ${conn.localAddress}:${conn.localPort}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = syno.textPrimary)
                Text("Địa chỉ từ xa: ${conn.remoteAddress}:${conn.remotePort}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = syno.textPrimary)
                Text("Vị trí GeoIP: ${conn.geo.countryName} (${conn.geo.countryCode})", fontSize = 13.sp, color = syno.textSecondary)
                Text("Nhà mạng (ISP): ${conn.geo.isp}", fontSize = 13.sp, color = syno.textSecondary)
                TextButton(
                    onClick = { clipboard.setText(AnnotatedString("${conn.remoteAddress}:${conn.remotePort}")) },
                    modifier = Modifier.heightIn(min = 44.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = syno.accentBright)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sao chép IP", fontSize = 13.sp, color = syno.accentBright)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onBlockIp,
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = syno.signalRed, contentColor = Color.White)
            ) {
                Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.blockIp)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onKick, shape = CircleShape, modifier = Modifier.heightIn(min = 44.dp)) {
                Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.kickSession)
            }
        }
    )
}
