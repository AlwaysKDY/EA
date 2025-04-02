package com.example.ea.ui.screen

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ea.bluetooth.BluetoothPermissionBox
import com.example.ea.viewmodel.DeviceViewModel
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
        val currentDevice by viewModel.currentDevice.collectAsState()
        val isConnecting by viewModel.isConnecting.collectAsState()
        val isDetecting by viewModel.isDetecting.collectAsState()

        var expanded by remember { mutableStateOf(false) }
        var selectedDevice by remember { mutableStateOf<String?>(null) }
        var interval by remember { mutableStateOf("") }
        var duration by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("蓝牙设备连接", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { viewModel.scanDevices(context) }) {
                    Text("扫描设备")
                }

                Spacer(modifier = Modifier.width(12.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    TextField(
                        value = selectedDevice ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("可用设备") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier.menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        devices.forEach { device ->
                            DropdownMenuItem(
                                text = { Text(device) },
                                onClick = {
                                    selectedDevice = device
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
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

            Spacer(modifier = Modifier.height(24.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isConnected) "✅ 已连接：$currentDevice" else "❌ 未连接",
                color = if (isConnected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(24.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            Text("检测模式", style = MaterialTheme.typography.titleMedium)

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = interval,
                    onValueChange = { interval = it },
                    label = { Text("定时间隔（秒）") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val seconds = interval.toIntOrNull()
                        if (seconds != null && seconds > 0) {
                            viewModel.sendTimedDetection(seconds)
                        } else {
                            Toast.makeText(context, "请输入合法的时间", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = isConnected && !isDetecting
                ) {
                    Text("定时检测")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("持续时间（秒）") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val seconds = duration.toIntOrNull()
                        if (seconds != null && seconds > 0) {
                            viewModel.sendContinuousDetection(seconds)
                        } else {
                            Toast.makeText(context, "请输入合法的时间", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = isConnected && !isDetecting
                ) {
                    Text("连续检测")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.sendStopCommand() },
                enabled = isDetecting
            ) {
                Text("停止检测")
            }

            Spacer(modifier = Modifier.height(12.dp))

            val activeRecord by viewModel.activeRecord.collectAsState()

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
                    Text("⚙ 设置：${activeRecord!!.mode}" +
                            if (activeRecord!!.interval != null) "，每${activeRecord!!.interval}s" else "")
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(progress = progress)
                }
            } else {
                Text("设备状态：空闲", color = MaterialTheme.colorScheme.secondary)
            }

        }
    }
}
