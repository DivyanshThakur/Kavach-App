package com.example.kavach.ui.screens

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.util.KavachPreferences
import com.example.kavach.util.PermissionUtils
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current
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

        // Launchers

        // Helper Actions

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

        // Auto-refresh on resume (simulated via LaunchedEffect loop or OnLifecycleEvent - simple
        // loop is
        // easier for now)
        LaunchedEffect(Unit) {
                while (true) {
                        delay(1000)
                        refreshTrigger++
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
                                .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
                Text(
                        text = "Settings",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 8.dp)
                )

                // Main toggle card
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = Color.White.copy(alpha = 0.08f)
                                ),
                        shape = RoundedCornerShape(16.dp)
                ) {
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                                text = "Block Phone Reboot",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text =
                                                        if (isBlockingEnabled) "Protection active"
                                                        else "Protection disabled",
                                                fontSize = 14.sp,
                                                color =
                                                        if (isBlockingEnabled) Color(0xFF4ade80)
                                                        else Color.White.copy(alpha = 0.5f)
                                        )
                                }
                                Switch(
                                        checked = isBlockingEnabled,
                                        enabled =
                                                !isLocked ||
                                                        !isBlockingEnabled, // Allow enabling if
                                        // disabled
                                        onCheckedChange = { enabled ->
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                if (enabled && !isAccessibilityEnabled) {
                                                        Toast.makeText(
                                                                        context,
                                                                        "Please enable Accessibility Service first",
                                                                        Toast.LENGTH_SHORT
                                                                )
                                                                .show()
                                                        openAccessibilitySettings()
                                                        return@Switch
                                                }
                                                isBlockingEnabled = enabled
                                                KavachPreferences.setBlockingEnabled(
                                                        context,
                                                        enabled
                                                )
                                        },
                                        colors =
                                                SwitchDefaults.colors(
                                                        checkedThumbColor = Color.White,
                                                        checkedTrackColor = Color(0xFF8e2de2),
                                                        uncheckedThumbColor =
                                                                Color.White.copy(alpha = 0.7f),
                                                        uncheckedTrackColor =
                                                                Color.White.copy(alpha = 0.2f),
                                                        disabledCheckedThumbColor = Color.Gray,
                                                        disabledCheckedTrackColor = Color.DarkGray,
                                                        disabledUncheckedThumbColor = Color.Gray,
                                                        disabledUncheckedTrackColor =
                                                                Color.DarkGray.copy(alpha = 0.5f)
                                                )
                                )
                        }
                }

                // Block Developer Options Card
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = Color.White.copy(alpha = 0.08f)
                                ),
                        shape = RoundedCornerShape(16.dp)
                ) {
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                                text = "Block Developer Options",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text =
                                                        if (isDevOptionsBlockEnabled)
                                                                "Access blocked"
                                                        else "Access allowed",
                                                fontSize = 14.sp,
                                                color =
                                                        if (isDevOptionsBlockEnabled)
                                                                Color(0xFF4ade80)
                                                        else Color.White.copy(alpha = 0.5f)
                                        )
                                }
                                Switch(
                                        checked = isDevOptionsBlockEnabled,
                                        enabled =
                                                !isLocked ||
                                                        !isDevOptionsBlockEnabled, // Allow enabling
                                        // if disabled
                                        onCheckedChange = { enabled ->
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                isDevOptionsBlockEnabled = enabled
                                                KavachPreferences.setDeveloperOptionsBlockEnabled(
                                                        context,
                                                        enabled
                                                )
                                        },
                                        colors =
                                                SwitchDefaults.colors(
                                                        checkedThumbColor = Color.White,
                                                        checkedTrackColor = Color(0xFF8e2de2),
                                                        uncheckedThumbColor =
                                                                Color.White.copy(alpha = 0.7f),
                                                        uncheckedTrackColor =
                                                                Color.White.copy(alpha = 0.2f),
                                                        disabledCheckedThumbColor = Color.Gray,
                                                        disabledCheckedTrackColor = Color.DarkGray,
                                                        disabledUncheckedThumbColor = Color.Gray,
                                                        disabledUncheckedTrackColor =
                                                                Color.DarkGray.copy(alpha = 0.5f)
                                                )
                                )
                        }
                }

                // Family Filter Card
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = Color.White.copy(alpha = 0.08f)
                                ),
                        shape = RoundedCornerShape(16.dp)
                ) {
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                                text = "Block Unsupported Browser & Incognito",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text = "Enforce Chrome & block Incognito",
                                                fontSize = 14.sp,
                                                color = Color.White.copy(alpha = 0.5f)
                                        )
                                }
                                var isFamilyFilterEnabled by remember {
                                        mutableStateOf(
                                                KavachPreferences.isFamilyFilterEnabled(context)
                                        )
                                }
                                Switch(
                                        checked = isFamilyFilterEnabled,
                                        enabled = !isLocked || !isFamilyFilterEnabled,
                                        onCheckedChange = { enabled ->
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                isFamilyFilterEnabled = enabled
                                                KavachPreferences.setFamilyFilterEnabled(
                                                        context,
                                                        enabled
                                                )
                                        },
                                        colors =
                                                SwitchDefaults.colors(
                                                        checkedThumbColor = Color.White,
                                                        checkedTrackColor = Color(0xFF8e2de2),
                                                        uncheckedThumbColor =
                                                                Color.White.copy(alpha = 0.7f),
                                                        uncheckedTrackColor =
                                                                Color.White.copy(alpha = 0.2f),
                                                        disabledCheckedThumbColor = Color.Gray,
                                                        disabledCheckedTrackColor = Color.DarkGray,
                                                        disabledUncheckedThumbColor = Color.Gray,
                                                        disabledUncheckedTrackColor =
                                                                Color.DarkGray.copy(alpha = 0.5f)
                                                )
                                )
                        }
                }

                // Battery Optimization Card
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = Color.White.copy(alpha = 0.08f)
                                ),
                        shape = RoundedCornerShape(16.dp)
                ) {
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                                text = "Force Phone Charging",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text = "Block phone usage until charged",
                                                fontSize = 14.sp,
                                                color = Color.White.copy(alpha = 0.5f)
                                        )
                                }
                                var isBatteryOptEnabled by remember {
                                        mutableStateOf(
                                                KavachPreferences.isBatteryOptimizationEnabled(
                                                        context
                                                )
                                        )
                                }
                                Switch(
                                        checked = isBatteryOptEnabled,
                                        enabled = !isLocked || !isBatteryOptEnabled,
                                        onCheckedChange = { enabled ->
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                isBatteryOptEnabled = enabled
                                                KavachPreferences.setBatteryOptimizationEnabled(
                                                        context,
                                                        enabled
                                                )
                                        },
                                        colors =
                                                SwitchDefaults.colors(
                                                        checkedThumbColor = Color.White,
                                                        checkedTrackColor = Color(0xFF8e2de2),
                                                        uncheckedThumbColor =
                                                                Color.White.copy(alpha = 0.7f),
                                                        uncheckedTrackColor =
                                                                Color.White.copy(alpha = 0.2f),
                                                        disabledCheckedThumbColor = Color.Gray,
                                                        disabledCheckedTrackColor = Color.DarkGray,
                                                        disabledUncheckedThumbColor = Color.Gray,
                                                        disabledUncheckedTrackColor =
                                                                Color.DarkGray.copy(alpha = 0.5f)
                                                )
                                )
                        }
                }

                // Distracting Apps Blocking Card
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = Color.White.copy(alpha = 0.08f)
                                ),
                        shape = RoundedCornerShape(16.dp)
                ) {
                        var isDistractingAppsBlockEnabled by remember {
                                mutableStateOf(
                                        KavachPreferences.isDistractingAppsBlockEnabled(context)
                                )
                        }
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                                text = "Block Distracting Apps",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text = "Block unwanted apps",
                                                fontSize = 14.sp,
                                                color = Color.White.copy(alpha = 0.5f)
                                        )
                                }
                                Switch(
                                        checked = isDistractingAppsBlockEnabled,
                                        enabled = !isLocked || !isDistractingAppsBlockEnabled,
                                        onCheckedChange = { enabled ->
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                isDistractingAppsBlockEnabled = enabled
                                                KavachPreferences.setDistractingAppsBlockEnabled(
                                                        context,
                                                        enabled
                                                )
                                        },
                                        colors =
                                                SwitchDefaults.colors(
                                                        checkedThumbColor = Color.White,
                                                        checkedTrackColor = Color(0xFF8e2de2),
                                                        uncheckedThumbColor =
                                                                Color.White.copy(alpha = 0.7f),
                                                        uncheckedTrackColor =
                                                                Color.White.copy(alpha = 0.2f),
                                                        disabledCheckedThumbColor = Color.Gray,
                                                        disabledCheckedTrackColor = Color.DarkGray,
                                                        disabledUncheckedThumbColor = Color.Gray,
                                                        disabledUncheckedTrackColor =
                                                                Color.DarkGray.copy(alpha = 0.5f)
                                                )
                                )
                        }

                        // Custom Apps Blocked (Nested)
                        HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 20.dp),
                                color = Color.White.copy(alpha = 0.1f)
                        )

                        val showAppSelectionDialog = remember { mutableStateOf(false) }

                        Row(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .clickable { showAppSelectionDialog.value = true }
                                                .padding(vertical = 8.dp, horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                                text = "Block Specific Apps",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color.White
                                        )
                                        Text(
                                                text = "Add custom apps to block list",
                                                fontSize = 12.sp,
                                                color = Color.White.copy(alpha = 0.5f)
                                        )
                                }
                                Icon(
                                        Icons.Default.ArrowForward,
                                        contentDescription = "Open",
                                        tint = Color.White.copy(alpha = 0.7f)
                                )
                        }

                        if (showAppSelectionDialog.value) {
                                com.example.kavach.ui.components.AppSelectionDialog(
                                        onDismiss = { showAppSelectionDialog.value = false },
                                        isBlockingEnabled = isLocked // Pass isLocked instead of
                                        // isBlockingEnabled
                                        )
                        }
                }

                // App Specific Blocking Card
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = Color.White.copy(alpha = 0.08f)
                                ),
                        shape = RoundedCornerShape(16.dp)
                ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                                Text(
                                        text = "Social Media Blocking",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                )

                                // YouTube Shorts
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        Text(
                                                text = "Block YouTube Shorts",
                                                fontSize = 16.sp,
                                                color = Color.White.copy(alpha = 0.9f)
                                        )
                                        Switch(
                                                checked = isShortsBlockEnabled,
                                                enabled = !isLocked || !isShortsBlockEnabled,
                                                onCheckedChange = { enabled ->
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.LongPress
                                                        )
                                                        isShortsBlockEnabled = enabled
                                                        KavachPreferences.setShortsBlockEnabled(
                                                                context,
                                                                enabled
                                                        )
                                                },
                                                colors =
                                                        SwitchDefaults.colors(
                                                                checkedThumbColor = Color.White,
                                                                checkedTrackColor =
                                                                        Color(0xFF8e2de2),
                                                                uncheckedThumbColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.7f
                                                                        ),
                                                                uncheckedTrackColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.2f
                                                                        ),
                                                                disabledCheckedThumbColor =
                                                                        Color.Gray,
                                                                disabledCheckedTrackColor =
                                                                        Color.DarkGray,
                                                                disabledUncheckedThumbColor =
                                                                        Color.Gray,
                                                                disabledUncheckedTrackColor =
                                                                        Color.DarkGray.copy(
                                                                                alpha = 0.5f
                                                                        )
                                                        )
                                        )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Instagram Reels
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        Text(
                                                text = "Block Instagram Reels",
                                                fontSize = 16.sp,
                                                color = Color.White.copy(alpha = 0.9f)
                                        )
                                        Switch(
                                                checked = isReelsBlockEnabled,
                                                enabled = !isLocked || !isReelsBlockEnabled,
                                                onCheckedChange = { enabled ->
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.LongPress
                                                        )
                                                        isReelsBlockEnabled = enabled
                                                        KavachPreferences.setReelsBlockEnabled(
                                                                context,
                                                                enabled
                                                        )
                                                },
                                                colors =
                                                        SwitchDefaults.colors(
                                                                checkedThumbColor = Color.White,
                                                                checkedTrackColor =
                                                                        Color(0xFF8e2de2),
                                                                uncheckedThumbColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.7f
                                                                        ),
                                                                uncheckedTrackColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.2f
                                                                        ),
                                                                disabledCheckedThumbColor =
                                                                        Color.Gray,
                                                                disabledCheckedTrackColor =
                                                                        Color.DarkGray,
                                                                disabledUncheckedThumbColor =
                                                                        Color.Gray,
                                                                disabledUncheckedTrackColor =
                                                                        Color.DarkGray.copy(
                                                                                alpha = 0.5f
                                                                        )
                                                        )
                                        )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Instagram Search
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        Text(
                                                text = "Block Instagram Search",
                                                fontSize = 16.sp,
                                                color = Color.White.copy(alpha = 0.9f)
                                        )
                                        Switch(
                                                checked = isInstaSearchBlockEnabled,
                                                enabled = !isLocked || !isInstaSearchBlockEnabled,
                                                onCheckedChange = { enabled ->
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.LongPress
                                                        )
                                                        isInstaSearchBlockEnabled = enabled
                                                        KavachPreferences
                                                                .setInstaSearchBlockEnabled(
                                                                        context,
                                                                        enabled
                                                                )
                                                },
                                                colors =
                                                        SwitchDefaults.colors(
                                                                checkedThumbColor = Color.White,
                                                                checkedTrackColor =
                                                                        Color(0xFF8e2de2),
                                                                uncheckedThumbColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.7f
                                                                        ),
                                                                uncheckedTrackColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.2f
                                                                        ),
                                                                disabledCheckedThumbColor =
                                                                        Color.Gray,
                                                                disabledCheckedTrackColor =
                                                                        Color.DarkGray,
                                                                disabledUncheckedThumbColor =
                                                                        Color.Gray,
                                                                disabledUncheckedTrackColor =
                                                                        Color.DarkGray.copy(
                                                                                alpha = 0.5f
                                                                        )
                                                        )
                                        )
                                }
                        }
                }

                // Block Delay Duration Card
                var selectedDelay by remember {
                        mutableLongStateOf(KavachPreferences.getBlockDelay(context))
                }

                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = Color.White.copy(alpha = 0.08f)
                                ),
                        shape = RoundedCornerShape(16.dp)
                ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        Column {
                                                Text(
                                                        text = "Unblock Delay",
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color.White
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                        text =
                                                                "Wait time for closing blocked screen",
                                                        fontSize = 14.sp,
                                                        color = Color.White.copy(alpha = 0.5f)
                                                )
                                        }
                                        Text(
                                                text = "${selectedDelay / 1000}s",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF8e2de2)
                                        )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Delay Slider
                                val delayOptions = listOf(3000L, 5000L, 15000L, 30000L)
                                val currentDelayIndex =
                                        delayOptions
                                                .indexOf(selectedDelay)
                                                .coerceAtLeast(0)
                                                .toFloat()

                                Slider(
                                        value = currentDelayIndex,
                                        onValueChange = { value ->
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.TextHandleMove
                                                )
                                                val index =
                                                        value.roundToInt()
                                                                .coerceIn(0, delayOptions.lastIndex)
                                                selectedDelay = delayOptions[index]
                                        },
                                        onValueChangeFinished = {
                                                KavachPreferences.setBlockDelay(
                                                        context,
                                                        selectedDelay
                                                )
                                        },
                                        valueRange = 0f..delayOptions.lastIndex.toFloat(),
                                        steps = delayOptions.size - 2, // Steps between 0 and max
                                        enabled = !isLocked,
                                        colors =
                                                SliderDefaults.colors(
                                                        thumbColor = Color.White,
                                                        activeTrackColor = Color(0xFF8e2de2),
                                                        inactiveTrackColor =
                                                                Color.White.copy(alpha = 0.2f),
                                                        disabledThumbColor = Color.Gray,
                                                        disabledActiveTrackColor = Color.DarkGray,
                                                        disabledInactiveTrackColor =
                                                                Color.DarkGray.copy(alpha = 0.5f)
                                                )
                                )
                        }
                }
        }
}
