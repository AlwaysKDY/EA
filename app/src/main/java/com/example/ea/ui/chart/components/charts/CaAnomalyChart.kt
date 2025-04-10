package com.example.ea.ui.chart.components.charts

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
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.ScatterData
import com.github.mikephil.charting.data.ScatterDataSet

@Composable
fun CaAnomalyChart(data: List<DataPointEntity>) {
    if (data.isEmpty()) return

    val normalRange = 2.1f .. 2.6f
    val normalPoints = mutableListOf<Entry>()
    val abnormalPoints = mutableListOf<Entry>()

    data.forEachIndexed { i, p ->
        val v = p.ca
        if (v.isFinite()) { // ✅ 防止 NaN
            val entry = Entry(i.toFloat(), v)
            if (v in normalRange) {
                normalPoints.add(entry)
            } else {
                abnormalPoints.add(entry)
            }
        }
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
                    400
                )

                description = Description().apply { text = "" }

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    granularity = 1f
                    setDrawGridLines(false)
                }

                axisLeft.axisMinimum = 1.5f
                axisLeft.axisMaximum = 4.5f // ✅ Ca 合理最大值
                axisRight.isEnabled = false

                val normalSet = ScatterDataSet(normalPoints, "正常").apply {
                    color = Color.LTGRAY
                    setScatterShape(ScatterChart.ScatterShape.CIRCLE)
                    scatterShapeSize = 6f
                    valueTextSize = 0f
                }

                val abnormalSet = ScatterDataSet(abnormalPoints, "异常").apply {
                    color = Color.RED
                    setScatterShape(ScatterChart.ScatterShape.CROSS)
                    scatterShapeSize = 10f
                    valueTextSize = 0f
                }

                this.data = ScatterData(listOf(normalSet, abnormalSet))
                legend.isEnabled = true
                invalidate()
            }
        })
    }
}

