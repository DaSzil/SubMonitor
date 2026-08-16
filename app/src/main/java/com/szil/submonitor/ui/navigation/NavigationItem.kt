package com.szil.submonitor.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class NavigationItem(val label: String, val icon: ImageVector) {
    DASHBOARD("Home", Icons.Default.Home),
    HABITS("Habits", Icons.Default.BarChart),
    ADD("Add", Icons.Default.AddCircle),
    SETTINGS("Settings", Icons.Default.Settings),
    ABOUT("About", Icons.Default.Info)
}