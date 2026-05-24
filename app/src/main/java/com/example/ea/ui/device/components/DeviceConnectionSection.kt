package com.example.ea.ui.device.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.PeachPrimaryLight
import com.example.ea.ui.theme.WarmBackground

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

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // ── 连接状态指示栏 ────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when {
                            isConnected -> Color(0xFFE8F5E9)
                            isConnecting -> Color(0xFFFFF8E1)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 状态圆点
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isConnected -> Color(0xFF4CAF50)
                                    isConnecting -> Color(0xFFFF9800)
                                    else -> Color(0xFFBDBDBD)
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = if (isConnected) Icons.Default.BluetoothConnected else Icons.Default.Bluetooth,
                        contentDescription = null,
                        tint = when {
                            isConnected -> Color(0xFF4CAF50)
                            isConnecting -> Color(0xFFFF9800)
                            else -> Color(0xFF9E9E9E)
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isConnected -> "已连接：${selectedDevice ?: ""}"
                            isConnecting -> "连接中，请稍候..."
                            else -> "未连接任何设备"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isConnected) FontWeight.SemiBold else FontWeight.Normal,
                        color = when {
                            isConnected -> Color(0xFF2E7D32)
                            isConnecting -> Color(0xFFE65100)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                if (isConnected) {
                    TextButton(
                        onClick = onDisconnect,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("断开", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ── 设备选择 + 扫描 ─────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedDevice ?: "",
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text("选择蓝牙设备") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PeachPrimary,
                            unfocusedBorderColor = PeachPrimaryLight
                        ),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        if (deviceList.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("未发现设备，请先扫描", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                onClick = { expanded = false }
                            )
                        } else {
                            deviceList.forEach { device ->
                                DropdownMenuItem(
                                    text = { Text(device) },
                                    onClick = {
                                        onDeviceSelect(device)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // 扫描按钮
                Button(
                    onClick = onScan,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PeachPrimaryLight,
                        contentColor = PeachPrimary
                    )
                ) {
                    Icon(Icons.Default.Search, contentDescription = "扫描", modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── 连接按钮 ────────────────────────────────────────────────
            Button(
                onClick = {
                    if (selectedDevice != null) {
                        onConnect(selectedDevice)
                    } else {
                        Toast.makeText(context, "请先选择蓝牙设备", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = !isConnected && !isConnecting,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
            ) {
                if (isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = PeachPrimaryLight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("正在连接...")
                } else {
                    Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("连接设备")
                }
            }
        }
    }
}