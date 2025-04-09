package com.example.ea.ui.chart.components

import android.graphics.Color
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ea.model.DataPointEntity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

@Composable
fun MovingChart(
    data: List<DataPointEntity>,
    windowSize: Int = 5
) {
    if (data.size < windowSize) return

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MovingAvgSubChart("Na", data, { it.na }, 100f, 160f, windowSize)
        MovingAvgSubChart("K", data, { it.k }, 3f, 8f, windowSize)
        MovingAvgSubChart("Ca", data, { it.ca }, 1f, 5f, windowSize)
        MovingAvgSubChart("pH", data, { it.ph }, 6f, 8f, windowSize)
    }
}

@Composable
fun MovingAvgSubChart(
    label: String,
    data: List<DataPointEntity>,
    selector: (DataPointEntity) -> Float,
    yMin: Float,
    yMax: Float,
    windowSize: Int
) {
    fun safeMovingAverage(values: List<Float>, window: Int): List<Entry> {
        return values.mapIndexedNotNull { i, _ ->
            val from = maxOf(0, i - window + 1)
            val sub = values.subList(from, i + 1).filter { it.isFinite() }
            val avg = if (sub.isNotEmpty()) sub.average().toFloat() else null
            if (avg != null && avg.isFinite()) Entry(i.toFloat(), avg) else null
        }
    }

    val values = data.map(selector).filter { it.isFinite() }

    if (values.size < windowSize) return
    val entries = safeMovingAverage(values, windowSize)
    if (entries.isEmpty()) return

    Column {
        Text("$label 滑动均值", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(androidx.compose.ui.graphics.Color(0xFFE3F2FD))
                .padding(8.dp)
        ) {
            AndroidView(factory = { context ->
                LineChart(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        400
                    )

                    description = Description().apply { text = "" }

                    xAxis.apply {
                        position = XAxis.XAxisPosition.BOTTOM
                        granularity = 1f
                        setDrawGridLines(false)
                    }

                    axisLeft.axisMinimum = yMin
                    axisLeft.axisMaximum = yMax
                    axisRight.isEnabled = false

                    val dataSet = LineDataSet(entries, "$label 平滑").apply {
                        color = Color.BLUE
                        lineWidth = 2f
                        setDrawCircles(false)
                        setDrawValues(false)
                    }

                    this.data = LineData(dataSet)
                    legend.isEnabled = false
                    invalidate()
                }
            })
        }
    }
}
