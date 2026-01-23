package com.example.kavach.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
  object Home : BottomNavItem("home", "Home", Icons.Default.Home)
  object Insights :
          BottomNavItem("insights", "Insights", Icons.Default.Analytics) // Placeholder icon
  object Calm : BottomNavItem("calm", "Calm", Icons.Default.SelfImprovement)
  object Rules : BottomNavItem("rules", "Rules", Icons.AutoMirrored.Filled.List) // Placeholder icon
  object Settings : BottomNavItem("settings", "Settings", Icons.Default.Settings)
}
