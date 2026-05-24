package com.example.ea.ui.device.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.WarmSurfaceVariant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetectionCard(
    mode: String,
    durationOptions: List<String>,
    intervalOptions: List<String> = emptyList(),
    defaultDuration: String,
    defaultInterval: String = "",
    onStartDetect: (selectedDuration: Int, selectedInterval: Int?) -> Unit
) {
    var selectedDuration by remember { mutableStateOf(defaultDuration) }
    var selectedInterval by remember { mutableStateOf(defaultInterval) }

    var expandedDuration by remember { mutableStateOf(false) }
    var expandedInterval by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = WarmSurfaceVariant),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                if (mode == "timed") "🕒 定时检测" else "📈 连续检测",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(10.dp))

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

            if (mode == "timed") {
                Spacer(modifier = Modifier.height(10.dp))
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

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val durationSec = selectedDuration.filter { it.isDigit() }.toInt() * 60
                    val intervalSec = if (mode == "timed") selectedInterval.filter { it.isDigit() }.toInt() * 60 else null
                    onStartDetect(durationSec, intervalSec)
                },
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary)
            ) {
                Text("开始${if (mode == "timed") "定时" else "连续"}检测")
            }
        }
    }
}
