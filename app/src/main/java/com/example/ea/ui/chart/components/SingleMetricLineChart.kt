package com.example.ea.ui.chart.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.ea.model.DataPointEntity
import com.example.ea.ui.chart.components.charts.LineChartView
import com.github.mikephil.charting.data.Entry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SingleMetricLineChart(data: List<DataPointEntity>) {
    val metrics = listOf("Na", "K", "Ca", "pH")
    var selectedIndex by remember { mutableIntStateOf(0) }
    val selectedMetric = metrics[selectedIndex]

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
        else -> 10f
    }

    Column {
        TabRow(
            selectedTabIndex = selectedIndex,
            modifier = Modifier.fillMaxWidth(),
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            metrics.forEachIndexed { index, label ->
                Tab(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    text = { Text(label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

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
