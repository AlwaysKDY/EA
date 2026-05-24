package com.example.ea.ui.shared.components

import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.ea.navigation.Destinations
import com.example.ea.ui.theme.PeachPrimary
import com.example.ea.ui.theme.PeachPrimaryLight
import com.example.ea.ui.theme.TextSecondary
import com.example.ea.ui.theme.WarmBackground

data class BottomNavItem(val label: String, val icon: ImageVector, val route: String)

@Composable
fun BottomBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem("记录", Icons.Rounded.FavoriteBorder, Destinations.RECORD),
        BottomNavItem("设备", Icons.Rounded.Bluetooth, Destinations.DEVICE),
        BottomNavItem("问诊", Icons.Rounded.LocalHospital, Destinations.DOCTOR),
        BottomNavItem("我的", Icons.Rounded.Pets, Destinations.PERSONAL),
    )

    NavigationBar(
        containerColor = WarmBackground,
        tonalElevation = 8.dp
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(item.label, fontSize = 11.sp) },
                selected = currentRoute == item.route,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PeachPrimary,
                    selectedTextColor = PeachPrimary,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                    indicatorColor = PeachPrimaryLight
                ),
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
