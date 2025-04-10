package com.example.ea.ui.record

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.ea.model.RecordWithUserAndPet
import com.example.ea.navigation.Destinations
import com.example.ea.viewmodel.PersonalViewModel
import com.example.ea.viewmodel.RecordViewModel
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun RecordScreen(
    navController: NavController,
    viewModel: RecordViewModel = viewModel()
) {
    val recordList by viewModel.recordList.collectAsState()
    val diagnosis by viewModel.diagnosis.collectAsState()
    val isDoctor = viewModel.currentUserRole == "doctor"
    val personalVM: PersonalViewModel = viewModel()
    val currentUser by personalVM.currentUser.collectAsState()

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            viewModel.currentUserId = currentUser!!.id
            viewModel.currentUserRole = currentUser!!.role
            viewModel.loadRecords()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("检测记录", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        if (!diagnosis.isNullOrEmpty()) {
            Text("📋 诊断结果：$diagnosis", color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
        }

        LazyColumn {
            items(recordList) { item ->
                RecordItem(
                    item = item,
                    isDoctor = isDoctor,
                    onClick = { navController.navigate(Destinations.chart(item.record.id)) },
                    onToggleConsult = { newState ->
                        viewModel.toggleConsultStatus(item.record.id, newState)
                    }
                )
            }
        }

        Button(
            onClick = { viewModel.insertMockData() }
        ) {
            Text("🧪 插入模拟数据")
        }

    }
}


@Composable
fun RecordItem(
    item: RecordWithUserAndPet,
    isDoctor: Boolean,
    onClick: () -> Unit,
    onToggleConsult: (Boolean) -> Unit
) {
    val record = item.record
    var isConsulted by remember { mutableStateOf(record.isConsulted) }

    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("设备：${record.deviceName}", style = MaterialTheme.typography.bodyLarge)
            if (!item.petName.isNullOrEmpty()) {
                Text("🐾 宠物：${item.petName}", style = MaterialTheme.typography.bodyMedium)
            }
            if (isDoctor && !item.userName.isNullOrEmpty()) {
                Text("👤 用户：${item.userName}", style = MaterialTheme.typography.bodySmall)
            }
            Text("模式：${record.mode}，时长：${record.duration}s")
            Text("时间：${formatTimestamp(record.timestamp)}")
            if (record.interval != null) {
                Text("定时间隔：${record.interval}s")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = onClick, modifier = Modifier.weight(1f)) {
                    Text("查看详情")
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (!isDoctor) {
                    Row(modifier = Modifier.weight(1f)) {
                        Checkbox(checked = isConsulted, onCheckedChange = {
                            isConsulted = it
                            onToggleConsult(it)
                        })
                        Text("医生问诊")
                    }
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
