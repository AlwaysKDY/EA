package com.example.ea.ui.screen

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ea.bluetooth.BluetoothPermissionBox
import com.example.ea.model.Pet
import com.example.ea.ui.components.PetSelectionDialog
import com.example.ea.viewmodel.DeviceViewModel
import com.example.ea.viewmodel.PersonalViewModel
import com.example.ea.viewmodel.PetViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.S)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceScreen(viewModel: DeviceViewModel = viewModel()) {
    BluetoothPermissionBox {
        val context = LocalContext.current
        val devices by viewModel.deviceList.collectAsState()
        val isConnected by viewModel.isConnected.collectAsState()
        val isConnecting by viewModel.isConnecting.collectAsState()
        val isDetecting by viewModel.isDetecting.collectAsState()
        val activeRecord by viewModel.activeRecord.collectAsState()

        val expandedDeviceList = remember { mutableStateOf(false) }
        val expandedTimedDuration = remember { mutableStateOf(false) }
        val expandedInterval = remember { mutableStateOf(false) }
        val expandedContinuousDuration = remember { mutableStateOf(false) }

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

        LaunchedEffect(currentUser) {
            currentUser?.let {
                petVM.loadPets(it.id)
            }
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
            Spacer(modifier = Modifier.height(16.dp))

            // 设备选择行
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { viewModel.scanDevices(context) }) {
                    Text("扫描设备")
                }
                Spacer(modifier = Modifier.width(12.dp))
                ExposedDropdownMenuBox(
                    expanded = expandedDeviceList.value,
                    onExpandedChange = { expandedDeviceList.value = !expandedDeviceList.value }
                ) {
                    TextField(
                        value = selectedDevice ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("选择设备") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedDeviceList.value) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDeviceList.value,
                        onDismissRequest = { expandedDeviceList.value = false }
                    ) {
                        devices.forEach {
                            DropdownMenuItem(text = { Text(it) }, onClick = {
                                selectedDevice = it
                                expandedDeviceList.value = false
                            })
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        selectedDevice?.let {
                            viewModel.connectToDevice(it, context)
                        } ?: Toast.makeText(context, "请先选择设备", Toast.LENGTH_SHORT).show()
                    },
                    enabled = !isConnected && !isConnecting
                ) {
                    if (isConnecting) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("连接中...")
                    } else {
                        Icon(Icons.Default.Bluetooth, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("连接")
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = { viewModel.disconnectDevice() },
                    enabled = isConnected
                ) {
                    Icon(Icons.Default.Cancel, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("断开连接")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider()

            // 定时检测
            Card(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("🕒 定时检测", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        ExposedDropdownMenuBox(
                            expanded = expandedTimedDuration.value,
                            onExpandedChange = { expandedTimedDuration.value = !expandedTimedDuration.value },
                            modifier = Modifier.weight(1f)
                        ) {
                            TextField(
                                value = selectedTimedDuration,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("持续时间") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTimedDuration.value) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedTimedDuration.value,
                                onDismissRequest = { expandedTimedDuration.value = false }
                            ) {
                                listOf("6 小时", "12 小时", "18 小时", "24 小时").forEach {
                                    DropdownMenuItem(text = { Text(it) }, onClick = {
                                        selectedTimedDuration = it
                                        expandedTimedDuration.value = false
                                    })
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        ExposedDropdownMenuBox(
                            expanded = expandedInterval.value,
                            onExpandedChange = { expandedInterval.value = !expandedInterval.value },
                            modifier = Modifier.weight(1f)
                        ) {
                            TextField(
                                value = selectedInterval,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("检测间隔") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedInterval.value) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedInterval.value,
                                onDismissRequest = { expandedInterval.value = false }
                            ) {
                                listOf("1 分钟", "5 分钟", "10 分钟", "15 分钟").forEach {
                                    DropdownMenuItem(text = { Text(it) }, onClick = {
                                        selectedInterval = it
                                        expandedInterval.value = false
                                    })
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val userId = currentUser?.id ?: return@Button
                            petVM.loadPets(userId)
                            pendingDetectionType = "timed"
                            showPetDialog = true
                        },
                        enabled = isConnected && !isDetecting,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("开始定时检测")
                    }

                    Text("⚠ 每轮检测约持续 5~10 秒", style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 连续检测
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("📈 连续检测", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedContinuousDuration.value,
                        onExpandedChange = { expandedContinuousDuration.value = !expandedContinuousDuration.value }
                    ) {
                        TextField(
                            value = selectedContinuousDuration,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("持续时间") },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedContinuousDuration.value,
                            onDismissRequest = { expandedContinuousDuration.value = false }) {
                            listOf("15 分钟", "30 分钟", "60 分钟").forEach {
                                DropdownMenuItem(text = { Text(it) }, onClick = {
                                    selectedContinuousDuration = it
                                    expandedContinuousDuration.value = false
                                })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val userId = currentUser?.id ?: return@Button
                            petVM.loadPets(userId)
                            if (petList.isEmpty()) {
                                Toast.makeText(context, "请先添加宠物", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            pendingDetectionType = "continuous"
                            showPetDialog = true
                        },
                        enabled = isConnected && !isDetecting,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("开始连续检测")
                    }

                    Text("⚠ 默认每秒采样一次", style = MaterialTheme.typography.labelSmall)
                }
            }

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

            if (isDetecting && activeRecord != null) {
                val formatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
                val startTime = Date(activeRecord!!.timestamp)
                val endTime = Date(activeRecord!!.timestamp + activeRecord!!.duration * 1000L)
                val elapsed = System.currentTimeMillis() - activeRecord!!.timestamp
                val progress = (elapsed / (activeRecord!!.duration * 1000f)).coerceIn(0f, 1f)

                Column {
                    Text("⏱️ 开始时间：${formatter.format(startTime)}")
                    Text("⌛ 当前状态：检测中")
                    Text("⏳ 预计结束：${formatter.format(endTime)}")
                    Text("⚙ 模式：${activeRecord!!.mode}" + (activeRecord!!.interval?.let { "，每 $it 秒" } ?: ""))
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(progress = progress)
                }
            } else {
                Text("设备状态：空闲", color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
