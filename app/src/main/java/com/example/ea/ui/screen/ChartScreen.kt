package com.example.ea.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MedicalInformation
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
import java.text.SimpleDateFormat
import java.util.*

fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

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
                title = { Text("检测详情") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.diagnoseRecord(recordId) },
                icon = { Icon(Icons.Default.MedicalInformation, contentDescription = "诊断") },
                text = { Text("一键问诊") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            val diagnosis by viewModel.diagnosis.collectAsState()
            if (!diagnosis.isNullOrEmpty()) {
                Text(
                    text = "📋 诊断结果：$diagnosis",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            val chartGroups = listOf(
                "Na 浓度" to { p: DataPointEntity -> p.na },
                "K 浓度" to { p: DataPointEntity -> p.k },
                "Ca 浓度" to { p: DataPointEntity -> p.ca },
                "pH 值" to { p: DataPointEntity -> p.ph }
            )

            for (i in chartGroups.indices step 2) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        val (title, selector) = chartGroups[i]
                        LineChartGroup(title, dataPoints, selector)
                    }
                    if (i + 1 < chartGroups.size) {
                        Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                            val (title, selector) = chartGroups[i + 1]
                            LineChartGroup(title, dataPoints, selector)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f)) // 占位空白
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("📊 数据明细", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("时间", modifier = Modifier.weight(2f), style = MaterialTheme.typography.labelSmall)
                Text("Na", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
                Text("K", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
                Text("Ca", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
                Text("pH", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
            }

            Divider(modifier = Modifier.padding(vertical = 4.dp))

            dataPoints.forEach { point ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = formatTime(point.timestamp),
                        modifier = Modifier.weight(2f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("${point.na}", Modifier.weight(1f))
                    Text("${point.k}", Modifier.weight(1f))
                    Text("${point.ca}", Modifier.weight(1f))
                    Text("${point.ph}", Modifier.weight(1f))
                }
                Divider()
            }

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
