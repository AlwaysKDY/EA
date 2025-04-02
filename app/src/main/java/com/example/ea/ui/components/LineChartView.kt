package com.example.ea.ui.components

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.*

@Composable
fun LineChartView(
    title: String,
    entries: List<Entry>,
    lineColor: Int = Color.BLUE
) {
    AndroidView(factory = { context ->
        LineChart(context).apply {
            this.description = Description().apply { text = title }
            this.data = LineData(LineDataSet(entries, title).apply {
                setDrawValues(false)
                setDrawCircles(true)
                color = lineColor
            })
            this.invalidate()
        }
    })
}
