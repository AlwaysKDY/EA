package com.example.ea.ui.chart.components

import android.graphics.Color
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ea.model.DataPointEntity
import com.github.mikephil.charting.charts.RadarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable
fun RadarChart(point: DataPointEntity?) {
    if (point == null) return

    // 归一化处理（Na 缩小 10 倍）
    val labels = listOf("Na (÷10)", "K", "Ca", "pH")
    val values = listOf(point.na / 10f, point.k, point.ca, point.ph)

    val entries = values.map { RadarEntry(it) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(androidx.compose.ui.graphics.Color(0xFFE3F2FD))
            .padding(8.dp)
    ) {
        AndroidView(factory = { context ->
            RadarChart(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    500
                )

                description.isEnabled = false
                webLineWidth = 1f
                webColor = Color.LTGRAY
                webLineWidthInner = 1f
                webColorInner = Color.LTGRAY
                webAlpha = 100

                val dataSet = RadarDataSet(entries, "本次检测").apply {
                    color = Color.BLUE
                    fillColor = Color.CYAN
                    setDrawFilled(true)
                    valueTextSize = 0f // ✅ 取消值显示
                    lineWidth = 2f
                }

                data = RadarData(dataSet)

                xAxis.apply {
                    valueFormatter = IndexAxisValueFormatter(labels)
                    textSize = 14f
                    textColor = Color.DKGRAY
                }

                yAxis.apply {
                    axisMinimum = 0f
                    axisMaximum = 10f // ✅ 统一 Y 范围为 0~10，兼容 Na(÷10)
                    setDrawLabels(false)
                }

                legend.isEnabled = false
                invalidate()
            }
        })
    }
}
