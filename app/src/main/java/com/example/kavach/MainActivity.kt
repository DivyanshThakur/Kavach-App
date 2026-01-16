package com.example.kavach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.kavach.ui.navigation.BottomNavItem
import com.example.kavach.ui.screens.CalmScreen
import com.example.kavach.ui.screens.HomeScreen
import com.example.kavach.ui.screens.SettingsScreen
import com.example.kavach.ui.theme.KavachTheme
import com.example.kavach.util.TimerNotificationManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
        private var shouldShowExtendDialog by mutableStateOf(false)

        override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                checkNotificationIntent(intent)
                setContent {
                        KavachTheme {
                                MainScreen(shouldShowExtendDialog) {
                                        shouldShowExtendDialog = false
                                }
                        }
                }
        }

        override fun onNewIntent(intent: android.content.Intent) {
                super.onNewIntent(intent)
                checkNotificationIntent(intent)
        }

        private fun checkNotificationIntent(intent: android.content.Intent?) {
                if (intent?.getBooleanExtra(
                                TimerNotificationManager.EXTRA_SHOW_EXTEND_DIALOG,
                                false
                        ) == true
                ) {
                        shouldShowExtendDialog = true
                }
        }
}

@Composable
fun MainScreen(showExtendDialog: Boolean = false, onExtendDialogHandled: () -> Unit = {}) {
        val pagerState = rememberPagerState(pageCount = { 3 })
        val scope = rememberCoroutineScope()
        val haptic = LocalHapticFeedback.current

        val items = listOf(BottomNavItem.Home, BottomNavItem.Calm, BottomNavItem.Settings)

        // Handle back press -> If not on Home, go to Home
        BackHandler(enabled = pagerState.currentPage != 0) {
                scope.launch { pagerState.animateScrollToPage(0) }
        }

        Scaffold(
                bottomBar = {
                        NavigationBar(
                                containerColor = Color(0xFF16213e),
                                contentColor = Color.White
                        ) {
                                items.forEachIndexed { index, item ->
                                        NavigationBarItem(
                                                icon = {
                                                        Icon(
                                                                item.icon,
                                                                contentDescription = item.title
                                                        )
                                                },
                                                label = { Text(item.title) },
                                                selected = pagerState.currentPage == index,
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
                                                        scope.launch {
                                                                pagerState.animateScrollToPage(
                                                                        index
                                                                )
                                                        }
                                                }
                                        )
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
                                0 ->
                                        HomeScreen(
                                                externalTriggerExtendDialog = showExtendDialog,
                                                onExtendDialogShown = onExtendDialogHandled
                                        )
                                1 -> CalmScreen()
                                2 -> SettingsScreen()
                        }
                }
        }
}
