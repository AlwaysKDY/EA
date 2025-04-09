package com.example.ea.ui.chart.components

import android.graphics.Color
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable
fun LineChartView(
    title: String,
    entries: List<Entry>,
    timeLabels: List<String>? = null,
    lineColor: Int = Color.BLUE,
    yAxisLabel: String = "mmol/L",
    yMin: Float = 0f,
    dynamicYMax: Float? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(androidx.compose.ui.graphics.Color(0xFFE3F2FD))
            .padding(8.dp)
    ) {
        AndroidView(
            modifier = Modifier.height(300.dp),
            factory = { context ->
                LineChart(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )

                    setTouchEnabled(true)
                    isDragEnabled = true
                    setScaleEnabled(true)
                    setPinchZoom(true)
                    description.text = ""

                    xAxis.apply {
                        position = XAxis.XAxisPosition.BOTTOM
                        granularity = 1f
                        labelRotationAngle = -45f
                        timeLabels?.let {
                            valueFormatter = IndexAxisValueFormatter(it)
                        }
                    }

                    axisLeft.apply {
                        axisMinimum = yMin
                        dynamicYMax?.let { axisMaximum = it }
                        setDrawGridLines(true)
                    }

                    axisRight.isEnabled = false
                }
            },
            update = { chart ->
                val dataSet = LineDataSet(entries, "$title（$yAxisLabel）").apply {
                    color = lineColor
                    setDrawCircles(false)
                    setDrawValues(false)
                    lineWidth = 2f
                }

                chart.data = LineData(dataSet)
                chart.invalidate()
            }
        )
    }
}

