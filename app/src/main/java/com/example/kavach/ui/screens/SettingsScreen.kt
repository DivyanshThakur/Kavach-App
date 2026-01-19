package com.example.kavach.ui.screens

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.kavach.ui.components.AppSelectionDialog
import com.example.kavach.ui.components.KavachGlassCard
import com.example.kavach.ui.components.KavachSettingsItem
import com.example.kavach.ui.components.KavachSlider
import com.example.kavach.ui.components.KavachSwitch
import com.example.kavach.util.KavachPreferences
import com.example.kavach.util.PermissionUtils
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
        val context = LocalContext.current
        var refreshTrigger by remember { mutableIntStateOf(0) }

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
                                .background(
                                        brush =
                                                Brush.verticalGradient(
                                                        colors =
                                                                listOf(
                                                                        Color(0xFF1a1a2e),
                                                                        Color(0xFF16213e)
                                                                )
                                                )
                                )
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
                                        color = Color(0xFF8e2de2),
                                        letterSpacing = 1.sp,
                                        modifier = Modifier.padding(start = 8.dp)
                                )

                                KavachGlassCard {
                                        if (isAutoStartAvailable) {
                                                KavachSettingsItem(
                                                        icon = Icons.Default.SettingsSystemDaydream,
                                                        title = "Enable Autostart",
                                                        subtitle =
                                                                "Required for background protection",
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
                                                        icon = Icons.Default.BatteryStd,
                                                        title = "Ignore Battery Optimization",
                                                        subtitle = "Action Required",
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

                // Core Protection Section
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                                text = "CORE PROTECTION",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8e2de2),
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(start = 8.dp)
                        )

                        KavachGlassCard {
                                KavachSettingsItem(
                                        icon = Icons.Default.PowerSettingsNew,
                                        title = "Block Phone Reboot",
                                        subtitle =
                                                if (isBlockingEnabled) "Protection active"
                                                else "Protection disabled",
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
                                        icon = Icons.Default.DeveloperMode,
                                        title = "Block Developer Options",
                                        subtitle =
                                                if (isDevOptionsBlockEnabled) "Access blocked"
                                                else "Access allowed",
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
                                        icon = Icons.Default.Public,
                                        title = "Block Unsupported Browser & Incognito",
                                        subtitle = "Enforce Chrome & block Incognito",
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

                                var isBatteryOptEnabled by remember {
                                        mutableStateOf(
                                                KavachPreferences.isBatteryOptimizationEnabled(
                                                        context
                                                )
                                        )
                                }
                                KavachSettingsItem(
                                        icon = Icons.Default.BatteryChargingFull,
                                        title = "Force Phone Charging",
                                        subtitle = "Block phone usage until charged",
                                        action = {
                                                Box(
                                                        modifier =
                                                                Modifier.clickable(
                                                                        enabled =
                                                                                isLocked &&
                                                                                        isBatteryOptEnabled,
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
                                                                checked = isBatteryOptEnabled,
                                                                enabled =
                                                                        !isLocked ||
                                                                                !isBatteryOptEnabled,
                                                                onCheckedChange = {
                                                                        isBatteryOptEnabled = it
                                                                        KavachPreferences
                                                                                .setBatteryOptimizationEnabled(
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
                                color = Color(0xFF8e2de2),
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(start = 8.dp)
                        )

                        KavachGlassCard {
                                var isDistractingAppsBlockEnabled by remember {
                                        mutableStateOf(
                                                KavachPreferences.isDistractingAppsBlockEnabled(
                                                        context
                                                )
                                        )
                                }

                                KavachSettingsItem(
                                        icon = Icons.Default.Block,
                                        title = "Block Distracting Apps",
                                        subtitle = "Main toggle for app blocker",
                                        action = {
                                                Box(
                                                        modifier =
                                                                Modifier.clickable(
                                                                        enabled =
                                                                                isLocked &&
                                                                                        isDistractingAppsBlockEnabled,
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
                                                                        isDistractingAppsBlockEnabled,
                                                                enabled =
                                                                        !isLocked ||
                                                                                !isDistractingAppsBlockEnabled,
                                                                onCheckedChange = {
                                                                        isDistractingAppsBlockEnabled =
                                                                                it
                                                                        KavachPreferences
                                                                                .setDistractingAppsBlockEnabled(
                                                                                        context,
                                                                                        it
                                                                                )
                                                                }
                                                        )
                                                }
                                        }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                val showAppSelectionDialog = remember { mutableStateOf(false) }

                                KavachSettingsItem(
                                        icon = Icons.Default.Apps,
                                        title = "Block Specific Apps",
                                        subtitle = "Manage custom block list",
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

                // Social Media Specific Section
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                                text = "SOCIAL MEDIA CONTROLS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8e2de2),
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(start = 8.dp)
                        )

                        KavachGlassCard {
                                KavachSettingsItem(
                                        icon = Icons.Default.PlayCircle,
                                        title = "Block YouTube Shorts",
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
                                        icon = Icons.Default.Movie,
                                        title = "Block Instagram Reels",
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
                                        icon = Icons.Default.Search,
                                        title = "Block Instagram Search",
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

                // Advanced Section
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                                text = "ADVANCED",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8e2de2),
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
                                                        color = Color(0xFF8e2de2)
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
}
