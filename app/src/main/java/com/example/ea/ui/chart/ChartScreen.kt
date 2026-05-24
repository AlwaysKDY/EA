package com.example.ea.ui.chart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.ea.ui.chart.components.AnomalyScatterChart
import com.example.ea.ui.chart.components.BoxPlotChart
import com.example.ea.ui.chart.components.ConsultCommentSection
import com.example.ea.ui.chart.components.DataPointTable
import com.example.ea.ui.chart.components.MovingChart
import com.example.ea.ui.chart.components.RadarChart
import com.example.ea.ui.chart.components.SingleMetricLineChart
import com.example.ea.ui.chart.components.StackedBarChart
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.WarmBackground
import com.example.ea.viewmodel.PersonalViewModel
import com.example.ea.viewmodel.RecordViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartScreen(
    recordId: Long,
    navController: NavController,
    viewModel: RecordViewModel = viewModel()
) {
    val dataPoints by viewModel.currentPoints.collectAsState()
    val diagnosis by viewModel.diagnosis.collectAsState()

    val currentUserVM: PersonalViewModel = viewModel()
    val currentUser by currentUserVM.currentUser.collectAsState()
    val isDoctor = currentUser?.role == "doctor"

    val comments by viewModel.comments.collectAsState()

    LaunchedEffect(recordId) {
        viewModel.loadPointsForRecord(recordId)
        viewModel.loadConsultComments(recordId)
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("折线图", "堆叠柱状图", "雷达图", "异常图", "滑动均值", "箱线图")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🐾 检测详情") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WarmBackground
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.diagnoseRecord(recordId) },
                icon = { Icon(Icons.Default.MedicalInformation, contentDescription = "诊断") },
                text = { Text("一键问诊") },
                shape = RoundedCornerShape(18.dp),
                containerColor = PeachPrimary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize() // ✅ 确保高度限制
                .padding(paddingValues)
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!diagnosis.isNullOrEmpty()) {
                Text("📋 诊断结果：$diagnosis", color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 8.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = index == selectedTab,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                0 -> SingleMetricLineChart(dataPoints)
                1 -> StackedBarChart(dataPoints)
                2 -> RadarChart(dataPoints.lastOrNull())
                3 -> AnomalyScatterChart(dataPoints)
                4 -> MovingChart(dataPoints, windowSize = 5)
                5 -> BoxPlotChart(dataPoints)
            }

            ConsultCommentSection(
                comments = comments,
                isDoctor = isDoctor,
                onSubmit = { content ->
                    viewModel.submitConsultComment(
                        recordId = recordId,
                        doctorId = currentUser?.id ?: return@ConsultCommentSection,
                        content = content
                    )
                }
            )

            DataPointTable(dataPoints)

        }
    }
}
