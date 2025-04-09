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
import com.github.mikephil.charting.charts.RadarChart
import com.github.mikephil.charting.data.RadarData
import com.github.mikephil.charting.data.RadarDataSet
import com.github.mikephil.charting.data.RadarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable
fun RadarChart(point: DataPointEntity?) {
    if (point == null) return

    val labels = listOf("Na (÷20)", "K", "Ca", "pH")
    val values = listOf(point.na / 20f, point.k, point.ca, point.ph)

    val entries = values.map { RadarEntry(it) }

    val maxValue = values.maxOrNull() ?: 10f
    val axisMax = (maxValue * 0.5f).coerceAtLeast(6f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(androidx.compose.ui.graphics.Color(0xFFE1F5FE))
            .padding(16.dp)
    ) {
        AndroidView(factory = { context ->
            RadarChart(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    600
                )

                description.isEnabled = false
                webLineWidth = 2f
                webColor = Color.GRAY
                webLineWidthInner = 1.5f
                webColorInner = Color.LTGRAY
                webAlpha = 160

                val dataSet = RadarDataSet(entries, "当前指标分布").apply {
                    color = Color.rgb(33, 150, 243)
                    fillColor = Color.rgb(33, 150, 243)
                    setDrawFilled(true)
                    fillAlpha = 180
                    lineWidth = 2.5f
                    valueTextSize = 0f
                }

                this.data = RadarData(dataSet)

                xAxis.apply {
                    valueFormatter = IndexAxisValueFormatter(labels)
                    textSize = 16f
                    textColor = Color.DKGRAY
                }

                yAxis.apply {
                    axisMinimum = 0f
                    axisMaximum = axisMax
                    setDrawLabels(false)
                }

                legend.isEnabled = false
                invalidate()
            }
        })
    }
}

