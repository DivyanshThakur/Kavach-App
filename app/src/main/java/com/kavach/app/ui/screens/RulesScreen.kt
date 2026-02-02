package com.kavach.app.ui.screens

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.kavach.app.ui.components.AppSelectionDialog
import com.kavach.app.ui.components.KavachCompactConfigItem
import com.kavach.app.ui.components.KavachCompactRuleItem
import com.kavach.app.ui.components.KavachSlider
import com.kavach.app.ui.components.WebsiteBlockingDialog
import com.kavach.app.ui.components.shared.KavachGlassCard
import com.kavach.app.ui.components.shared.KavachGlassInfoDialog
import com.kavach.app.ui.components.shared.RuleInfo
import com.kavach.app.ui.theme.KavachBackgroundGradient
import com.kavach.app.ui.theme.KavachPurple
import com.kavach.app.util.KavachPreferences
import com.kavach.app.util.PermissionUtils
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesScreen(
        onTogglePositioned: (com.kavach.app.ui.onboarding.UIElementPosition) -> Unit = {},
        onRuleCardPositioned: (com.kavach.app.ui.onboarding.UIElementPosition) -> Unit = {},
        onGoPremium: () -> Unit
) {
        val context = LocalContext.current
        var refreshTrigger by remember { mutableIntStateOf(0) }
        var infoDialogData by remember { mutableStateOf<RuleInfo?>(null) }
        val showUninstallProtectionDialog = remember { mutableStateOf(false) }

        // Auto-Enable States
        val pendingUninstallProtectionEnable = remember { mutableStateOf(false) }
        val pendingRebootBlockEnable = remember { mutableStateOf(false) }
        val showRebootAccessibilityDialog = remember { mutableStateOf(false) }

        // State
        // State - Reactive from Repository
        val isLocked = remember(refreshTrigger) { KavachPreferences.isLocked(context) }
        val isPro by com.kavach.app.util.KavachRepository.isPro.collectAsState()

        val isBlockingEnabled by
                com.kavach.app.util.KavachRepository.isBlockingActive.collectAsState()
        val isDevOptionsBlockEnabled by
                com.kavach.app.util.KavachRepository.isDeveloperOptionsBlockEnabled.collectAsState()
        val isShortsBlockEnabled by
                com.kavach.app.util.KavachRepository.isShortsBlockEnabled.collectAsState()
        val isReelsBlockEnabled by
                com.kavach.app.util.KavachRepository.isReelsBlockEnabled.collectAsState()
        val isInstaSearchBlockEnabled by
                com.kavach.app.util.KavachRepository.isInstaSearchBlockEnabled.collectAsState()
        val isUninstallProtectionEnabled by
                com.kavach.app.util.KavachRepository.isUninstallProtectionEnabled.collectAsState()
        val savedBlockDelay by com.kavach.app.util.KavachRepository.blockDelay.collectAsState()

        // Permission Checkers
        val isAccessibilityEnabled =
                remember(refreshTrigger) { PermissionUtils.isAccessibilityServiceEnabled(context) }

        fun openAccessibilitySettings() {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                context.startActivity(intent)
                Toast.makeText(
                                context,
                                "Please enable Kavach in Accessibility settings",
                                Toast.LENGTH_LONG
                        )
                        .show()
        }

        val lifecycleOwner = LocalLifecycleOwner.current
        LaunchedEffect(Unit) {
                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        refreshTrigger++ // Immediate check on resume
                        while (true) {
                                delay(1000)
                                refreshTrigger++
                        }
                }
        }

        // Auto-Enable Logic for Permissions
        LaunchedEffect(refreshTrigger) {
                // 1. Uninstall Protection
                if (pendingUninstallProtectionEnable.value) {
                        if (PermissionUtils.isDeviceAdminActive(context)) {
                                KavachPreferences.setUninstallProtectionEnabled(context, true)
                                pendingUninstallProtectionEnable.value = false
                                Toast.makeText(
                                                context,
                                                "Uninstall Protection Enabled",
                                                Toast.LENGTH_SHORT
                                        )
                                        .show()
                        }
                }

                // 2. Reboot Block
                if (pendingRebootBlockEnable.value) {
                        if (PermissionUtils.isAccessibilityServiceEnabled(context)) {
                                KavachPreferences.setBlockingEnabled(context, true)
                                pendingRebootBlockEnable.value = false
                                Toast.makeText(
                                                context,
                                                "Reboot Blocking Enabled",
                                                Toast.LENGTH_SHORT
                                        )
                                        .show()
                        }
                }
        }

        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .background(brush = KavachBackgroundGradient)
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
                Spacer(modifier = Modifier.height(8.dp))

                val isBatteryOptimized =
                        remember(refreshTrigger) {
                                PermissionUtils.isBatteryOptimizationIgnored(context)
                        }

                val isAutoStartAvailable = remember {
                        com.kavach.app.util.AutoStartPermissionHelper
                                .isAutoStartPermissionAvailable()
                }

                // Only show section if there is at least one action needed/available
                if (isAutoStartAvailable || !isBatteryOptimized) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                        text = "DEVICE SETUP",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = KavachPurple,
                                        letterSpacing = 1.sp,
                                        modifier = Modifier.padding(start = 8.dp)
                                )

                                KavachGlassCard {
                                        if (isAutoStartAvailable) {
                                                KavachCompactConfigItem(
                                                        title = "Enable Autostart",
                                                        onActionClick = {
                                                                val success =
                                                                        com.kavach.app.util
                                                                                .AutoStartPermissionHelper
                                                                                .getAutoStartPermission(
                                                                                        context
                                                                                )
                                                                if (!success) {
                                                                        Toast.makeText(
                                                                                        context,
                                                                                        "Autostart settings not found",
                                                                                        Toast.LENGTH_SHORT
                                                                                )
                                                                                .show()
                                                                }
                                                        },
                                                        onLongPress = {
                                                                infoDialogData =
                                                                        RuleInfo(
                                                                                title =
                                                                                        "Enable Autostart",
                                                                                description =
                                                                                        "Granting Autostart permission ensures that Kavach can run reliably in the background to enforce your rules. Without this, the system might kill the app to save battery, disabling your protection."
                                                                        )
                                                        }
                                                )
                                        }

                                        if (isAutoStartAvailable && !isBatteryOptimized) {
                                                HorizontalDivider(
                                                        color = Color.White.copy(alpha = 0.1f)
                                                )
                                        }

                                        if (!isBatteryOptimized) {
                                                KavachCompactConfigItem(
                                                        title = "Ignore Battery Optimization",
                                                        onActionClick = {
                                                                val intent =
                                                                        Intent(
                                                                                        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                                                                                )
                                                                                .apply {
                                                                                        data =
                                                                                                android.net
                                                                                                        .Uri
                                                                                                        .parse(
                                                                                                                "package:${context.packageName}"
                                                                                                        )
                                                                                }
                                                                context.startActivity(intent)
                                                        },
                                                        onLongPress = {
                                                                infoDialogData =
                                                                        RuleInfo(
                                                                                title =
                                                                                        "Ignore Battery Optimization",
                                                                                description =
                                                                                        "Battery optimization can stop Kavach from running when your screen is off. Disabling this ensures your rules are active 24/7 without interruption."
                                                                        )
                                                        }
                                                )
                                        }
                                }
                        }
                }

                // Social Media Controls Section
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                                text = "SOCIAL MEDIA CONTROLS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = KavachPurple,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(start = 8.dp)
                        )

                        KavachGlassCard {
                                // Track this card for onboarding
                                Box(
                                        modifier =
                                                Modifier.fillMaxWidth().onGloballyPositioned {
                                                        coordinates ->
                                                        val w = coordinates.size.width.toFloat()
                                                        val h = coordinates.size.height.toFloat()
                                                        val pos = coordinates.positionInRoot()
                                                        onRuleCardPositioned(
                                                                com.kavach.app.ui.onboarding
                                                                        .UIElementPosition(
                                                                                center =
                                                                                        androidx.compose
                                                                                                .ui
                                                                                                .geometry
                                                                                                .Offset(
                                                                                                        pos.x +
                                                                                                                w /
                                                                                                                        2f,
                                                                                                        pos.y +
                                                                                                                h /
                                                                                                                        2f
                                                                                                ),
                                                                                size =
                                                                                        androidx.compose
                                                                                                .ui
                                                                                                .geometry
                                                                                                .Size(
                                                                                                        w,
                                                                                                        h
                                                                                                )
                                                                        )
                                                        )
                                                }
                                ) {
                                        KavachCompactRuleItem(
                                                title = "Block YouTube Shorts",
                                                checked = isShortsBlockEnabled,
                                                enabled = true,
                                                switchEnabled = !isLocked || !isShortsBlockEnabled,
                                                onCheckedChange = { checked ->
                                                        if (checked && !isPro) {
                                                                onGoPremium()
                                                        } else {
                                                                KavachPreferences
                                                                        .setShortsBlockEnabled(
                                                                                context,
                                                                                checked
                                                                        )
                                                        }
                                                },
                                                onLongPress = {
                                                        infoDialogData =
                                                                RuleInfo(
                                                                        title =
                                                                                "Block YouTube Shorts",
                                                                        enabledText =
                                                                                "Completely prevents access to YouTube Shorts to stop doom-scrolling.",
                                                                        disabledText =
                                                                                "YouTube Shorts are accessible."
                                                                )
                                                },
                                                onDisabledClick = {
                                                        Toast.makeText(
                                                                        context,
                                                                        "Cannot change this while blocker is active",
                                                                        Toast.LENGTH_SHORT
                                                                )
                                                                .show()
                                                },
                                                switchModifier =
                                                        Modifier.onGloballyPositioned { coordinates
                                                                ->
                                                                val w =
                                                                        coordinates.size.width
                                                                                .toFloat()
                                                                val h =
                                                                        coordinates.size.height
                                                                                .toFloat()
                                                                val pos =
                                                                        coordinates.positionInRoot()
                                                                onTogglePositioned(
                                                                        com.kavach.app.ui.onboarding
                                                                                .UIElementPosition(
                                                                                        center =
                                                                                                androidx.compose
                                                                                                        .ui
                                                                                                        .geometry
                                                                                                        .Offset(
                                                                                                                pos.x +
                                                                                                                        w /
                                                                                                                                2f,
                                                                                                                pos.y +
                                                                                                                        h /
                                                                                                                                2f
                                                                                                        ),
                                                                                        size =
                                                                                                androidx.compose
                                                                                                        .ui
                                                                                                        .geometry
                                                                                                        .Size(
                                                                                                                w,
                                                                                                                h
                                                                                                        )
                                                                                )
                                                                )
                                                        }
                                        )
                                }

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                KavachCompactRuleItem(
                                        title = "Block Instagram Reels",
                                        checked = isReelsBlockEnabled,
                                        enabled = true,
                                        switchEnabled = !isLocked || !isReelsBlockEnabled,
                                        onCheckedChange = { checked ->
                                                if (checked && !isPro) {
                                                        onGoPremium()
                                                } else {
                                                        KavachPreferences.setReelsBlockEnabled(
                                                                context,
                                                                checked
                                                        )
                                                }
                                        },
                                        onLongPress = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Instagram Reels",
                                                                enabledText =
                                                                        "Removes the Reels tab and blocks video playback to keep you focused on what matters.",
                                                                disabledText =
                                                                        "Instagram Reels function normally."
                                                        )
                                        },
                                        onDisabledClick = {
                                                Toast.makeText(
                                                                context,
                                                                "Cannot change this while blocker is active",
                                                                Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                        }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                KavachCompactRuleItem(
                                        title = "Block Instagram Search",
                                        checked = isInstaSearchBlockEnabled,
                                        enabled = true,
                                        switchEnabled = !isLocked || !isInstaSearchBlockEnabled,
                                        onCheckedChange = { checked ->
                                                if (checked && !isPro) {
                                                        onGoPremium()
                                                } else {
                                                        KavachPreferences
                                                                .setInstaSearchBlockEnabled(
                                                                        context,
                                                                        checked
                                                                )
                                                }
                                        },
                                        onLongPress = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Instagram Search",
                                                                enabledText =
                                                                        "Blocks the Search and Explore tab on Instagram to prevent aimless browsing.",
                                                                disabledText =
                                                                        "Search and Explore are fully accessible."
                                                        )
                                        },
                                        onDisabledClick = {
                                                Toast.makeText(
                                                                context,
                                                                "Cannot change this while blocker is active",
                                                                Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                        }
                                )
                        }
                }

                // App Blocking Section
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                                text = "APP BLOCKING",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = KavachPurple,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(start = 8.dp)
                        )

                        KavachGlassCard {
                                val showAppSelectionDialog = remember { mutableStateOf(false) }

                                KavachCompactConfigItem(
                                        title = "Block Specific Apps",
                                        onActionClick = { showAppSelectionDialog.value = true },
                                        onLongPress = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Specific Apps",
                                                                description =
                                                                        "Choose which applications to restrict. When the blocker is active, these selected apps will be completely inaccessible."
                                                        )
                                        }
                                )

                                if (showAppSelectionDialog.value) {
                                        AppSelectionDialog(
                                                onDismiss = {
                                                        showAppSelectionDialog.value = false
                                                },
                                                isBlockingEnabled = isLocked
                                        )
                                }
                        }
                }

                // Content Blocking Section
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                                text = "CONTENT BLOCKING",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = KavachPurple,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(start = 8.dp)
                        )

                        KavachGlassCard {
                                val showWebBlockingDialog = remember { mutableStateOf(false) }

                                KavachCompactConfigItem(
                                        title = "Block Websites & Keywords",
                                        onActionClick = { showWebBlockingDialog.value = true },
                                        onLongPress = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Websites & Keywords",
                                                                description =
                                                                        "Add specific websites or keywords to block globally. Tap the settings icon to manage your blocklist."
                                                        )
                                        }
                                )

                                if (showWebBlockingDialog.value) {
                                        WebsiteBlockingDialog(
                                                onDismiss = { showWebBlockingDialog.value = false },
                                                isBlockingEnabled = isLocked
                                        )
                                }
                        }
                }

                // Advanced Protection Section
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                                text = "ADVANCED PROTECTION",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = KavachPurple,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(start = 8.dp)
                        )

                        KavachGlassCard {
                                KavachCompactRuleItem(
                                        title = "Uninstall Protection",
                                        checked = isUninstallProtectionEnabled,
                                        enabled = !isLocked || !isUninstallProtectionEnabled,
                                        onCheckedChange = { matched ->
                                                if (matched && !isPro) {
                                                        onGoPremium()
                                                        return@KavachCompactRuleItem
                                                }
                                                if (matched) {
                                                        // Check for device admin
                                                        if (!PermissionUtils.isDeviceAdminActive(
                                                                        context
                                                                )
                                                        ) {
                                                                // Show explanation dialog first
                                                                showUninstallProtectionDialog
                                                                        .value = true
                                                        } else {
                                                                KavachPreferences
                                                                        .setUninstallProtectionEnabled(
                                                                                context,
                                                                                true
                                                                        )
                                                        }
                                                } else {
                                                        KavachPreferences
                                                                .setUninstallProtectionEnabled(
                                                                        context,
                                                                        false
                                                                )
                                                }
                                        },
                                        onLongPress = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Uninstall Protection",
                                                                enabledText =
                                                                        "Prevents Kavach from being uninstalled during an active block session, ensuring you stick to your commitment.",
                                                                disabledText =
                                                                        "App can be uninstalled freely."
                                                        )
                                        },
                                        onDisabledClick = {
                                                Toast.makeText(
                                                                context,
                                                                "Cannot change this while blocker is active",
                                                                Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                        }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                KavachCompactRuleItem(
                                        title = "Block Phone Reboot",
                                        checked = isBlockingEnabled,
                                        enabled = !isLocked || !isBlockingEnabled,
                                        onCheckedChange = { enabled ->
                                                if (enabled && !isPro) {
                                                        onGoPremium()
                                                        return@KavachCompactRuleItem
                                                }
                                                if (enabled && !isAccessibilityEnabled) {
                                                        showRebootAccessibilityDialog.value = true
                                                        return@KavachCompactRuleItem
                                                }
                                                KavachPreferences.setBlockingEnabled(
                                                        context,
                                                        enabled
                                                )
                                        },
                                        onLongPress = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Phone Reboot",
                                                                enabledText =
                                                                        "Prevents powering off or restarting the phone during a block session to ensure rules are enforced.",
                                                                disabledText =
                                                                        "Power menu works normally."
                                                        )
                                        },
                                        onDisabledClick = {
                                                Toast.makeText(
                                                                context,
                                                                "Cannot change this while blocker is active",
                                                                Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                        }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                KavachCompactRuleItem(
                                        title = "Block Developer Options",
                                        checked = isDevOptionsBlockEnabled,
                                        enabled = !isLocked || !isDevOptionsBlockEnabled,
                                        onCheckedChange = { checked ->
                                                if (checked && !isPro) {
                                                        onGoPremium()
                                                        return@KavachCompactRuleItem
                                                }
                                                KavachPreferences.setDeveloperOptionsBlockEnabled(
                                                        context,
                                                        checked
                                                )
                                        },
                                        onLongPress = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Developer Options",
                                                                enabledText =
                                                                        "Blocks access to Developer Options to prevent bypassing the app via system settings.",
                                                                disabledText =
                                                                        "Developer Options are accessible."
                                                        )
                                        },
                                        onDisabledClick = {
                                                Toast.makeText(
                                                                context,
                                                                "Cannot change this while blocker is active",
                                                                Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                        }
                                )

                                if (showUninstallProtectionDialog.value) {
                                        com.kavach.app.ui.components.UninstallProtectionDialog(
                                                onDismiss = {
                                                        showUninstallProtectionDialog.value = false
                                                },
                                                onConfirmConfig = {
                                                        showUninstallProtectionDialog.value = false
                                                        // Set pending state
                                                        pendingUninstallProtectionEnable.value =
                                                                true

                                                        // Proceed to system dialog
                                                        val componentName =
                                                                android.content.ComponentName(
                                                                        context,
                                                                        com.kavach.app.admin
                                                                                        .KavachDeviceAdminReceiver::class
                                                                                .java
                                                                )
                                                        val intent =
                                                                Intent(
                                                                                android.app.admin
                                                                                        .DevicePolicyManager
                                                                                        .ACTION_ADD_DEVICE_ADMIN
                                                                        )
                                                                        .apply {
                                                                                putExtra(
                                                                                        android.app
                                                                                                .admin
                                                                                                .DevicePolicyManager
                                                                                                .EXTRA_DEVICE_ADMIN,
                                                                                        componentName
                                                                                )
                                                                                putExtra(
                                                                                        android.app
                                                                                                .admin
                                                                                                .DevicePolicyManager
                                                                                                .EXTRA_ADD_EXPLANATION,
                                                                                        "Recommended to prevent uninstalling Kavach while a block is active."
                                                                                )
                                                                        }
                                                        context.startActivity(intent)
                                                }
                                        )
                                }

                                if (showRebootAccessibilityDialog.value) {
                                        com.kavach.app.ui.components
                                                .AccessibilityAuthorizationDialog(
                                                        onDismissRequest = {
                                                                showRebootAccessibilityDialog
                                                                        .value = false
                                                        },
                                                        onEnableClick = {
                                                                pendingRebootBlockEnable.value =
                                                                        true
                                                                showRebootAccessibilityDialog
                                                                        .value = false
                                                        }
                                                )
                                }
                        }
                }

                // Customize Block Screen Section
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                                text = "CUSTOMIZE BLOCK SCREEN",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = KavachPurple,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(start = 8.dp)
                        )

                        var selectedDelay by
                                remember(savedBlockDelay) { mutableLongStateOf(savedBlockDelay) }

                        KavachGlassCard {
                                Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                                        Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                        ) {
                                                Text(
                                                        text = "Unblock Delay",
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color.White
                                                )

                                                val delayText =
                                                        if (selectedDelay >= 3600000L) {
                                                                "${selectedDelay / 3600000}h"
                                                        } else if (selectedDelay >= 60000L) {
                                                                "${selectedDelay / 60000}m"
                                                        } else {
                                                                "${selectedDelay / 1000}s"
                                                        }

                                                Text(
                                                        text = delayText,
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = KavachPurple
                                                )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text =
                                                        "Wait time before a blocked screen can be closed",
                                                fontSize = 13.sp,
                                                color = Color.White.copy(alpha = 0.5f)
                                        )

                                        Spacer(modifier = Modifier.height(24.dp))

                                        // Free: 5s, 30s, 1m, 5m
                                        // Pro: 15m, 1h, 6h, 12h, 24h
                                        val delayOptions =
                                                listOf(
                                                        5000L,
                                                        30000L,
                                                        60000L,
                                                        300000L, // Free Tiers (max 5m)
                                                        900000L,
                                                        3600000L,
                                                        21600000L,
                                                        43200000L,
                                                        86400000L // Pro Tiers
                                                )

                                        val currentDelayIndex =
                                                delayOptions
                                                        .indexOf(selectedDelay)
                                                        .coerceAtLeast(0)
                                                        .toFloat()

                                        KavachSlider(
                                                value = currentDelayIndex,
                                                onValueChange = { value ->
                                                        val index =
                                                                value.roundToInt()
                                                                        .coerceIn(
                                                                                0,
                                                                                delayOptions
                                                                                        .lastIndex
                                                                        )
                                                        val prospectiveDelay = delayOptions[index]

                                                        // Enforce 5 min limit for free users
                                                        if (prospectiveDelay > 300000L && !isPro) {
                                                                selectedDelay =
                                                                        300000L // Snap to 5m
                                                                onGoPremium()
                                                        } else {
                                                                selectedDelay = prospectiveDelay
                                                        }
                                                },
                                                onValueChangeFinished = {
                                                        KavachPreferences.setBlockDelay(
                                                                context,
                                                                selectedDelay
                                                        )
                                                },
                                                valueRange = 0f..delayOptions.lastIndex.toFloat(),
                                                steps = delayOptions.size - 2,
                                                enabled = !isLocked
                                        )

                                        if (!isPro) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                        text = "Upgrade to unlock 24h delay",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = KavachPurple,
                                                        modifier =
                                                                Modifier.clickable { onGoPremium() }
                                                )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                }
                        }
                }

                Spacer(modifier = Modifier.height(32.dp))
        }

        if (infoDialogData != null) {
                KavachGlassInfoDialog(
                        info = infoDialogData!!,
                        onDismiss = { infoDialogData = null }
                )
        }
}
