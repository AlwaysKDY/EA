package com.example.ea.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ea.ui.chart.ChartScreen
import com.example.ea.ui.device.DeviceScreen
import com.example.ea.ui.personal.PersonalScreen
import com.example.ea.ui.record.RecordScreen

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(navController, startDestination = Destinations.PERSONAL, modifier = modifier) {
        composable(Destinations.RECORD) { RecordScreen(navController) }
        composable(Destinations.DEVICE) { DeviceScreen() }
        composable(Destinations.PERSONAL) { PersonalScreen() }

        // ✅ 路由：chart/{recordId}
        composable(
            route = Destinations.CHART_WITH_ARG,
            arguments = listOf(navArgument("recordId") { type = NavType.LongType })
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getLong("recordId") ?: 0L
            ChartScreen(recordId = recordId, navController = navController)

        }
    }
}
