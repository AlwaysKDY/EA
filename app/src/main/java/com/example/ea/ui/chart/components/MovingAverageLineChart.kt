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
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*

@Composable
fun MovingAverageLineChart(data: List<DataPointEntity>, windowSize: Int = 5) {
    if (data.size < windowSize) return

    // 计算滑动平均
    fun movingAverage(values: List<Float>, window: Int): List<Float> {
        return values.mapIndexed { index, _ ->
            val from = maxOf(0, index - window + 1)
            val sub = values.subList(from, index + 1)
            sub.average().toFloat()
        }
    }

    val naAvg = movingAverage(data.map { it.na }, windowSize)
    val kAvg = movingAverage(data.map { it.k }, windowSize)
    val caAvg = movingAverage(data.map { it.ca }, windowSize)
    val phAvg = movingAverage(data.map { it.ph }, windowSize)

    val naEntries = naAvg.mapIndexed { i, v -> Entry(i.toFloat(), v) }
    val kEntries = kAvg.mapIndexed { i, v -> Entry(i.toFloat(), v) }
    val caEntries = caAvg.mapIndexed { i, v -> Entry(i.toFloat(), v) }
    val phEntries = phAvg.mapIndexed { i, v -> Entry(i.toFloat(), v) }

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
                    500
                )

                setTouchEnabled(true)
                isDragEnabled = true
                setScaleEnabled(true)
                setPinchZoom(true)
                description = Description().apply { text = "" }

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    granularity = 1f
                    labelRotationAngle = -45f
                }

                axisLeft.axisMinimum = 0f
                axisRight.isEnabled = false

                legend.apply {
                    isEnabled = true
                    textSize = 12f
                    form = Legend.LegendForm.LINE
                }

                val dataSets = listOf(
                    LineDataSet(naEntries, "Na 平滑").apply {
                        color = Color.BLUE
                        setDrawCircles(false)
                        setDrawValues(false)
                        lineWidth = 2f
                    },
                    LineDataSet(kEntries, "K 平滑").apply {
                        color = Color.GREEN
                        setDrawCircles(false)
                        setDrawValues(false)
                        lineWidth = 2f
                    },
                    LineDataSet(caEntries, "Ca 平滑").apply {
                        color = Color.MAGENTA
                        setDrawCircles(false)
                        setDrawValues(false)
                        lineWidth = 2f
                    },
                    LineDataSet(phEntries, "pH 平滑").apply {
                        color = Color.CYAN
                        setDrawCircles(false)
                        setDrawValues(false)
                        lineWidth = 2f
                    }
                )

                this.data = LineData(dataSets)
                invalidate()
            }
        })
    }
}