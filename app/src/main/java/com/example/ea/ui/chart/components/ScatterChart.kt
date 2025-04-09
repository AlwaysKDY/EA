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
import com.github.mikephil.charting.charts.ScatterChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*

@Composable
fun ScatterChart(data: List<DataPointEntity>) {
    if (data.isEmpty()) return

    val naNormal = 135f..145f
    val kNormal = 3.5f..5.5f
    val caNormal = 2.1f..2.6f
    val phNormal = 7.35f..7.45f

    val naEntries = mutableListOf<Entry>()
    val kEntries = mutableListOf<Entry>()
    val caEntries = mutableListOf<Entry>()
    val phEntries = mutableListOf<Entry>()

    val anomalyEntries = mutableListOf<Entry>() // 标记异常点

    data.forEachIndexed { index, point ->
        naEntries.add(Entry(index.toFloat(), point.na))
        kEntries.add(Entry(index.toFloat(), point.k))
        caEntries.add(Entry(index.toFloat(), point.ca))
        phEntries.add(Entry(index.toFloat(), point.ph))

        if (point.na !in naNormal) anomalyEntries.add(Entry(index.toFloat(), point.na))
        if (point.k !in kNormal) anomalyEntries.add(Entry(index.toFloat(), point.k))
        if (point.ca !in caNormal) anomalyEntries.add(Entry(index.toFloat(), point.ca))
        if (point.ph !in phNormal) anomalyEntries.add(Entry(index.toFloat(), point.ph))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(androidx.compose.ui.graphics.Color(0xFFE3F2FD))
            .padding(8.dp)
    ) {
        AndroidView(factory = { context ->
            ScatterChart(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    500
                )

                description = Description().apply { text = "" }
                setTouchEnabled(true)
                isDragEnabled = true
                setScaleEnabled(true)

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    granularity = 1f
                    setDrawGridLines(false)
                }

                axisLeft.axisMinimum = 0f
                axisRight.isEnabled = false

                val naSet = ScatterDataSet(naEntries, "Na").apply {
                    color = Color.BLUE
                    setScatterShape(ScatterChart.ScatterShape.CIRCLE)
                    valueTextSize = 0f
                }
                val kSet = ScatterDataSet(kEntries, "K").apply {
                    color = Color.GREEN
                    setScatterShape(ScatterChart.ScatterShape.SQUARE)
                    valueTextSize = 0f
                }
                val caSet = ScatterDataSet(caEntries, "Ca").apply {
                    color = Color.MAGENTA
                    setScatterShape(ScatterChart.ScatterShape.TRIANGLE)
                    valueTextSize = 0f
                }
                val phSet = ScatterDataSet(phEntries, "pH").apply {
                    color = Color.CYAN
                    setScatterShape(ScatterChart.ScatterShape.X)
                    valueTextSize = 0f
                }

                val anomalySet = ScatterDataSet(anomalyEntries, "异常值").apply {
                    color = Color.RED
                    setScatterShape(ScatterChart.ScatterShape.CROSS)
                    scatterShapeSize = 10f
                }

                this.data = ScatterData(naSet, kSet, caSet, phSet, anomalySet)
                invalidate()
            }
        })
    }
}
