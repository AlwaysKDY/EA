package com.example.ea.ui.chart.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.ea.model.DataPointEntity
import com.example.ea.ui.components.LineChartView
import com.github.mikephil.charting.data.Entry
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SingleMetricLineChart(data: List<DataPointEntity>) {
    val metrics = listOf("Na", "K", "Ca", "pH")
    var selectedMetric by remember { mutableStateOf("Na") }

    val valueSelector = when (selectedMetric) {
        "Na" -> { p: DataPointEntity -> p.na }
        "K"  -> { p: DataPointEntity -> p.k }
        "Ca" -> { p: DataPointEntity -> p.ca }
        "pH" -> { p: DataPointEntity -> p.ph }
        else -> { p: DataPointEntity -> p.na }
    }

    val entries = data.mapIndexedNotNull { index, point ->
        val v = valueSelector(point)
        if (v.isFinite()) Entry(index.toFloat(), v) else null
    }

    val timeLabels = data.map { formatTime(it.timestamp) }

    val yMax = when (selectedMetric) {
        "Na" -> 160f
        "K" -> 6f
        "Ca" -> 3f
        "pH" -> 8f
        else -> 100f
    }

    Column {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            metrics.forEach { label ->
                FilterChip(
                    selected = selectedMetric == label,
                    onClick = { selectedMetric = label },
                    label = { Text(label) }
                )
            }
        }

        LineChartView(
            title = "$selectedMetric 浓度",
            entries = entries,
            timeLabels = timeLabels,
            lineColor = MaterialTheme.colorScheme.primary.toArgb(),
            yAxisLabel = if (selectedMetric == "pH") "" else "mmol/L",
            dynamicYMax = yMax
        )
    }
}

fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
