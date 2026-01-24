package com.example.kavach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.kavach.ui.navigation.BottomNavItem
import com.example.kavach.ui.screens.CalmScreen
import com.example.kavach.ui.screens.HomeScreen
import com.example.kavach.ui.screens.InsightsScreen
import com.example.kavach.ui.screens.RulesScreen
import com.example.kavach.ui.theme.KavachBlueMedium
import com.example.kavach.ui.theme.KavachPurple
import com.example.kavach.ui.theme.KavachTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                setContent { KavachTheme { MainScreen() } }
        }
}

@Composable
fun MainScreen() {
        val pagerState = rememberPagerState(pageCount = { 4 })
        val scope = rememberCoroutineScope()
        val haptic = LocalHapticFeedback.current
        var isMeditationActive by remember { mutableStateOf(false) }

        val items =
                listOf(
                        BottomNavItem.Home,
                        BottomNavItem.Calm,
                        BottomNavItem.Insights,
                        BottomNavItem.Rules
                )

        // Handle back press -> If not on Home, go to Home
        BackHandler(enabled = pagerState.currentPage != 0) {
                scope.launch { pagerState.animateScrollToPage(0) }
        }

        Scaffold(
                bottomBar = {
                        AnimatedVisibility(
                                visible = !isMeditationActive,
                                enter = slideInVertically { it } + expandVertically(),
                                exit = slideOutVertically { it } + shrinkVertically()
                        ) {
                                NavigationBar(
                                        containerColor = KavachBlueMedium,
                                        contentColor = Color.White
                                ) {
                                        items.forEachIndexed { index, item ->
                                                NavigationBarItem(
                                                        icon = {
                                                                Icon(
                                                                        item.icon,
                                                                        contentDescription =
                                                                                item.title
                                                                )
                                                        },
                                                        label = { Text(item.title) },
                                                        selected = pagerState.currentPage == index,
                                                        colors =
                                                                NavigationBarItemDefaults.colors(
                                                                        selectedIconColor =
                                                                                Color.White,
                                                                        selectedTextColor =
                                                                                Color.White,
                                                                        unselectedIconColor =
                                                                                Color.White.copy(
                                                                                        alpha = 0.4f
                                                                                ),
                                                                        unselectedTextColor =
                                                                                Color.White.copy(
                                                                                        alpha = 0.4f
                                                                                ),
                                                                        indicatorColor =
                                                                                KavachPurple
                                                                ),
                                                        onClick = {
                                                                haptic.performHapticFeedback(
                                                                        HapticFeedbackType
                                                                                .TextHandleMove
                                                                )
                                                                scope.launch {
                                                                        pagerState
                                                                                .animateScrollToPage(
                                                                                        index
                                                                                )
                                                                }
                                                        }
                                                )
                                        }
                                }
                        }
                }
        ) { innerPadding ->
                HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.padding(innerPadding).fillMaxSize(),
                        userScrollEnabled = true
                ) { page ->
                        when (page) {
                                0 -> HomeScreen()
                                1 ->
                                        CalmScreen(
                                                onMeditationStateChanged = { isActive ->
                                                        // Only hide bar if we are ON the Calm
                                                        // screen
                                                        if (pagerState.currentPage == 1) {
                                                                isMeditationActive = isActive
                                                        }
                                                }
                                        )
                                2 -> InsightsScreen()
                                3 -> RulesScreen()
                        }
                }

                // Reset full screen mode if user swipes away from Calm screen while meditating
                LaunchedEffect(pagerState.currentPage) {
                        if (pagerState.currentPage != 1) {
                                isMeditationActive = false
                        }
                }
        }
}
