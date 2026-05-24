package com.example.ea.ui.device

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ea.R
import com.example.ea.bluetooth.BluetoothManager.BluetoothMode
import com.example.ea.bluetooth.BluetoothPermissionBox
import com.example.ea.model.Pet
import com.example.ea.ui.device.components.ConnectingDialog
import com.example.ea.ui.device.components.DetectionStatusSection
import com.example.ea.ui.device.components.DeviceConnectionSection
import com.example.ea.ui.device.components.PetSelectionDialog
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.PeachPrimaryLight
import com.example.ea.ui.theme.TextSecondary
import com.example.ea.ui.theme.WarmBackground
import com.example.ea.ui.theme.WarmSurfaceVariant
import com.example.ea.viewmodel.DeviceViewModel
import com.example.ea.viewmodel.PersonalViewModel
import com.example.ea.viewmodel.PetViewModel
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background

@RequiresApi(Build.VERSION_CODES.S)
@OptIn(ExperimentalMaterial3Api::class)
@androidx.annotation.RequiresPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
@Composable
fun DeviceScreen(viewModel: DeviceViewModel = viewModel()) {
    BluetoothPermissionBox {
        val context = LocalContext.current

        val devices by viewModel.deviceList.collectAsState()
        val isConnected by viewModel.isConnected.collectAsState()
        val isConnecting by viewModel.isConnecting.collectAsState()
        val isDetecting by viewModel.isDetecting.collectAsState()
        val activeRecord by viewModel.activeRecord.collectAsState()
        val isScanning by viewModel.isScanning.collectAsState()

        var selectedDevice by remember { mutableStateOf<String?>(null) }
        var selectedTimedDuration by remember { mutableStateOf("6 小时") }
        var selectedInterval by remember { mutableStateOf("1 分钟") }
        var selectedContinuousDuration by remember { mutableStateOf("15 分钟") }

        val personalVM: PersonalViewModel = viewModel()
        val currentUser by personalVM.currentUser.collectAsState()

        val petVM: PetViewModel = viewModel()
        val petList by petVM.pets.collectAsState()

        var selectedPet by remember { mutableStateOf<Pet?>(null) }
        var showPetDialog by remember { mutableStateOf(false) }
        var pendingDetectionType by remember { mutableStateOf("none") }
        var showTimedSettingsDialog by remember { mutableStateOf(false) }
        var showContinuousSettingsDialog by remember { mutableStateOf(false) }

        // 自动设置双通道模式（BLE 优先）
        LaunchedEffect(Unit) {
            viewModel.setBluetoothMode(BluetoothMode.BLE)
        }

        LaunchedEffect(currentUser) {
            currentUser?.let { petVM.loadPets(it.id) }
        }

        if (isConnecting && selectedDevice != null) {
            ConnectingDialog(selectedDevice!!)
        }

        if (showPetDialog) {
            PetSelectionDialog(
                petList = petList,
                onDismiss = { showPetDialog = false },
                onConfirm = {
                    selectedPet = it
                    showPetDialog = false
                    val userId = currentUser?.id ?: return@PetSelectionDialog
                    if (pendingDetectionType == "timed") {
                        val interval = selectedInterval.removeSuffix(" 分钟").toInt() * 60
                        val duration = selectedTimedDuration.removeSuffix(" 小时").toInt() * 3600
                        viewModel.sendTimedDetection(userId, it.id, interval, duration)
                    } else if (pendingDetectionType == "continuous") {
                        val duration = selectedContinuousDuration.removeSuffix(" 分钟").toInt() * 60
                        viewModel.sendContinuousDetection(userId, it.id, duration)
                    }
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmBackground)
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // ── 标题 ──────────────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_dog_cute),
                    contentDescription = null,
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        "蓝牙设备",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "自动双通道检测（BLE + SPP）",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── 设备连接区域 ──────────────────────────────────────────
            DeviceConnectionSection(
                context = context,
                deviceList = devices,
                selectedDevice = selectedDevice,
                isConnected = isConnected,
                isConnecting = isConnecting,
                isScanning = isScanning,
                onDeviceSelect = { selectedDevice = it },
                onScan = { viewModel.scanForDevices(context) },
                onConnect = { viewModel.connectToDevice(it, context) },
                onDisconnect = { viewModel.disconnectDevice() }
            )

            Spacer(modifier = Modifier.height(20.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(16.dp))

            // ── 检测方式标题 ───────────────────────────────────────────
            Text(
                "选择检测方式",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "点击卡片配置参数并开始检测",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            // ── 定时检测 & 连续监测 并排卡片 ─────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 定时检测
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = isConnected) { showTimedSettingsDialog = true },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isConnected) WarmSurfaceVariant else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(if (isConnected) 4.dp else 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🕒", fontSize = 34.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "定时检测",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "间隔定期采样",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            if (isConnected) "点击配置" else "请先连接",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isConnected) PeachPrimary else TextSecondary
                        )
                    }
                }

                // 连续监测
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = isConnected) { showContinuousSettingsDialog = true },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isConnected) WarmSurfaceVariant else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(if (isConnected) 4.dp else 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📈", fontSize = 34.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "连续监测",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "实时持续采样",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            if (isConnected) "点击配置" else "请先连接",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isConnected) PeachPrimary else TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── 停止按钮 ──────────────────────────────────────────────
            Button(
                onClick = { viewModel.sendStopCommand() },
                enabled = isDetecting,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text("⏹ 停止检测", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            // ── 检测状态区 ────────────────────────────────────────────
            DetectionStatusSection(record = if (isDetecting) activeRecord else null)
        }

        // ── 定时检测设置弹窗 ──────────────────────────────────────────
        if (showTimedSettingsDialog) {
            DetectionSettingsDialog(
                title = "🕒 定时检测设置",
                durationOptions = listOf("6 小时", "12 小时", "18 小时", "24 小时"),
                intervalOptions = listOf("1 分钟", "5 分钟", "10 分钟", "15 分钟"),
                defaultDuration = selectedTimedDuration,
                defaultInterval = selectedInterval,
                showInterval = true,
                onDismiss = { showTimedSettingsDialog = false },
                onConfirm = { duration, interval ->
                    selectedTimedDuration = duration
                    selectedInterval = interval ?: selectedInterval
                    showTimedSettingsDialog = false
                    val userId = currentUser?.id ?: return@DetectionSettingsDialog
                    petVM.loadPets(userId)
                    if (petList.isEmpty()) {
                        Toast.makeText(context, "请先添加宠物", Toast.LENGTH_SHORT).show()
                        return@DetectionSettingsDialog
                    }
                    pendingDetectionType = "timed"
                    showPetDialog = true
                }
            )
        }

        // ── 连续监测设置弹窗 ──────────────────────────────────────────
        if (showContinuousSettingsDialog) {
            DetectionSettingsDialog(
                title = "📈 连续监测设置",
                durationOptions = listOf("15 分钟", "30 分钟", "60 分钟"),
                intervalOptions = emptyList(),
                defaultDuration = selectedContinuousDuration,
                defaultInterval = "",
                showInterval = false,
                onDismiss = { showContinuousSettingsDialog = false },
                onConfirm = { duration, _ ->
                    selectedContinuousDuration = duration
                    showContinuousSettingsDialog = false
                    val userId = currentUser?.id ?: return@DetectionSettingsDialog
                    petVM.loadPets(userId)
                    if (petList.isEmpty()) {
                        Toast.makeText(context, "请先添加宠物", Toast.LENGTH_SHORT).show()
                        return@DetectionSettingsDialog
                    }
                    pendingDetectionType = "continuous"
                    showPetDialog = true
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.sendStopCommand() },
                enabled = isDetecting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("停止检测")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider()
            Spacer(modifier = Modifier.height(12.dp))

            DetectionStatusSection(record = if (isDetecting) activeRecord else null)

            // --- 调试模块 ---
            Spacer(modifier = Modifier.height(16.dp))
            Divider()

            val isDebugMode by viewModel.isDebugModeEnabled.collectAsState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isDebugMode,
                    onCheckedChange = { viewModel.toggleDebugMode(it) }
                )
                Text("开启调试模式 (查看实时数据)")
            }

            if (isDebugMode) {
                val latestRawDataList by viewModel.latestRawData.collectAsState()
                val latestProcessedDataList by viewModel.latestProcessedData.collectAsState()

                Text("原始数据 (5个 16-bit 十进制 ADC 值):", style = MaterialTheme.typography.labelMedium)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(4.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = latestRawDataList.joinToString("\n"),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text("计算后数据 (4个最终十进制浮点值):", style = MaterialTheme.typography.labelMedium)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(4.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = latestProcessedDataList.joinToString("\n"),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetectionSettingsDialog(
    title: String,
    durationOptions: List<String>,
    intervalOptions: List<String>,
    defaultDuration: String,
    defaultInterval: String,
    showInterval: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (duration: String, interval: String?) -> Unit
) {
    var selectedDuration by remember { mutableStateOf(defaultDuration) }
    var selectedInterval by remember { mutableStateOf(defaultInterval) }
    var expandedDuration by remember { mutableStateOf(false) }
    var expandedInterval by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expandedDuration,
                    onExpandedChange = { expandedDuration = !expandedDuration }
                ) {
                    TextField(
                        value = selectedDuration,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("持续时间") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedDuration) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDuration,
                        onDismissRequest = { expandedDuration = false }
                    ) {
                        durationOptions.forEach {
                            DropdownMenuItem(text = { Text(it) }, onClick = {
                                selectedDuration = it
                                expandedDuration = false
                            })
                        }
                    }
                }

                if (showInterval) {
                    ExposedDropdownMenuBox(
                        expanded = expandedInterval,
                        onExpandedChange = { expandedInterval = !expandedInterval }
                    ) {
                        TextField(
                            value = selectedInterval,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("检测间隔") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedInterval) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedInterval,
                            onDismissRequest = { expandedInterval = false }
                        ) {
                            intervalOptions.forEach {
                                DropdownMenuItem(text = { Text(it) }, onClick = {
                                    selectedInterval = it
                                    expandedInterval = false
                                })
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedDuration, if (showInterval) selectedInterval else null) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
            ) { Text("开始检测") }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) { Text("取消") }
        }
    )
}
>>>>>>> 0b9405a (feat: update UI - paw icon, gallery dialog, random avatars, record archive by date)
