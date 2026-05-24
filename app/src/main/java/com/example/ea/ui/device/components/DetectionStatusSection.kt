package com.example.ea.ui.device.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ea.model.RecordEntity
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.PeachPrimaryLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DetectionStatusSection(record: RecordEntity?) {
    if (record == null) {
        Text("设备状态：空闲 🐾", color = MaterialTheme.colorScheme.secondary)
        return
    }

    val formatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val startTime = Date(record.timestamp)
    val endTime = Date(record.timestamp + record.duration * 1000L)
    val elapsed = System.currentTimeMillis() - record.timestamp
    val progress = (elapsed / (record.duration * 1000f)).coerceIn(0f, 1f)

    Column {
        Text("⏱️ 开始时间：${formatter.format(startTime)}")
        Text("⌛ 当前状态：检测中")
        Text("⏳ 预计结束：${formatter.format(endTime)}")
        Text("⚙ 模式：${record.mode}" + (record.interval?.let { "，每 $it 秒" } ?: ""))
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = PeachPrimary,
            trackColor = PeachPrimaryLight
        )
    }
}
