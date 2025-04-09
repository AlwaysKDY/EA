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
fun StackedBarChart(data: List<DataPointEntity>) {
    if (data.isEmpty()) return

    val entries = data.mapIndexed { index, point ->
        BarEntry(
            index.toFloat(),
            floatArrayOf(
                point.na / 10f, // ✅ 对 Na 进行缩放
                point.k,
                point.ca,
                point.ph
            )
        )
    }

    val colors = listOf(
        Color.rgb(70, 130, 180),  // Na (÷10)
        Color.rgb(144, 238, 144), // K
        Color.rgb(255, 165, 0),   // Ca
        Color.rgb(255, 99, 132)   // pH
    )

    val labels = listOf("Na (÷10)", "K", "Ca", "pH")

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
                    setDrawGridLines(false)
                    valueFormatter = IndexAxisValueFormatter(
                        data.indices.map { "第${it + 1}次" }
                    )
                }

                axisLeft.axisMinimum = 0f
                axisRight.isEnabled = false

                val dataSet = BarDataSet(entries, "各项电解质").apply {
                    setColors(colors)
                    stackLabels = labels.toTypedArray()
                    setDrawValues(false) // ✅ 取消顶部数值
                }

                this.data = BarData(dataSet).apply {
                    barWidth = 0.9f
                }

                legend.isEnabled = true
                invalidate()
            }
        })
    }
}

