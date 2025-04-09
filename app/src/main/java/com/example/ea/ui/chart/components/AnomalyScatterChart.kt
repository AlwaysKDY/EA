package com.example.ea.ui.chart.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ea.model.DataPointEntity

@Composable
fun AnomalyScatterChart(data: List<DataPointEntity>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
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
