package com.kavach.app

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.kavach.app.data.billing.BillingManager
import com.kavach.app.ui.navigation.BottomNavItem
import com.kavach.app.ui.onboarding.OnboardingOverlay
import com.kavach.app.ui.screens.HomeScreen
import com.kavach.app.ui.screens.PremiumScreen
import com.kavach.app.ui.screens.RulesScreen
import com.kavach.app.ui.screens.SettingsScreen
import com.kavach.app.ui.theme.KavachBlueMedium
import com.kavach.app.ui.theme.KavachPurple
import com.kavach.app.ui.theme.KavachTheme
import com.kavach.app.util.KavachPreferences
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
        private var keepSplashScreen = true

        override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                val splashScreen = installSplashScreen()

                // Keep splash screen visible for at least 1.5 seconds
                splashScreen.setKeepOnScreenCondition { keepSplashScreen }
                Handler(Looper.getMainLooper()).postDelayed({ keepSplashScreen = false }, 500)

                // Initialize Billing
                BillingManager.initialize(this, lifecycleScope)

                setContent { KavachTheme { MainScreen() } }
        }
}

@Composable
fun MainScreen() {
        val context = LocalContext.current
        val pagerState = rememberPagerState(pageCount = { 3 })
        val scope = rememberCoroutineScope()
        val haptic = LocalHapticFeedback.current

        val items = listOf(BottomNavItem.Home, BottomNavItem.Rules, BottomNavItem.Settings)

        // Onboarding state - check if onboarding has been completed
        val hasCompletedOnboarding = remember { KavachPreferences.hasCompletedOnboarding(context) }
        var showOnboarding by remember { mutableStateOf(!hasCompletedOnboarding) }
        var showPremium by remember { mutableStateOf(false) }

        // UI element positions for onboarding spotlight (hoisted state)
        var powerButtonPosition by remember {
                mutableStateOf<com.kavach.app.ui.onboarding.UIElementPosition?>(null)
        }
        var ruleTogglePosition by remember {
                mutableStateOf<com.kavach.app.ui.onboarding.UIElementPosition?>(null)
        }
        var ruleCardPosition by remember {
                mutableStateOf<com.kavach.app.ui.onboarding.UIElementPosition?>(null)
        }

        // Handle back press -> If not on Home, go to Home
        BackHandler(enabled = pagerState.currentPage != 0) {
                scope.launch { pagerState.animateScrollToPage(0) }
        }

        Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                        bottomBar = {
                                AnimatedVisibility(
                                        visible = true,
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
                                                                selected =
                                                                        pagerState.currentPage ==
                                                                                index,
                                                                enabled = !showOnboarding,
                                                                colors =
                                                                        NavigationBarItemDefaults
                                                                                .colors(
                                                                                        selectedIconColor =
                                                                                                Color.White,
                                                                                        selectedTextColor =
                                                                                                Color.White,
                                                                                        unselectedIconColor =
                                                                                                Color.White
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.4f
                                                                                                        ),
                                                                                        unselectedTextColor =
                                                                                                Color.White
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.4f
                                                                                                        ),
                                                                                        indicatorColor =
                                                                                                KavachPurple
                                                                                ),
                                                                onClick = {
                                                                        if (!showOnboarding) {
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
                                userScrollEnabled =
                                        !showOnboarding // Disable swipe during onboarding
                        ) { page ->
                                when (page) {
                                        0 ->
                                                HomeScreen(
                                                        onPowerButtonPositioned = { position ->
                                                                powerButtonPosition = position
                                                        }
                                                )
                                        1 ->
                                                RulesScreen(
                                                        onTogglePositioned = { position ->
                                                                ruleTogglePosition = position
                                                        },
                                                        onRuleCardPositioned = { position ->
                                                                ruleCardPosition = position
                                                        },
                                                        onGoPremium = { showPremium = true }
                                                )
                                        2 -> SettingsScreen(onGoPremium = { showPremium = true })
                                }
                        }

                        // Show onboarding overlay if it's the first time
                        if (showOnboarding) {
                                OnboardingOverlay(
                                        pagerState = pagerState,
                                        onNavigateToTab = { tabIndex ->
                                                scope.launch {
                                                        pagerState.animateScrollToPage(tabIndex)
                                                }
                                        },
                                        powerButtonPosition = powerButtonPosition,
                                        ruleTogglePosition = ruleTogglePosition,
                                        ruleCardPosition = ruleCardPosition,
                                        onComplete = { showOnboarding = false }
                                )
                        }
                }

                // Premium Screen Overlay
                AnimatedVisibility(
                        visible = showPremium,
                        enter = slideInVertically { it } + expandVertically(),
                        exit = slideOutVertically { it } + shrinkVertically()
                ) { PremiumScreen(onBack = { showPremium = false }) }
        }
}
