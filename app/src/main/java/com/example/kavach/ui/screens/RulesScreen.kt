package com.example.kavach.ui.screens

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.kavach.ui.components.AppSelectionDialog
import com.example.kavach.ui.components.BatteryProtectionDialog
import com.example.kavach.ui.components.KavachSettingsItem
import com.example.kavach.ui.components.KavachSlider
import com.example.kavach.ui.components.KavachSwitch
import com.example.kavach.ui.components.shared.KavachGlassCard
import com.example.kavach.ui.components.shared.KavachGlassInfoDialog
import com.example.kavach.ui.components.shared.RuleInfo
import com.example.kavach.ui.theme.KavachBackgroundGradient
import com.example.kavach.ui.theme.KavachPurple
import com.example.kavach.util.KavachPreferences
import com.example.kavach.util.PermissionUtils
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesScreen() {
        val context = LocalContext.current
        var refreshTrigger by remember { mutableIntStateOf(0) }
        var infoDialogData by remember { mutableStateOf<RuleInfo?>(null) }

        // State
        val isLocked = remember(refreshTrigger) { KavachPreferences.isLocked(context) }
        var isBlockingEnabled by remember {
                mutableStateOf(KavachPreferences.isBlockingEnabled(context))
        }
        var isDevOptionsBlockEnabled by remember {
                mutableStateOf(KavachPreferences.isDeveloperOptionsBlockEnabled(context))
        }
        var isShortsBlockEnabled by remember {
                mutableStateOf(KavachPreferences.isShortsBlockEnabled(context))
        }
        var isReelsBlockEnabled by remember {
                mutableStateOf(KavachPreferences.isReelsBlockEnabled(context))
        }
        var isInstaSearchBlockEnabled by remember {
                mutableStateOf(KavachPreferences.isInstaSearchBlockEnabled(context))
        }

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

        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .background(brush = KavachBackgroundGradient)
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
                Spacer(modifier = Modifier.height(32.dp))

                val isBatteryOptimized =
                        remember(refreshTrigger) {
                                PermissionUtils.isBatteryOptimizationIgnored(context)
                        }

                val isAutoStartAvailable = remember {
                        com.example.kavach.util.AutoStartPermissionHelper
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
                                                KavachSettingsItem(
                                                        title = "Enable Autostart",
                                                        subtitle =
                                                                "Required for background protection",
                                                        onInfoClick = {
                                                                infoDialogData =
                                                                        RuleInfo(
                                                                                title =
                                                                                        "Enable Autostart",
                                                                                description =
                                                                                        "Granting Autostart permission ensures that Kavach can run reliably in the background to enforce your rules. Without this, the system might kill the app to save battery, disabling your protection."
                                                                        )
                                                        },
                                                        action = {
                                                                Icon(
                                                                        Icons.AutoMirrored.Filled
                                                                                .ArrowForward,
                                                                        contentDescription = null,
                                                                        tint =
                                                                                Color.White.copy(
                                                                                        alpha = 0.5f
                                                                                ),
                                                                        modifier =
                                                                                Modifier.size(20.dp)
                                                                )
                                                        },
                                                        onClick = {
                                                                val success =
                                                                        com.example.kavach.util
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
                                                        }
                                                )
                                        }

                                        if (isAutoStartAvailable && !isBatteryOptimized) {
                                                HorizontalDivider(
                                                        color = Color.White.copy(alpha = 0.1f)
                                                )
                                        }

                                        if (!isBatteryOptimized) {
                                                KavachSettingsItem(
                                                        title = "Ignore Battery Optimization",
                                                        subtitle = "Prevents app from being killed",
                                                        onInfoClick = {
                                                                infoDialogData =
                                                                        RuleInfo(
                                                                                title =
                                                                                        "Ignore Battery Optimization",
                                                                                description =
                                                                                        "Battery optimization can stop Kavach from running when your screen is off. Disabling this ensures your rules are active 24/7 without interruption."
                                                                        )
                                                        },
                                                        action = {
                                                                Icon(
                                                                        Icons.AutoMirrored.Filled
                                                                                .ArrowForward,
                                                                        contentDescription = null,
                                                                        tint =
                                                                                Color.White.copy(
                                                                                        alpha = 0.5f
                                                                                ),
                                                                        modifier =
                                                                                Modifier.size(20.dp)
                                                                )
                                                        },
                                                        onClick = {
                                                                val intent =
                                                                        Intent(
                                                                                Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                                                                        )
                                                                context.startActivity(intent)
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
                                KavachSettingsItem(
                                        title = "Block YouTube Shorts",
                                        subtitle = "Blocks all access to YouTube Shorts",
                                        onInfoClick = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block YouTube Shorts",
                                                                enabledText =
                                                                        "Completely prevents access to YouTube Shorts to stop doom-scrolling.",
                                                                disabledText =
                                                                        "YouTube Shorts are accessible."
                                                        )
                                        },
                                        action = {
                                                Box(
                                                        modifier =
                                                                Modifier.clickable(
                                                                        enabled =
                                                                                isLocked &&
                                                                                        isShortsBlockEnabled,
                                                                        indication = null,
                                                                        interactionSource =
                                                                                remember {
                                                                                        MutableInteractionSource()
                                                                                }
                                                                ) {
                                                                        Toast.makeText(
                                                                                        context,
                                                                                        "Cannot change this while blocker is active",
                                                                                        Toast.LENGTH_SHORT
                                                                                )
                                                                                .show()
                                                                }
                                                ) {
                                                        KavachSwitch(
                                                                checked = isShortsBlockEnabled,
                                                                enabled =
                                                                        !isLocked ||
                                                                                !isShortsBlockEnabled,
                                                                onCheckedChange = {
                                                                        isShortsBlockEnabled = it
                                                                        KavachPreferences
                                                                                .setShortsBlockEnabled(
                                                                                        context,
                                                                                        it
                                                                                )
                                                                }
                                                        )
                                                }
                                        }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                KavachSettingsItem(
                                        title = "Block Instagram Reels",
                                        subtitle = "Blocks all access to Instagram Reels",
                                        onInfoClick = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Instagram Reels",
                                                                enabledText =
                                                                        "Removes the Reels tab and blocks video playback to keep you focused on what matters.",
                                                                disabledText =
                                                                        "Instagram Reels function normally."
                                                        )
                                        },
                                        action = {
                                                Box(
                                                        modifier =
                                                                Modifier.clickable(
                                                                        enabled =
                                                                                isLocked &&
                                                                                        isReelsBlockEnabled,
                                                                        indication = null,
                                                                        interactionSource =
                                                                                remember {
                                                                                        MutableInteractionSource()
                                                                                }
                                                                ) {
                                                                        Toast.makeText(
                                                                                        context,
                                                                                        "Cannot change this while blocker is active",
                                                                                        Toast.LENGTH_SHORT
                                                                                )
                                                                                .show()
                                                                }
                                                ) {
                                                        KavachSwitch(
                                                                checked = isReelsBlockEnabled,
                                                                enabled =
                                                                        !isLocked ||
                                                                                !isReelsBlockEnabled,
                                                                onCheckedChange = {
                                                                        isReelsBlockEnabled = it
                                                                        KavachPreferences
                                                                                .setReelsBlockEnabled(
                                                                                        context,
                                                                                        it
                                                                                )
                                                                }
                                                        )
                                                }
                                        }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                KavachSettingsItem(
                                        title = "Block Instagram Search",
                                        subtitle = "Disables Search & Explore tab",
                                        onInfoClick = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Instagram Search",
                                                                enabledText =
                                                                        "Blocks the Search and Explore tab on Instagram to prevent aimless browsing.",
                                                                disabledText =
                                                                        "Search and Explore are fully accessible."
                                                        )
                                        },
                                        action = {
                                                Box(
                                                        modifier =
                                                                Modifier.clickable(
                                                                        enabled =
                                                                                isLocked &&
                                                                                        isInstaSearchBlockEnabled,
                                                                        indication = null,
                                                                        interactionSource =
                                                                                remember {
                                                                                        MutableInteractionSource()
                                                                                }
                                                                ) {
                                                                        Toast.makeText(
                                                                                        context,
                                                                                        "Cannot change this while blocker is active",
                                                                                        Toast.LENGTH_SHORT
                                                                                )
                                                                                .show()
                                                                }
                                                ) {
                                                        KavachSwitch(
                                                                checked = isInstaSearchBlockEnabled,
                                                                enabled =
                                                                        !isLocked ||
                                                                                !isInstaSearchBlockEnabled,
                                                                onCheckedChange = {
                                                                        isInstaSearchBlockEnabled =
                                                                                it
                                                                        KavachPreferences
                                                                                .setInstaSearchBlockEnabled(
                                                                                        context,
                                                                                        it
                                                                                )
                                                                }
                                                        )
                                                }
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

                                KavachSettingsItem(
                                        title = "Block Specific Apps",
                                        subtitle = "Select apps to completely block",
                                        onInfoClick = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Specific Apps",
                                                                description =
                                                                        "Choose which applications to restrict. When the blocker is active, these selected apps will be completely inaccessible."
                                                        )
                                        },
                                        onClick = { showAppSelectionDialog.value = true },
                                        action = {
                                                Icon(
                                                        Icons.AutoMirrored.Filled.ArrowForward,
                                                        contentDescription = null,
                                                        tint = Color.White.copy(alpha = 0.5f),
                                                        modifier = Modifier.size(20.dp)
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
                                var isUninstallProtectionEnabled by remember {
                                        mutableStateOf(
                                                KavachPreferences.isUninstallProtectionEnabled(
                                                        context
                                                )
                                        )
                                }

                                KavachSettingsItem(
                                        title = "Uninstall Protection",
                                        subtitle = "Prevents app removal when locked",
                                        onInfoClick = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Uninstall Protection",
                                                                enabledText =
                                                                        "Prevents Kavach from being uninstalled during an active block session, ensuring you stick to your commitment.",
                                                                disabledText =
                                                                        "App can be uninstalled freely."
                                                        )
                                        },
                                        action = {
                                                Box(
                                                        modifier =
                                                                Modifier.clickable(
                                                                        enabled =
                                                                                isLocked &&
                                                                                        isUninstallProtectionEnabled,
                                                                        indication = null,
                                                                        interactionSource =
                                                                                remember {
                                                                                        MutableInteractionSource()
                                                                                }
                                                                ) {
                                                                        Toast.makeText(
                                                                                        context,
                                                                                        "Cannot change this while blocker is active",
                                                                                        Toast.LENGTH_SHORT
                                                                                )
                                                                                .show()
                                                                }
                                                ) {
                                                        KavachSwitch(
                                                                checked =
                                                                        isUninstallProtectionEnabled,
                                                                enabled =
                                                                        !isLocked ||
                                                                                !isUninstallProtectionEnabled,
                                                                onCheckedChange = {
                                                                        isUninstallProtectionEnabled =
                                                                                it
                                                                        KavachPreferences
                                                                                .setUninstallProtectionEnabled(
                                                                                        context,
                                                                                        it
                                                                                )
                                                                }
                                                        )
                                                }
                                        }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                KavachSettingsItem(
                                        title = "Block Phone Reboot",
                                        subtitle = "Prevents bypassing by restart",
                                        onInfoClick = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Phone Reboot",
                                                                enabledText =
                                                                        "Prevents powering off or restarting the phone during a block session to ensure rules are enforced.",
                                                                disabledText =
                                                                        "Power menu works normally."
                                                        )
                                        },
                                        action = {
                                                Box(
                                                        modifier =
                                                                Modifier.clickable(
                                                                        enabled =
                                                                                isLocked &&
                                                                                        isBlockingEnabled, // Only clickable if it IS locked and thus the switch is disabled
                                                                        indication = null,
                                                                        interactionSource =
                                                                                remember {
                                                                                        MutableInteractionSource()
                                                                                }
                                                                ) {
                                                                        Toast.makeText(
                                                                                        context,
                                                                                        "Cannot change this while blocker is active",
                                                                                        Toast.LENGTH_SHORT
                                                                                )
                                                                                .show()
                                                                }
                                                ) {
                                                        KavachSwitch(
                                                                checked = isBlockingEnabled,
                                                                enabled =
                                                                        !isLocked ||
                                                                                !isBlockingEnabled,
                                                                onCheckedChange = { enabled ->
                                                                        if (enabled &&
                                                                                        !isAccessibilityEnabled
                                                                        ) {
                                                                                Toast.makeText(
                                                                                                context,
                                                                                                "Enable Accessibility first",
                                                                                                Toast.LENGTH_SHORT
                                                                                        )
                                                                                        .show()
                                                                                openAccessibilitySettings()
                                                                                return@KavachSwitch
                                                                        }
                                                                        isBlockingEnabled = enabled
                                                                        KavachPreferences
                                                                                .setBlockingEnabled(
                                                                                        context,
                                                                                        enabled
                                                                                )
                                                                }
                                                        )
                                                }
                                        }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                KavachSettingsItem(
                                        title = "Block Developer Options",
                                        subtitle = "Prevents system setting tampering",
                                        onInfoClick = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Block Developer Options",
                                                                enabledText =
                                                                        "Blocks access to Developer Options to prevent bypassing the app via system settings.",
                                                                disabledText =
                                                                        "Developer Options are accessible."
                                                        )
                                        },
                                        action = {
                                                Box(
                                                        modifier =
                                                                Modifier.clickable(
                                                                        enabled =
                                                                                isLocked &&
                                                                                        isDevOptionsBlockEnabled,
                                                                        indication = null,
                                                                        interactionSource =
                                                                                remember {
                                                                                        MutableInteractionSource()
                                                                                }
                                                                ) {
                                                                        Toast.makeText(
                                                                                        context,
                                                                                        "Cannot change this while blocker is active",
                                                                                        Toast.LENGTH_SHORT
                                                                                )
                                                                                .show()
                                                                }
                                                ) {
                                                        KavachSwitch(
                                                                checked = isDevOptionsBlockEnabled,
                                                                enabled =
                                                                        !isLocked ||
                                                                                !isDevOptionsBlockEnabled,
                                                                onCheckedChange = {
                                                                        isDevOptionsBlockEnabled =
                                                                                it
                                                                        KavachPreferences
                                                                                .setDeveloperOptionsBlockEnabled(
                                                                                        context,
                                                                                        it
                                                                                )
                                                                }
                                                        )
                                                }
                                        }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                var isFamilyFilterEnabled by remember {
                                        mutableStateOf(
                                                KavachPreferences.isFamilyFilterEnabled(context)
                                        )
                                }
                                KavachSettingsItem(
                                        title = "Block Unsupported Browser & Incognito",
                                        subtitle = "Blocks Incognito & other browsers",
                                        onInfoClick = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title =
                                                                        "Block Unsupported Browser & Incognito",
                                                                enabledText =
                                                                        "Restricts web browsing to supported browsers (like Chrome) and blocks Incognito mode.",
                                                                disabledText =
                                                                        "All browsers and modes are allowed."
                                                        )
                                        },
                                        action = {
                                                Box(
                                                        modifier =
                                                                Modifier.clickable(
                                                                        enabled =
                                                                                isLocked &&
                                                                                        isFamilyFilterEnabled,
                                                                        indication = null,
                                                                        interactionSource =
                                                                                remember {
                                                                                        MutableInteractionSource()
                                                                                }
                                                                ) {
                                                                        Toast.makeText(
                                                                                        context,
                                                                                        "Cannot change this while blocker is active",
                                                                                        Toast.LENGTH_SHORT
                                                                                )
                                                                                .show()
                                                                }
                                                ) {
                                                        KavachSwitch(
                                                                checked = isFamilyFilterEnabled,
                                                                enabled =
                                                                        !isLocked ||
                                                                                !isFamilyFilterEnabled,
                                                                onCheckedChange = {
                                                                        isFamilyFilterEnabled = it
                                                                        KavachPreferences
                                                                                .setFamilyFilterEnabled(
                                                                                        context,
                                                                                        it
                                                                                )
                                                                }
                                                        )
                                                }
                                        }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                var isBatteryProtectionEnabled by remember {
                                        mutableStateOf(
                                                KavachPreferences.isBatteryProtectionEnabled(
                                                        context
                                                )
                                        )
                                }
                                var batteryProtectionConfig by remember {
                                        mutableStateOf(
                                                KavachPreferences.getBatteryProtectionConfig(
                                                        context
                                                )
                                        )
                                }
                                val showBatteryDialog = remember { mutableStateOf(false) }

                                KavachSettingsItem(
                                        title = "Smart Battery Protection",
                                        subtitle =
                                                if (isBatteryProtectionEnabled)
                                                        "Tap to configure rules"
                                                else "Disabled",
                                        onInfoClick = {
                                                infoDialogData =
                                                        RuleInfo(
                                                                title = "Smart Battery Protection",
                                                                description =
                                                                        "Prevents usage when battery is low to ensure you don't get stranded.\n\nTap to configure custom thresholds and actions (Notify, Warn, Strict Lock).",
                                                                enabledText =
                                                                        "Battery rules are active.",
                                                                disabledText =
                                                                        "Battery rules are ignored."
                                                        )
                                        },
                                        action = {
                                                Row(
                                                        verticalAlignment =
                                                                Alignment.CenterVertically,
                                                        horizontalArrangement =
                                                                Arrangement.spacedBy(12.dp)
                                                ) {
                                                        // Configure button - opens dialog
                                                        Box(
                                                                modifier =
                                                                        Modifier.clip(
                                                                                        RoundedCornerShape(
                                                                                                8.dp
                                                                                        )
                                                                                )
                                                                                .background(
                                                                                        KavachPurple
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.2f
                                                                                                )
                                                                                )
                                                                                .clickable {
                                                                                        showBatteryDialog
                                                                                                .value =
                                                                                                true
                                                                                }
                                                                                .padding(
                                                                                        horizontal =
                                                                                                12.dp,
                                                                                        vertical =
                                                                                                6.dp
                                                                                )
                                                        ) {
                                                                Row(
                                                                        verticalAlignment =
                                                                                Alignment
                                                                                        .CenterVertically,
                                                                        horizontalArrangement =
                                                                                Arrangement
                                                                                        .spacedBy(
                                                                                                4.dp
                                                                                        )
                                                                ) {
                                                                        Text(
                                                                                text = "Configure",
                                                                                fontSize = 12.sp,
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .Medium,
                                                                                color = KavachPurple
                                                                        )
                                                                        Icon(
                                                                                Icons.Default
                                                                                        .Settings,
                                                                                contentDescription =
                                                                                        null,
                                                                                tint = KavachPurple,
                                                                                modifier =
                                                                                        Modifier.size(
                                                                                                14.dp
                                                                                        )
                                                                        )
                                                                }
                                                        }

                                                        // Toggle switch
                                                        Box(
                                                                modifier =
                                                                        Modifier.clickable(
                                                                                enabled =
                                                                                        isLocked &&
                                                                                                isBatteryProtectionEnabled,
                                                                                indication = null,
                                                                                interactionSource =
                                                                                        remember {
                                                                                                MutableInteractionSource()
                                                                                        }
                                                                        ) {
                                                                                Toast.makeText(
                                                                                                context,
                                                                                                "Cannot disable while blocker is active",
                                                                                                Toast.LENGTH_SHORT
                                                                                        )
                                                                                        .show()
                                                                        }
                                                        ) {
                                                                KavachSwitch(
                                                                        checked =
                                                                                isBatteryProtectionEnabled,
                                                                        enabled =
                                                                                !isLocked ||
                                                                                        !isBatteryProtectionEnabled,
                                                                        onCheckedChange = {
                                                                                isBatteryProtectionEnabled =
                                                                                        it
                                                                                KavachPreferences
                                                                                        .setBatteryProtectionEnabled(
                                                                                                context,
                                                                                                it
                                                                                        )
                                                                        }
                                                                )
                                                        }
                                                }
                                        }
                                )

                                if (showBatteryDialog.value) {
                                        BatteryProtectionDialog(
                                                initialConfigRaw = batteryProtectionConfig,
                                                isLocked = isLocked,
                                                onSave = { newConfig ->
                                                        batteryProtectionConfig = newConfig
                                                        KavachPreferences
                                                                .setBatteryProtectionConfig(
                                                                        context,
                                                                        newConfig
                                                                )
                                                },
                                                onDismiss = { showBatteryDialog.value = false }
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

                        var selectedDelay by remember {
                                mutableLongStateOf(KavachPreferences.getBlockDelay(context))
                        }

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
                                                Text(
                                                        text = "${selectedDelay / 1000}s",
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

                                        val delayOptions = listOf(3000L, 5000L, 15000L, 30000L)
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
                                                        selectedDelay = delayOptions[index]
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
