package com.example.ea.ui.chart.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ea.model.DataPointEntity

@Composable
fun DataPointTable(dataPoints: List<DataPointEntity>) {
    if (dataPoints.isEmpty()) return

    Spacer(modifier = Modifier.height(16.dp))
    Text("📊 数据明细", style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(8.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("时间", modifier = Modifier.weight(2f), style = MaterialTheme.typography.labelSmall)
        Text("Na", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
        Text("K", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
        Text("Ca", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
        Text("pH", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
    }

    Divider(modifier = Modifier.padding(vertical = 4.dp))

    dataPoints.forEach { point ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(point.timestamp), modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodySmall)
            Text("${point.na}", Modifier.weight(1f))
            Text("${point.k}", Modifier.weight(1f))
            Text("${point.ca}", Modifier.weight(1f))
            Text("${point.ph}", Modifier.weight(1f))
        }
        Divider()
    }
}

