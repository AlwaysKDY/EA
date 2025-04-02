package com.example.ea.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ea.model.DataPointEntity
import com.example.ea.ui.components.LineChartView
import com.example.ea.viewmodel.RecordViewModel
import com.github.mikephil.charting.data.Entry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartScreen(
    recordId: Long,
    navController: NavController,
    viewModel: RecordViewModel = viewModel()
) {
    val dataPoints by viewModel.currentPoints.collectAsState()

    LaunchedEffect(recordId) {
        viewModel.loadPointsForRecord(recordId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("检测图表") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LineChartGroup("Na 浓度", dataPoints) { it.na }
            LineChartGroup("K 浓度", dataPoints) { it.k }
            LineChartGroup("Ca 浓度", dataPoints) { it.ca }
            LineChartGroup("pH 值", dataPoints) { it.ph }
        }
    }
}

@Composable
fun LineChartGroup(
    title: String,
    data: List<DataPointEntity>,
    valueSelector: (DataPointEntity) -> Float
) {
    val entries = data.mapIndexed { index, point ->
        Entry(index.toFloat(), valueSelector(point))
    }

    Text(title, style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(8.dp))
    LineChartView(
        title = title,
        entries = entries,
        lineColor = MaterialTheme.colorScheme.primary.toArgb()
    )
    Spacer(modifier = Modifier.height(24.dp))
}
