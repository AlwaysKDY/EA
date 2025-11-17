package com.example.ea.ui.device

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ea.bluetooth.BluetoothManager.BluetoothMode
import com.example.ea.bluetooth.BluetoothPermissionBox
import com.example.ea.model.Pet
import com.example.ea.ui.device.components.ConnectingDialog
import com.example.ea.ui.device.components.DetectionStatusSection
import com.example.ea.ui.device.components.DeviceConnectionSection
import com.example.ea.ui.device.components.DeviceDetectionCard
import com.example.ea.ui.device.components.PetSelectionDialog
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

        val bluetoothModes = listOf("BLE", "SPP")
        var expanded by remember { mutableStateOf(false) }
        var selectedMode by remember { mutableStateOf("BLE") }

        LaunchedEffect(currentUser) {
            currentUser?.let {
                petVM.loadPets(it.id)
            }
        }

        val showConnectingDialog = isConnecting && selectedDevice != null
        if (showConnectingDialog) {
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("蓝牙设备连接", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                TextField(
                    readOnly = true,
                    value = selectedMode,
                    onValueChange = {},
                    label = { Text("连接方式") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    bluetoothModes.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode) },
                            onClick = {
                                selectedMode = mode
                                viewModel.setBluetoothMode(
                                    if (mode == "BLE") BluetoothMode.BLE
                                    else BluetoothMode.SPP
                                )
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            DeviceDetectionCard(
                mode = "timed",
                durationOptions = listOf("6 小时", "12 小时", "18 小时", "24 小时"),
                intervalOptions = listOf("1 分钟", "5 分钟", "10 分钟", "15 分钟"),
                defaultDuration = "6 小时",
                defaultInterval = "1 分钟",
                onStartDetect = { duration, interval ->
                    val userId = currentUser?.id ?: return@DeviceDetectionCard
                    petVM.loadPets(userId)
                    if (petList.isEmpty()) {
                        Toast.makeText(context, "请先添加宠物", Toast.LENGTH_SHORT).show()
                        return@DeviceDetectionCard
                    }
                    pendingDetectionType = "timed"
                    showPetDialog = true
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            DeviceDetectionCard(
                mode = "continuous",
                durationOptions = listOf("15 分钟", "30 分钟", "60 分钟"),
                defaultDuration = "15 分钟",
                onStartDetect = { duration, _ ->
                    val userId = currentUser?.id ?: return@DeviceDetectionCard
                    petVM.loadPets(userId)
                    if (petList.isEmpty()) {
                        Toast.makeText(context, "请先添加宠物", Toast.LENGTH_SHORT).show()
                        return@DeviceDetectionCard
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


            // ✅ --- 调试模块 (已修改标签) ---
            Spacer(modifier = Modifier.height(16.dp))
            Divider()

            // 1. 调试模式开关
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

            // 2. 仅在开启时显示数据
            if (isDebugMode) {
                val latestRawDataList by viewModel.latestRawData.collectAsState()
                val latestProcessedDataList by viewModel.latestProcessedData.collectAsState()

                // ✅ 修改：更新标签
                Text(
                    "原始数据 (5个 16-bit 十进制 ADC 值):",
                    style = MaterialTheme.typography.labelMedium
                )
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

                // ✅ 修改：更新标签
                Text(
                    "计算后数据 (4个最终十进制浮点值):",
                    style = MaterialTheme.typography.labelMedium
                )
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
            // ✅ --- 调试模块结束 ---


        }
    }
}