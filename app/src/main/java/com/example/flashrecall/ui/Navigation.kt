package com.example.flashrecall.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Cleanup : Screen("cleanup", "Cleanup", Icons.Default.Delete)
    object Timeline : Screen("timeline", "Timeline", Icons.Default.DateRange)
    object Tags : Screen("tags", "Knowledge", Icons.Default.List)

    // Non-bottom-bar screens
    object DayDetail : Screen("day_detail/{photoId}", "Detail", Icons.Default.DateRange) {
        fun createRoute(photoId: Long) = "day_detail/$photoId"
    }
    object Trash : Screen("trash", "Trash Bin", Icons.Default.Delete)
}

val bottomNavItems = listOf(Screen.Cleanup, Screen.Timeline, Screen.Tags)
