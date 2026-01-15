package com.example.kavach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kavach.ui.navigation.BottomNavItem
import com.example.kavach.ui.screens.HomeScreen
import com.example.kavach.ui.screens.SettingsScreen
import com.example.kavach.ui.theme.KavachTheme

class MainActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                enableEdgeToEdge()
                setContent { KavachTheme { MainScreen() } }
        }
}

@Composable
fun MainScreen() {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val haptic = LocalHapticFeedback.current

        val items = listOf(BottomNavItem.Home, BottomNavItem.Settings)

        Scaffold(
                bottomBar = {
                        NavigationBar(
                                containerColor = Color(0xFF16213e),
                                contentColor = Color.White
                        ) {
                                items.forEach { item ->
                                        NavigationBarItem(
                                                icon = {
                                                        Icon(
                                                                item.icon,
                                                                contentDescription = item.title
                                                        )
                                                },
                                                label = { Text(item.title) },
                                                selected = currentRoute == item.route,
                                                colors =
                                                        NavigationBarItemDefaults.colors(
                                                                selectedIconColor = Color.White,
                                                                selectedTextColor = Color.White,
                                                                unselectedIconColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.4f
                                                                        ),
                                                                unselectedTextColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.4f
                                                                        ),
                                                                indicatorColor = Color(0xFF8e2de2)
                                                        ),
                                                onClick = {
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.TextHandleMove
                                                        )
                                                        navController.navigate(item.route) {
                                                                // Pop up to the start destination
                                                                // of the graph to
                                                                // avoid building up a large stack
                                                                // of destinations
                                                                // on the back stack as users select
                                                                // items
                                                                popUpTo(
                                                                        navController.graph
                                                                                .findStartDestination()
                                                                                .id
                                                                ) { saveState = true }
                                                                // Avoid multiple copies of the same
                                                                // destination when
                                                                // reselecting the same item
                                                                launchSingleTop = true
                                                                // Restore state when reselecting a
                                                                // previously selected item
                                                                restoreState = true
                                                        }
                                                }
                                        )
                                }
                        }
                }
        ) { innerPadding ->
                NavHost(
                        navController = navController,
                        startDestination = BottomNavItem.Home.route,
                        modifier = Modifier.padding(innerPadding)
                ) {
                        composable(BottomNavItem.Home.route) { HomeScreen() }
                        composable(BottomNavItem.Settings.route) { SettingsScreen() }
                }
        }
}
