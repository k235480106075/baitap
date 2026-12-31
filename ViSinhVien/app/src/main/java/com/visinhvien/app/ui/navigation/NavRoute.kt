package com.visinhvien.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavRoute(val route: String) {
    data object Home : NavRoute("home")
    data object History : NavRoute("history")
    data object Stats : NavRoute("stats")
    data object Settings : NavRoute("settings")
    data object AddEdit : NavRoute("add_edit?transactionId={transactionId}") {
        const val ARG_ID = "transactionId"
        fun createRoute(transactionId: Long? = null): String {
            return if (transactionId != null && transactionId > 0L) {
                "add_edit?transactionId=$transactionId"
            } else {
                "add_edit?transactionId=-1"
            }
        }
    }
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(NavRoute.Home.route, "Trang chủ", Icons.Rounded.Home),
    BottomNavItem(NavRoute.History.route, "Lịch sử", Icons.Rounded.History),
    BottomNavItem(NavRoute.Stats.route, "Thống kê", Icons.Rounded.BarChart),
    BottomNavItem(NavRoute.Settings.route, "Cài đặt", Icons.Rounded.Settings)
)
