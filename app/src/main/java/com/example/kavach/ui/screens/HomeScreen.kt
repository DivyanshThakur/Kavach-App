package com.example.kavach.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.ui.components.BigPowerButton
import com.example.kavach.ui.components.FlipClockTimer
import com.example.kavach.ui.components.LockDurationDialog
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachBlueMedium
import com.example.kavach.ui.theme.KavachGreen
import com.example.kavach.util.KavachPreferences
import com.example.kavach.util.PermissionUtils
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay

@Composable
fun HomeScreen() {
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current
        val currentTime by
                produceState(initialValue = System.currentTimeMillis()) {
                        while (true) {
                                delay(1000)
                                value = System.currentTimeMillis()

                                // Permission Sync: Reset lock if permissions are lost
                                if (KavachPreferences.isLocked(context)) {
                                        val hasAccessibility =
                                                PermissionUtils.isAccessibilityServiceEnabled(
                                                        context
                                                )
                                        val hasAdmin = PermissionUtils.isDeviceAdminActive(context)

                                        if (!hasAccessibility || !hasAdmin) {
                                                KavachPreferences.setLockEndTime(context, 0)
                                        }
                                }
                        }
                }

        // State
        val isLocked = KavachPreferences.isLocked(context)
        val lockEndTime = KavachPreferences.getLockEndTime(context)
        val streakStartTime = KavachPreferences.getStreakStartTime(context)

        // Dialogs
        var showLockDialog by remember { mutableStateOf(false) }
        var showStatusOverlay by remember { mutableStateOf(false) }

        var showPermissionDialog by remember { mutableStateOf(false) }
        var showBlockingRequirementDialog by remember { mutableStateOf(false) }

        // Check permissions
        fun checkPermissionsAndShowDialog() {
                val hasAccessibility = PermissionUtils.isAccessibilityServiceEnabled(context)
                val hasAdmin = PermissionUtils.isDeviceAdminActive(context)

                if (hasAccessibility && hasAdmin) {
                        showLockDialog = true
                } else {
                        showPermissionDialog = true
                }
        }

        Box(
                modifier =
                        Modifier.fillMaxSize()
                                .background(
                                        brush =
                                                Brush.verticalGradient(
                                                        colors =
                                                                listOf(
                                                                        KavachBlueDark,
                                                                        KavachBlueMedium
                                                                )
                                                )
                                )
        ) {
                val configuration = LocalConfiguration.current
                val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

                // Button Logic
                val onButtonClick: () -> Unit = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (isLocked) {
                                showStatusOverlay = true
                        } else {
                                if (KavachPreferences.isBlockingEnabled(context)) {
                                        checkPermissionsAndShowDialog()
                                } else {
                                        showBlockingRequirementDialog = true
                                }
                        }
                }

                if (isLandscape) {
                        // Landscape Layout
                        Row(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                verticalAlignment = Alignment.CenterVertically, // Center vertically
                                horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                                // Left Side: Status Info
                                Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.weight(1f)
                                ) {
                                        if (!isLocked) {
                                                Text(
                                                        text = "Kavach is Ready",
                                                        color = Color.White.copy(alpha = 0.6f),
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(16.dp))
                                        }

                                        if (isLocked) {
                                                Text(
                                                        text = "Kavach Activated",
                                                        color = KavachGreen,
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                        text =
                                                                "Settings are locked until timer ends",
                                                        color = Color.White.copy(alpha = 0.5f),
                                                        fontSize = 14.sp,
                                                        textAlign = TextAlign.Center
                                                )
                                        } else {
                                                Text(
                                                        text = "Tap to Activate Kavach",
                                                        color = Color.White.copy(alpha = 0.5f),
                                                        fontSize = 14.sp
                                                )
                                        }
                                }

                                // Right Side: Button
                                Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                        ) {
                                                if (isLocked) {
                                                        FlipClockTimer(
                                                                durationMillis =
                                                                        if (isLocked)
                                                                                currentTime -
                                                                                        streakStartTime
                                                                        else 0L
                                                        )
                                                        Spacer(modifier = Modifier.height(32.dp))
                                                }

                                                BigPowerButton(
                                                        isLocked = isLocked,
                                                        streakStartTime =
                                                                streakStartTime, // Keep passing for
                                                        // now if needed or
                                                        // remove from
                                                        // signature later
                                                        currentTime = currentTime,
                                                        onClick = onButtonClick
                                                )
                                        }
                                }
                        }
                } else {
                        // Portrait Layout
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxSize().padding(24.dp)
                        ) {
                                Spacer(modifier = Modifier.height(32.dp))

                                if (!isLocked) {
                                        Text(
                                                text = "Kavach is Ready",
                                                color = Color.White.copy(alpha = 0.6f),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium
                                        )
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                if (isLocked) {
                                        FlipClockTimer(
                                                durationMillis =
                                                        if (isLocked) currentTime - streakStartTime
                                                        else 0L
                                        )
                                        Spacer(modifier = Modifier.height(32.dp))
                                }

                                BigPowerButton(
                                        isLocked = isLocked,
                                        streakStartTime = streakStartTime,
                                        currentTime = currentTime,
                                        onClick = onButtonClick
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                if (isLocked) {
                                        Text(
                                                text = "Kavach Activated",
                                                color = KavachGreen,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                                text = "Settings are locked until timer ends",
                                                color = Color.White.copy(alpha = 0.5f),
                                                fontSize = 14.sp
                                        )
                                } else {
                                        Text(
                                                text = "Tap to Activate Kavach",
                                                color = Color.White.copy(alpha = 0.5f),
                                                fontSize = 14.sp
                                        )
                                }

                                Spacer(modifier = Modifier.height(32.dp))
                        }
                }

                // Overlays
                if (showPermissionDialog) {
                        PermissionRequirementDialog(onDismiss = { showPermissionDialog = false })
                }

                if (showBlockingRequirementDialog) {
                        BlockingRequirementDialog(
                                onDismiss = { showBlockingRequirementDialog = false },
                                onGoToSettings = {
                                        // User needs to go to settings tab to enable it
                                        // Since we are on Home Screen, we just dismiss and maybe
                                        // show a toast
                                        // or ideally, we could navigate if we had the controller
                                        // here.
                                        // For now, simple dismissal and toast or just simple
                                        // dismissal.
                                        showBlockingRequirementDialog = false
                                }
                        )
                }

                if (showLockDialog) {
                        LockDurationDialog(
                                onDismiss = { showLockDialog = false },
                                onDurationSelected = { durationMs ->
                                        val now = System.currentTimeMillis()
                                        // If extending, add to existing end time, else add to now
                                        val newEndTime =
                                                if (isLocked) lockEndTime + durationMs
                                                else now + durationMs

                                        KavachPreferences.setLockEndTime(context, newEndTime)
                                        // Reset streak only if starting fresh
                                        if (!isLocked) {
                                                KavachPreferences.setStreakStartTime(context, now)
                                        }
                                        showLockDialog = false
                                },
                                isExtending = isLocked,
                                currentLockEndTime = lockEndTime
                        )
                }

                if (showStatusOverlay) {
                        LockStatusOverlay(
                                lockEndTime = lockEndTime,
                                currentTime = currentTime,
                                onDismiss = { showStatusOverlay = false },
                                onExtend = {
                                        showStatusOverlay = false
                                        showLockDialog = true
                                }
                        )
                }
        }
}

@Composable
fun LockStatusOverlay(
        lockEndTime: Long,
        currentTime: Long,
        onDismiss: () -> Unit,
        onExtend: () -> Unit
) {
        // Only show countdown if time is valid
        val timeLeft = (lockEndTime - currentTime).coerceAtLeast(0)
        val days = TimeUnit.MILLISECONDS.toDays(timeLeft)
        val hours = TimeUnit.MILLISECONDS.toHours(timeLeft) % 24
        val minutes = TimeUnit.MILLISECONDS.toMinutes(timeLeft) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(timeLeft) % 60

        AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = Color(0xFF16213e),
                icon = {
                        Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color(0xFFef4444),
                                modifier = Modifier.size(48.dp)
                        )
                },
                title = {
                        Text("Kavach Activated", color = Color.White, textAlign = TextAlign.Center)
                },
                text = {
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                        ) {
                                Text(
                                        text = "You cannot change settings until the timer ends.",
                                        color = Color.White.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center,
                                        fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                // Countdown
                                FlipClockTimer(
                                        durationMillis = timeLeft,
                                        modifier =
                                                Modifier.wrapContentWidth(unbounded = true)
                                                        .scale(
                                                                0.8f
                                                        ) // Scale it down a bit for the dialog
                                )
                        }
                },
                confirmButton = {
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                                TextButton(
                                        onClick = onExtend,
                                        colors =
                                                ButtonDefaults.textButtonColors(
                                                        contentColor = Color(0xFF8e2de2)
                                                )
                                ) { Text("Extend Time") }

                                TextButton(
                                        onClick = onDismiss,
                                        colors =
                                                ButtonDefaults.textButtonColors(
                                                        contentColor = Color.White
                                                )
                                ) { Text("Close") }
                        }
                }
        )
}

@Composable
fun PermissionRequirementDialog(onDismiss: () -> Unit) {
        val context = LocalContext.current
        // Determine which permissions are missing
        val isAccessibilityEnabled = PermissionUtils.isAccessibilityServiceEnabled(context)
        val isDeviceAdminEnabled = PermissionUtils.isDeviceAdminActive(context)
        val isBatteryOptimizationDisabled = PermissionUtils.isBatteryOptimizationIgnored(context)

        // Strict Order: Device Admin & Battery Optimization -> Accessibility Service
        val arePrerequisitesMet = isDeviceAdminEnabled && isBatteryOptimizationDisabled

        AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = Color(0xFF16213e),
                icon = { Icon(Icons.Default.Warning, null, tint = Color(0xFFf59e0b)) },
                title = { Text("Permissions Required", color = Color.White) },
                text = {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                Text(
                                        "To use Kavach, please grant the following permissions:",
                                        color = Color.White.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                if (!arePrerequisitesMet) {
                                        // Step 1: Initial Setup
                                        if (!isDeviceAdminEnabled) {
                                                Text(
                                                        "• Device Admin (Prevent Uninstall)",
                                                        color = Color(0xFFef4444)
                                                )
                                        }
                                        if (!isBatteryOptimizationDisabled) {
                                                Text(
                                                        "• Ignore Battery Optimization (Keep Running)",
                                                        color = Color(0xFFef4444)
                                                )
                                        }
                                } else if (!isAccessibilityEnabled) {
                                        // Step 2: Final Activation
                                        Text(
                                                "• Accessibility Service (Detect Power Menu)",
                                                color = Color(0xFFef4444)
                                        )
                                }
                        }
                },
                confirmButton = {
                        Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                // Specific Buttons based on flow
                                if (!arePrerequisitesMet) {
                                        if (!isDeviceAdminEnabled) {
                                                Button(
                                                        onClick = {
                                                                val componentName =
                                                                        android.content
                                                                                .ComponentName(
                                                                                        context,
                                                                                        com.example
                                                                                                        .kavach
                                                                                                        .admin
                                                                                                        .KavachDeviceAdminReceiver::class
                                                                                                .java
                                                                                )
                                                                val intent =
                                                                        android.content.Intent(
                                                                                        android.app
                                                                                                .admin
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
                                                                                                "Kavach needs device admin access to protect your device."
                                                                                        )
                                                                                }
                                                                context.startActivity(intent)
                                                                onDismiss()
                                                        },
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .padding(bottom = 8.dp),
                                                        colors =
                                                                ButtonDefaults.buttonColors(
                                                                        containerColor =
                                                                                Color(0xFF8e2de2)
                                                                )
                                                ) {
                                                        Text(
                                                                "Enable Device Admin",
                                                                color = Color.White
                                                        )
                                                }
                                        }

                                        if (!isBatteryOptimizationDisabled) {
                                                Button(
                                                        onClick = {
                                                                val intent =
                                                                        android.content.Intent(
                                                                                        android.provider
                                                                                                .Settings
                                                                                                .ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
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
                                                                onDismiss()
                                                        },
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .padding(bottom = 8.dp),
                                                        colors =
                                                                ButtonDefaults.buttonColors(
                                                                        containerColor =
                                                                                Color(0xFF8e2de2)
                                                                )
                                                ) {
                                                        Text(
                                                                "Ignore Battery Optimization",
                                                                color = Color.White
                                                        )
                                                }
                                        }
                                } else if (!isAccessibilityEnabled) {
                                        Button(
                                                onClick = {
                                                        val intent =
                                                                android.content.Intent(
                                                                        android.provider.Settings
                                                                                .ACTION_ACCESSIBILITY_SETTINGS
                                                                )
                                                        context.startActivity(intent)
                                                        onDismiss()
                                                },
                                                modifier =
                                                        Modifier.fillMaxWidth()
                                                                .padding(bottom = 8.dp),
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor = Color(0xFF8e2de2)
                                                        )
                                        ) { Text("Enable Accessibility", color = Color.White) }
                                }

                                TextButton(
                                        onClick = onDismiss,
                                        modifier = Modifier.fillMaxWidth()
                                ) { Text("Close", color = Color.White.copy(alpha = 0.6f)) }
                        }
                }
        )
}

@Composable
fun BlockingRequirementDialog(onDismiss: () -> Unit, onGoToSettings: () -> Unit) {
        val haptic = LocalHapticFeedback.current
        AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = Color(0xFF16213e),
                icon = {
                        Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFfbbf24),
                                modifier = Modifier.size(48.dp)
                        )
                },
                title = {
                        Text(
                                "Protection Required",
                                color = Color.White,
                                textAlign = TextAlign.Center
                        )
                },
                text = {
                        Text(
                                "You must enable 'Block Phone Reboot' in Settings before activating Kavach.",
                                color = Color.White.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                        )
                },
                confirmButton = {
                        Button(
                                onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onDismiss()
                                },
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF8e2de2)
                                        ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                        ) { Text("I Understand", color = Color.White) }
                }
        )
}
