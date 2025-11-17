package com.example.ea.ui.device.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Refresh // ✅ 新增
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceConnectionSection(
    context: Context,
    deviceList: List<String>,
    selectedDevice: String?,
    isConnected: Boolean,
    isConnecting: Boolean,
    isScanning: Boolean, // ✅ 新增 isScanning
    onDeviceSelect: (String) -> Unit,
    onScan: () -> Unit,
    onConnect: (String) -> Unit,
    onDisconnect: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    fun getDeviceName(identifier: String?) = identifier?.split("|")?.firstOrNull() ?: ""

    Row(verticalAlignment = Alignment.CenterVertically) {
        // ✅ 修改扫描按钮以显示加载状态
        Button(
            onClick = onScan,
            enabled = !isScanning && !isConnecting // ✅ 扫描时或连接时禁用
        ) {
            if (isScanning) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("扫描中...")
            } else {
                Icon(Icons.Default.Refresh, contentDescription = "扫描设备")
                Spacer(modifier = Modifier.width(4.dp))
                Text("扫描设备")
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // ✅ 禁用设备下拉菜单
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {
                if (!isScanning && !isConnecting) { // ✅ 扫描或连接时不允许展开
                    expanded = !expanded
                }
            }
        ) {
            TextField(
                value = getDeviceName(selectedDevice),
                onValueChange = {},
                readOnly = true,
                label = { Text("选择设备") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier.menuAnchor(),
                enabled = !isScanning && !isConnecting // ✅ 禁用
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                deviceList.forEach { identifier ->
                    DropdownMenuItem(
                        text = { Text(getDeviceName(identifier)) },
                        onClick = {
                            onDeviceSelect(identifier)
                            expanded = false
                        }
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
        Button(
            onClick = {
                if (selectedDevice != null) {
                    onConnect(selectedDevice)
                } else {
                    Toast.makeText(context, "请先选择设备", Toast.LENGTH_SHORT).show()
                }
            },
            // ✅ 扫描时、连接时或已连接时禁用
            enabled = !isConnected && !isConnecting && !isScanning && selectedDevice != null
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
            onClick = onDisconnect,
            // ✅ 只有在已连接且不忙于检测时才允许断开
            enabled = isConnected
        ) {
            Icon(Icons.Default.Cancel, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text("断开连接")
        }
    }
}