package com.khoavo.kvsynology.presentation.snmp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.domain.model.SnmpDevice
import com.khoavo.kvsynology.domain.model.SnmpSensor
import com.khoavo.kvsynology.presentation.adaptive.LocalBottomChromePadding
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.common.UiState
import com.khoavo.kvsynology.presentation.common.formatSensorValue
import com.khoavo.kvsynology.presentation.common.formatUptimeHours
import com.khoavo.kvsynology.presentation.components.*
import com.khoavo.kvsynology.presentation.i18n.LocalAppStrings
import com.khoavo.kvsynology.presentation.theme.*

@Composable
fun SnmpScreen(
    viewModel: SnmpViewModel,
    onOpenDrawer: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val bottomChromePadding = LocalBottomChromePadding.current
    val hPad = windowState.contentHorizontalPaddingDp.dp

    val snmpState by viewModel.snmpState.collectAsState()
    var snmpServiceEnabled by remember { mutableStateOf(true) }
    var snmpVersion by remember { mutableStateOf("v2c") }
    var communityName by remember { mutableStateOf("public") }
    var showAddDeviceDialog by remember { mutableStateOf(false) }

    SynoAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                SynoScreenTopBar(
                    title = strings.snmpMonitor,
                    subtitle = "Cảm biến phần cứng & thiết bị SNMP từ xa",
                    onOpenDrawer = onOpenDrawer,
                    actions = {
                        IconButton(onClick = { viewModel.loadDevices() }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = strings.refresh, tint = syno.textPrimary)
                        }
                    }
                )

                Box(modifier = Modifier.weight(1f)) {
                    when (val state = snmpState) {
                        is UiState.Loading -> SynoStateLoading()
                        is UiState.Error -> SynoStateError(
                            message = state.message,
                            onRetry = { viewModel.loadDevices() }
                        )
                        is UiState.Empty -> SynoStateEmpty(
                            message = "Không có thiết bị SNMP",
                            icon = Icons.Rounded.Sensors
                        )
                        is UiState.Success -> {
                            SynoResponsiveContentContainer {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(start = hPad, end = hPad, top = 8.dp, bottom = bottomChromePadding + 84.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    item {
                                        SynoCard {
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
                                                        icon = Icons.Rounded.SettingsInputAntenna,
                                                        tint = syno.signalOrange,
                                                        size = 38.dp,
                                                        cornerRadius = 10.dp,
                                                        iconSize = 20.dp
                                                    )
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Column {
                                                        Text(strings.snmpServiceConfig, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = syno.textPrimary)
                                                        Text("SNMP Agent trên DSM Cổng 161 (UDP)", fontSize = 13.sp, color = syno.textSecondary)
                                                    }
                                                }
                                                Switch(
                                                    checked = snmpServiceEnabled,
                                                    onCheckedChange = { snmpServiceEnabled = it }
                                                )
                                            }

                                            if (snmpServiceEnabled) {
                                                Spacer(modifier = Modifier.height(12.dp))
                                                HorizontalDivider(color = syno.separator, thickness = 0.6.dp)
                                                Spacer(modifier = Modifier.height(10.dp))

                                                LazyRow(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    item {
                                                        Text("${strings.snmpVersion}:", fontSize = 13.sp, color = syno.textSecondary)
                                                    }
                                                    items(listOf("v1", "v2c", "v3")) { v ->
                                                        SynoFilterChip(
                                                            label = v,
                                                            selected = snmpVersion == v,
                                                            onClick = { snmpVersion = v }
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("${strings.communityName}:", fontSize = 13.sp, color = syno.textSecondary)
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = syno.cardInner
                                                    ) {
                                                        Text(
                                                            communityName,
                                                            fontFamily = FontFamily.Monospace,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 13.sp,
                                                            color = syno.textPrimary,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item {
                                        SynoSectionHeader(
                                            title = "Thiết bị giám sát (${state.data.size})",
                                            actionLabel = strings.addSnmpDevice,
                                            onAction = { showAddDeviceDialog = true }
                                        )
                                    }

                                    adaptiveGridItems(
                                        items = state.data,
                                        columns = windowState.cardGridColumns
                                    ) { device ->
                                        SnmpDeviceCard(device = device)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showAddDeviceDialog = true },
                shape = CircleShape,
                containerColor = syno.accent,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = bottomChromePadding + 14.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.addSnmpDevice)
            }
        }
    }

    if (showAddDeviceDialog) {
        AddSnmpDeviceDialog(
            onDismiss = { showAddDeviceDialog = false },
            onConfirm = { showAddDeviceDialog = false }
        )
    }
}

@Composable
fun SnmpDeviceCard(device: SnmpDevice) {
    val strings = LocalAppStrings.current
    val syno = SynoTheme.colors
    SynoCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                SynoIconBadgeTile(
                    icon = Icons.Rounded.Router,
                    tint = syno.signalBlue,
                    size = 38.dp,
                    cornerRadius = 10.dp,
                    iconSize = 20.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        device.name,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = syno.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${device.host}:${device.port} (${device.credentials.version})",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = syno.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            SynoStatusBadge(text = strings.connected, color = syno.signalGreen, icon = Icons.Rounded.CheckCircle)
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = syno.separator, thickness = 0.6.dp)
        Spacer(modifier = Modifier.height(10.dp))

        Text(strings.sensors, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = syno.textSecondary)
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            device.sensors.forEach { sensor ->
                SnmpSensorRow(sensor = sensor)
            }
        }
    }
}

@Composable
fun SnmpSensorRow(sensor: SnmpSensor) {
    val syno = SynoTheme.colors
    val icon: ImageVector = when (sensor.kind) {
        "cpu" -> Icons.Rounded.Memory
        "memory" -> Icons.Rounded.Storage
        "uptime" -> Icons.Rounded.Timer
        "traffic" -> Icons.Rounded.SwapVert
        "fan" -> Icons.Rounded.Speed
        "disk" -> Icons.Rounded.DeviceThermostat
        else -> Icons.Rounded.Sensors
    }

    val isWarning = sensor.status == "warn"
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = syno.cardInner
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = if (isWarning) syno.signalRed else syno.accentBright, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    sensor.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = syno.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (sensor.kind == "uptime" && sensor.unit == "h") formatUptimeHours(sensor.value)
                else formatSensorValue(sensor.value, sensor.unit),
                style = SynoCaption02.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    color = if (isWarning) syno.signalRed else syno.signalGreen,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun AddSnmpDeviceDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val syno = SynoTheme.colors
    val fieldColors = synoOutlinedTextFieldColors()
    var host by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var community by remember { mutableStateOf("public") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = syno.chromeElevated,
        title = { Text("Thêm thiết bị SNMP từ xa", fontWeight = FontWeight.Bold, color = syno.textPrimary) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên thiết bị") },
                    placeholder = { Text("Router Mikrotik / Switch Cisco") },
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text("Địa chỉ IP máy chủ") },
                    placeholder = { Text("192.168.1.1") },
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = community,
                    onValueChange = { community = it },
                    label = { Text("Community String") },
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = syno.accent, contentColor = Color.White)
            ) {
                Text("Lưu thiết bị")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = CircleShape, modifier = Modifier.heightIn(min = 44.dp)) {
                Text("Hủy")
            }
        }
    )
}
