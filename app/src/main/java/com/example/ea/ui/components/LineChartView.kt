package com.example.ea.ui.components

import android.graphics.Color
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*

@Composable
fun LineChartView(
    title: String,
    entries: List<Entry>,
    lineColor: Int = Color.BLUE
) {
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (entries.size < 10) 220.dp else 300.dp),
        factory = { context ->
            LineChart(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )

                description = Description().apply {
                    text = title
                    textSize = 12f
                }

                data = LineData(LineDataSet(entries, title).apply {
                    color = lineColor
                    setDrawCircles(true)
                    setCircleColor(lineColor)
                    circleRadius = 4f
                    lineWidth = 2f
                    valueTextSize = 10f
                    setDrawValues(false)
                    mode = LineDataSet.Mode.LINEAR
                })

                setTouchEnabled(true)
                isDragEnabled = true
                setScaleEnabled(true)
                setPinchZoom(true)

                axisRight.isEnabled = false

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(false)
                    granularity = 1f
                }

                axisLeft.apply {
                    setDrawGridLines(true)
                }

                legend.isEnabled = false

                invalidate()
            }
        }
    )
}
