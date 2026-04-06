package com.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Default.Dashboard, Screen.Dashboard.route),
    BottomNavItem("Tracker", Icons.Default.LocalFireDepartment, Screen.Tracker.route),
    BottomNavItem("Journal", Icons.Default.Book, Screen.JournalList.route),
    BottomNavItem("Goals", Icons.Default.Flag, Screen.Goals.route),
    BottomNavItem("Analytics", Icons.Default.Analytics, Screen.Analytics.route),
    BottomNavItem("Trophies", Icons.Default.Star, Screen.Achievements.route),
)
