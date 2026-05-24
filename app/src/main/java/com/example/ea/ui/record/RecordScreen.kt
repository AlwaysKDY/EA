package com.example.ea.ui.record

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.ea.model.RecordWithUserAndPet
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.PeachPrimaryLight
import com.example.ea.ui.theme.TextPrimary
import com.example.ea.ui.theme.TextSecondary
import com.example.ea.ui.theme.WarmBackground
import com.example.ea.ui.theme.WarmSurfaceVariant
import com.example.ea.viewmodel.PersonalViewModel
import com.example.ea.viewmodel.RecordViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TreeMap

// 同色系两个深度，用于相邻记录区分
private val RecordBgEven = Color(0xFFFFF5EE)   // 极浅暖白
private val RecordBgOdd  = Color(0xFFFFECDB)   // WarmSurfaceVariant 深一档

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

    // 按日期分组，最新日期在前
    val grouped = remember(recordList) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val map = TreeMap<String, MutableList<RecordWithUserAndPet>>(compareByDescending { it })
        recordList.forEach { item ->
            val key = fmt.format(Date(item.record.timestamp))
            map.getOrPut(key) { mutableListOf() }.add(item)
        }
        map
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
            // 标题区
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = PeachPrimary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "检测记录",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            if (!diagnosis.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PeachPrimaryLight)
                ) {
                    Text(
                        "📋 $diagnosis",
                        modifier = Modifier.padding(10.dp),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (grouped.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("暂无检测记录", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    grouped.forEach { (date, items) ->
                        // 日期标题行
                        item(key = "header_$date") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalDivider(
                                    modifier = Modifier.width(10.dp),
                                    color = PeachPrimary,
                                    thickness = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    date,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PeachPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = PeachPrimaryLight,
                                    thickness = 1.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "${items.size} 条",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        // 该日期下的记录（交替色）
                        itemsIndexed(items, key = { _, item -> item.record.id }) { index, item ->
                            RecordItem(
                                item = item,
                                isDoctor = isDoctor,
                                bgColor = if (index % 2 == 0) RecordBgEven else RecordBgOdd,
                                onClick = { navController.navigate("chart/${item.record.id}") },
                                onToggleConsult = { newState ->
                                    viewModel.toggleConsultStatus(item.record.id, newState)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecordItem(
    item: RecordWithUserAndPet,
    isDoctor: Boolean,
    bgColor: Color,
    onClick: () -> Unit,
    onToggleConsult: (Boolean) -> Unit
) {
    val record = item.record
    var isConsulted by remember { mutableStateOf(record.isConsulted) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            // 第一行：设备名 + 时间
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    record.deviceName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    formatTime(record.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            // 第二行：模式/时长/间隔 + 宠物/用户
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val modeInfo = buildString {
                    append("${record.mode} · ${record.duration}s")
                    if (record.interval != null) append(" · 间隔${record.interval}s")
                }
                Text(modeInfo, fontSize = 12.sp, color = TextSecondary)
                val extra = when {
                    isDoctor && !item.userName.isNullOrEmpty() -> "👤 ${item.userName}"
                    !item.petName.isNullOrEmpty() -> "🐾 ${item.petName}"
                    else -> ""
                }
                if (extra.isNotEmpty()) Text(extra, fontSize = 12.sp, color = TextSecondary)
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 操作行
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onClick,
                    modifier = Modifier.height(32.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PeachPrimary),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                ) {
                    Text("查看详情", fontSize = 12.sp)
                }
                if (!isDoctor) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isConsulted,
                            onCheckedChange = {
                                isConsulted = it
                                onToggleConsult(it)
                            },
                            colors = CheckboxDefaults.colors(checkedColor = PeachPrimary),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("医生问诊", fontSize = 12.sp, color = TextSecondary)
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

@SuppressLint("SimpleDateFormat")
private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm")
    return sdf.format(Date(timestamp))
}

