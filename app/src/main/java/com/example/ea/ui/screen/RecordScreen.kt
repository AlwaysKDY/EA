package com.example.ea.ui.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.ea.model.RecordEntity
import com.example.ea.navigation.Destinations
import com.example.ea.viewmodel.RecordViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RecordScreen(
    navController: NavController,
    viewModel: RecordViewModel = viewModel()
) {
    val recordList by viewModel.recordList.collectAsState()
    val diagnosis by viewModel.diagnosis.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadRecords()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("检测记录", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        if (!diagnosis.isNullOrEmpty()) {
            Text(
                text = "📋 诊断结果：$diagnosis",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        LazyColumn {
            items(recordList) { record ->
                RecordItem(
                    record = record,
                    onClick = { navController.navigate(Destinations.chart(record.id)) },
                    onDelete = { viewModel.deleteRecord(record.id) }
                )
            }
        }

        Button(onClick = { viewModel.insertMockData() }) {
            Text("🧪 插入模拟数据")
        }
    }
}

@Composable
fun RecordItem(
    record: RecordEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("设备：${record.deviceName}", style = MaterialTheme.typography.bodyLarge)
            Text("模式：${record.mode}，时长：${record.duration}s", style = MaterialTheme.typography.bodyMedium)
            if (record.interval != null) {
                Text("定时间隔：${record.interval}s", style = MaterialTheme.typography.bodySmall)
            }
            Text("时间：${formatTimestamp(record.timestamp)}", style = MaterialTheme.typography.labelSmall)
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = onClick, modifier = Modifier.weight(1f)) {
                    Text("查看详情")
                }
                Spacer(modifier = Modifier.width(8.dp))
                var showDeleteDialog by remember { mutableStateOf(false) }

                TextButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("❌删除记录")
                }
                if (showDeleteDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        title = { Text("确认删除") },
                        text = { Text("确定要删除这条记录吗？此操作将彻底删除相关检测数据。") },
                        confirmButton = {
                            TextButton(onClick = {
                                showDeleteDialog = false
                                onDelete()
                            }) {
                                Text("确认")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteDialog = false }) {
                                Text("取消")
                            }
                        }
                    )
                }
            }
        }
    }
}

@SuppressLint("SimpleDateFormat")
fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
    return sdf.format(Date(timestamp))
}
