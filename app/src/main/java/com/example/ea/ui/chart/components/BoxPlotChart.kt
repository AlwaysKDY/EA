package com.example.ea.ui.chart.components

import android.graphics.Color
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ea.model.DataPointEntity
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable
fun BoxPlotChart(data: List<DataPointEntity>) {
    if (data.isEmpty()) return

    val indicators = listOf(
        "Na (÷10)" to data.map { it.na / 10f }, // ✅ Na 缩放
        "K" to data.map { it.k },
        "Ca" to data.map { it.ca },
        "pH" to data.map { it.ph }
    )

    val entries = mutableListOf<BarEntry>()
    val labels = mutableListOf<String>()

    indicators.forEachIndexed { index, (label, values) ->
        val sorted = values.sorted()
        if (sorted.size < 3) return@forEachIndexed

        val q1 = percentile(sorted, 25)
        val q2 = percentile(sorted, 50)
        val q3 = percentile(sorted, 75)
        val max = sorted.last()

        val stack = floatArrayOf(
            q1,
            q2 - q1,
            q3 - q2,
            max - q3
        )
        entries.add(BarEntry(index.toFloat(), stack))
        labels.add(label)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(androidx.compose.ui.graphics.Color(0xFFE3F2FD))
            .padding(8.dp)
    ) {
        AndroidView(factory = { context ->
            BarChart(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    500
                )

                description = Description().apply { text = "" }

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    granularity = 1f
                    valueFormatter = IndexAxisValueFormatter(labels)
                }

                axisLeft.axisMinimum = 0f
                axisRight.isEnabled = false

                val dataSet = BarDataSet(entries, "统计分布").apply {
                    setColors(
                        Color.rgb(200, 200, 200), // Q1
                        Color.rgb(150, 150, 255), // Q2 - Q1
                        Color.rgb(100, 200, 255), // Q3 - Q2
                        Color.rgb(80, 80, 200)    // Max - Q3
                    )
                    stackLabels = arrayOf("Q1", "中位数", "Q3", "最大值")
                    setDrawValues(false) // ✅ 取消数值显示
                }

                this.data = BarData(dataSet).apply {
                    barWidth = 0.6f
                }

                legend.isEnabled = true
                invalidate()
            }
        })
    }
}

fun percentile(sorted: List<Float>, p: Int): Float {
    if (sorted.isEmpty()) return 0f
    val k = (p / 100.0) * (sorted.size - 1)
    val f = k.toInt()
    val c = k - f
    return if (f + 1 < sorted.size)
        (sorted[f] + c * (sorted[f + 1] - sorted[f])).toFloat()
    else
        sorted.last().toFloat()
}
