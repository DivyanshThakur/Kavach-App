package com.example.kavach.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
  object Home : BottomNavItem("home", "Home", Icons.Default.Home)
  object Settings : BottomNavItem("settings", "Settings", Icons.Default.Settings)
}
