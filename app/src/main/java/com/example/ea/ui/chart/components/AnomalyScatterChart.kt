package com.example.ea.ui.chart.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.ea.model.DataPointEntity
import com.example.ea.ui.chart.components.charts.CaAnomalyChart
import com.example.ea.ui.chart.components.charts.KAnomalyChart
import com.example.ea.ui.chart.components.charts.NaAnomalyChart
import com.example.ea.ui.chart.components.charts.PhAnomalyChart

@Composable
fun AnomalyScatterChart(data: List<DataPointEntity>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Na 异常点")
        NaAnomalyChart(data)

        Text("K 异常点")
        KAnomalyChart(data)

        Text("Ca 异常点")
        CaAnomalyChart(data)

        Text("pH 异常点")
        PhAnomalyChart(data)
    }
}
