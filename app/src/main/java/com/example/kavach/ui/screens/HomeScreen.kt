package com.example.kavach.ui.screens

import android.Manifest
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.kavach.ui.components.BigPowerButton
import com.example.kavach.ui.components.DelayLockDialog
import com.example.kavach.ui.components.DelayUnlockWaitingDialog
import com.example.kavach.ui.components.FlipClockTimer
import com.example.kavach.ui.components.LockDurationDialog
import com.example.kavach.ui.components.LockTypeOption
import com.example.kavach.ui.components.LockTypeSelectionDialog
import com.example.kavach.ui.components.RandomTextLockConfigDialog
import com.example.kavach.ui.components.RandomTextUnlockDialog
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachBlueMedium
import com.example.kavach.ui.theme.KavachGreen
import com.example.kavach.ui.theme.KavachPurple
import com.example.kavach.util.KavachPreferences
import com.example.kavach.util.PermissionUtils
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(externalTriggerExtendDialog: Boolean = false, onExtendDialogShown: () -> Unit = {}) {
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current
        val lifecycleOwner = LocalLifecycleOwner.current
        val currentTime by
                produceState(initialValue = System.currentTimeMillis()) {
                        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                                while (true) {
                                        delay(1000)
                                        value = System.currentTimeMillis()

                                        // Permission Sync: Reset lock if permissions are lost
                                        if (KavachPreferences.isLocked(context)) {
                                                val hasAccessibility =
                                                        PermissionUtils
                                                                .isAccessibilityServiceEnabled(
                                                                        context
                                                                )
                                                val hasAdmin =
                                                        PermissionUtils.isDeviceAdminActive(context)

                                                if (!hasAccessibility || !hasAdmin) {
                                                        KavachPreferences.setLockEndTime(context, 0)
                                                }
                                        }
                                }
                        }
                }

        // State
        val isLocked =
                remember(currentTime) { KavachPreferences.isBlockerEffectivelyActive(context) }
        val lockEndTime = KavachPreferences.getLockEndTime(context)
        val streakStartTime = KavachPreferences.getStreakStartTime(context)
        val lockType = remember(currentTime) { KavachPreferences.getLockType(context) }

        // Dialogs
        var showLockDialog by remember { mutableStateOf(false) }
        var showStatusOverlay by remember { mutableStateOf(false) }
        var showPermissionDialog by remember { mutableStateOf(false) }

        // Lock Type Selection Dialogs
        var showLockTypeSelection by remember { mutableStateOf(false) }
        var showDelayConfigDialog by remember { mutableStateOf(false) }
        var showRandomTextConfigDialog by remember { mutableStateOf(false) }

        // Unlock Dialogs
        var showDelayUnlockDialog by remember { mutableStateOf(false) }
        var showRandomTextUnlockDialog by remember { mutableStateOf(false) }
        var showNoneUnlockConfirmDialog by remember { mutableStateOf(false) }

        // Handle external trigger from notification
        LaunchedEffect(externalTriggerExtendDialog) {
                if (externalTriggerExtendDialog && isLocked) {
                        showLockDialog = true
                        onExtendDialogShown()
                }
        }

        // Check permissions and show lock type selection
        fun checkPermissionsAndShowLockTypeDialog() {
                val hasAccessibility = PermissionUtils.isAccessibilityServiceEnabled(context)
                val hasAdmin = PermissionUtils.isDeviceAdminActive(context)

                if (hasAccessibility && hasAdmin) {
                        showLockTypeSelection = true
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
                                // Show unlock dialog based on lock type
                                when (lockType) {
                                        "NONE" -> showNoneUnlockConfirmDialog = true
                                        "TIMER" -> showStatusOverlay = true
                                        "DELAY" -> showDelayUnlockDialog = true
                                        "RANDOM_TEXT" -> showRandomTextUnlockDialog = true
                                        else -> showStatusOverlay = true
                                }
                        } else {
                                checkPermissionsAndShowLockTypeDialog()
                        }
                }

                if (isLandscape) {
                        // Landscape Layout
                        Row(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .padding(24.dp)
                                                .animateContentSize(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                ),
                                verticalAlignment = Alignment.CenterVertically, // Center vertically
                                horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                                // Left Side: Status Info
                                Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.weight(1f)
                                ) {
                                        AnimatedVisibility(
                                                visible = isLocked,
                                                enter = fadeIn() + expandVertically(),
                                                exit = fadeOut() + shrinkVertically()
                                        ) {
                                                Column(
                                                        horizontalAlignment =
                                                                Alignment.CenterHorizontally
                                                ) {
                                                        Surface(
                                                                color =
                                                                        KavachGreen.copy(
                                                                                alpha = 0.2f
                                                                        ),
                                                                shape = MaterialTheme.shapes.medium,
                                                                modifier =
                                                                        Modifier.padding(
                                                                                bottom = 16.dp
                                                                        )
                                                        ) {
                                                                Row(
                                                                        verticalAlignment =
                                                                                Alignment
                                                                                        .CenterVertically,
                                                                        modifier =
                                                                                Modifier.padding(
                                                                                        horizontal =
                                                                                                12.dp,
                                                                                        vertical =
                                                                                                6.dp
                                                                                )
                                                                ) {
                                                                        Icon(
                                                                                Icons.Default.Lock,
                                                                                contentDescription =
                                                                                        null,
                                                                                tint = KavachGreen,
                                                                                modifier =
                                                                                        Modifier.size(
                                                                                                16.dp
                                                                                        )
                                                                        )
                                                                        Spacer(
                                                                                modifier =
                                                                                        Modifier.width(
                                                                                                8.dp
                                                                                        )
                                                                        )
                                                                        Text(
                                                                                text =
                                                                                        "System Secured",
                                                                                color = KavachGreen,
                                                                                fontSize = 14.sp,
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .SemiBold
                                                                        )
                                                                }
                                                        }

                                                        Text(
                                                                text =
                                                                        "Strict Mode Active • Settings Locked",
                                                                color =
                                                                        Color.White.copy(
                                                                                alpha = 0.5f
                                                                        ),
                                                                fontSize = 14.sp,
                                                                textAlign = TextAlign.Center
                                                        )
                                                }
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
                                                AnimatedVisibility(
                                                        visible = isLocked,
                                                        enter = fadeIn() + expandVertically(),
                                                        exit = fadeOut() + shrinkVertically()
                                                ) {
                                                        Column(
                                                                horizontalAlignment =
                                                                        Alignment.CenterHorizontally
                                                        ) {
                                                                Text(
                                                                        text = "Time Protected",
                                                                        color =
                                                                                Color.White.copy(
                                                                                        alpha = 0.7f
                                                                                ),
                                                                        fontSize = 14.sp,
                                                                        fontWeight =
                                                                                FontWeight.Medium
                                                                )
                                                                Spacer(
                                                                        modifier =
                                                                                Modifier.height(
                                                                                        8.dp
                                                                                )
                                                                )
                                                                FlipClockTimer(
                                                                        durationMillis =
                                                                                if (isLocked)
                                                                                        currentTime -
                                                                                                streakStartTime
                                                                                else 0L
                                                                )
                                                                Spacer(
                                                                        modifier =
                                                                                Modifier.height(
                                                                                        32.dp
                                                                                )
                                                                )
                                                        }
                                                }

                                                BigPowerButton(
                                                        isLocked = isLocked,
                                                        onClick = onButtonClick
                                                )
                                        }
                                }
                        }
                } else {
                        // Portrait Layout
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier =
                                        Modifier.fillMaxSize()
                                                .padding(24.dp)
                                                .animateContentSize(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                )
                        ) {
                                Spacer(modifier = Modifier.height(32.dp))

                                // Status Chip Placement
                                AnimatedVisibility(
                                        visible = isLocked,
                                        enter =
                                                fadeIn(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                ) +
                                                        expandVertically(
                                                                animationSpec =
                                                                        spring(
                                                                                stiffness =
                                                                                        Spring.StiffnessLow
                                                                        )
                                                        ),
                                        exit =
                                                fadeOut(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                ) +
                                                        shrinkVertically(
                                                                animationSpec =
                                                                        spring(
                                                                                stiffness =
                                                                                        Spring.StiffnessLow
                                                                        )
                                                        )
                                ) {
                                        Surface(
                                                color = KavachGreen.copy(alpha = 0.2f),
                                                shape = MaterialTheme.shapes.extraLarge,
                                        ) {
                                                Row(
                                                        verticalAlignment =
                                                                Alignment.CenterVertically,
                                                        modifier =
                                                                Modifier.padding(
                                                                        horizontal = 16.dp,
                                                                        vertical = 8.dp
                                                                )
                                                ) {
                                                        Icon(
                                                                Icons.Default.Lock,
                                                                contentDescription = null,
                                                                tint = KavachGreen,
                                                                modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                                text = "System Secured",
                                                                color = KavachGreen,
                                                                fontSize = 14.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                letterSpacing = 1.sp
                                                        )
                                                }
                                        }
                                }

                                AnimatedVisibility(
                                        visible = !isLocked,
                                        enter =
                                                fadeIn(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                ) +
                                                        expandVertically(
                                                                animationSpec =
                                                                        spring(
                                                                                stiffness =
                                                                                        Spring.StiffnessLow
                                                                        )
                                                        ),
                                        exit =
                                                fadeOut(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                ) +
                                                        shrinkVertically(
                                                                animationSpec =
                                                                        spring(
                                                                                stiffness =
                                                                                        Spring.StiffnessLow
                                                                        )
                                                        )
                                ) {
                                        Surface(
                                                color = Color.White.copy(alpha = 0.05f),
                                                shape = MaterialTheme.shapes.extraLarge,
                                        ) {
                                                Text(
                                                        text = "Kavach Ready",
                                                        color = Color.White.copy(alpha = 0.4f),
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        modifier =
                                                                Modifier.padding(
                                                                        horizontal = 16.dp,
                                                                        vertical = 8.dp
                                                                )
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                AnimatedVisibility(
                                        visible = isLocked,
                                        enter =
                                                fadeIn(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                ) +
                                                        expandVertically(
                                                                animationSpec =
                                                                        spring(
                                                                                stiffness =
                                                                                        Spring.StiffnessLow
                                                                        )
                                                        ),
                                        exit =
                                                fadeOut(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                ) +
                                                        shrinkVertically(
                                                                animationSpec =
                                                                        spring(
                                                                                stiffness =
                                                                                        Spring.StiffnessLow
                                                                        )
                                                        )
                                ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                        text = "Time Protected",
                                                        color = Color.White.copy(alpha = 0.7f),
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                FlipClockTimer(
                                                        durationMillis =
                                                                if (isLocked)
                                                                        currentTime -
                                                                                streakStartTime
                                                                else 0L
                                                )
                                                Spacer(modifier = Modifier.height(32.dp))
                                        }
                                }

                                BigPowerButton(isLocked = isLocked, onClick = onButtonClick)

                                Spacer(modifier = Modifier.weight(1f))

                                AnimatedVisibility(
                                        visible = isLocked,
                                        enter =
                                                fadeIn(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                ) +
                                                        expandVertically(
                                                                animationSpec =
                                                                        spring(
                                                                                stiffness =
                                                                                        Spring.StiffnessLow
                                                                        )
                                                        ),
                                        exit =
                                                fadeOut(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                ) +
                                                        shrinkVertically(
                                                                animationSpec =
                                                                        spring(
                                                                                stiffness =
                                                                                        Spring.StiffnessLow
                                                                        )
                                                        )
                                ) {
                                        Text(
                                                text = "Strict Mode Active • Settings Locked",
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

                // Lock Type Selection Dialog
                if (showLockTypeSelection) {
                        LockTypeSelectionDialog(
                                onDismiss = { showLockTypeSelection = false },
                                onLockTypeSelected = { option ->
                                        showLockTypeSelection = false
                                        when (option) {
                                                LockTypeOption.NONE -> {
                                                        // Activate immediately with no lock
                                                        val now = System.currentTimeMillis()
                                                        KavachPreferences.setLockType(
                                                                context,
                                                                "NONE"
                                                        )
                                                        KavachPreferences.setLockEndTime(
                                                                context,
                                                                Long.MAX_VALUE
                                                        )
                                                        // Only set streak if not already locked
                                                        // (should normally be the case for NONE
                                                        // selection)
                                                        if (!isLocked) {
                                                                KavachPreferences
                                                                        .setStreakStartTime(
                                                                                context,
                                                                                now
                                                                        )
                                                        }
                                                }
                                                LockTypeOption.TIMER -> {
                                                        showLockDialog = true
                                                }
                                                LockTypeOption.DELAY -> {
                                                        showDelayConfigDialog = true
                                                }
                                                LockTypeOption.RANDOM_TEXT -> {
                                                        showRandomTextConfigDialog = true
                                                }
                                        }
                                },
                                showNoLockOption = !isLocked
                        )
                }

                // Timer Lock Dialog (Duration selection)
                if (showLockDialog) {
                        LockDurationDialog(
                                onDismiss = { showLockDialog = false },
                                onDurationSelected = { durationMs ->
                                        val now = System.currentTimeMillis()
                                        // If extending, add to existing end time, else add to now
                                        val newEndTime =
                                                if (isLocked && lockType == "TIMER")
                                                        lockEndTime + durationMs
                                                else now + durationMs

                                        KavachPreferences.setLockType(context, "TIMER")
                                        KavachPreferences.setLockEndTime(context, newEndTime)
                                        // Reset streak only if starting fresh
                                        if (!isLocked) {
                                                KavachPreferences.setStreakStartTime(context, now)
                                        }
                                        showLockDialog = false
                                },
                                isExtending = isLocked && lockType == "TIMER",
                                currentLockEndTime = lockEndTime
                        )
                }

                // Delay Lock Config Dialog
                if (showDelayConfigDialog) {
                        DelayLockDialog(
                                onDismiss = { showDelayConfigDialog = false },
                                onConfirm = { delayMs ->
                                        val now = System.currentTimeMillis()
                                        KavachPreferences.setLockType(context, "DELAY")
                                        KavachPreferences.setDelayDuration(context, delayMs)
                                        KavachPreferences.setDelayUnlockRequestTime(context, 0L)
                                        KavachPreferences.setLockEndTime(context, Long.MAX_VALUE)
                                        if (!isLocked) {
                                                KavachPreferences.setStreakStartTime(context, now)
                                        }
                                        showDelayConfigDialog = false
                                },
                                initialDelayMs = KavachPreferences.getDelayDuration(context)
                        )
                }

                // Random Text Lock Config Dialog
                if (showRandomTextConfigDialog) {
                        RandomTextLockConfigDialog(
                                onDismiss = { showRandomTextConfigDialog = false },
                                onConfirm = { textLength ->
                                        val now = System.currentTimeMillis()
                                        KavachPreferences.setLockType(context, "RANDOM_TEXT")
                                        KavachPreferences.setRandomTextLength(context, textLength)
                                        KavachPreferences.setLockEndTime(context, Long.MAX_VALUE)
                                        if (!isLocked) {
                                                KavachPreferences.setStreakStartTime(context, now)
                                        }
                                        showRandomTextConfigDialog = false
                                },
                                initialLength = KavachPreferences.getRandomTextLength(context)
                        )
                }

                // Timer Lock Status Overlay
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

                // None Lock - Confirm Unlock Dialog
                if (showNoneUnlockConfirmDialog) {
                        NoneUnlockConfirmDialog(
                                onDismiss = { showNoneUnlockConfirmDialog = false },
                                onConfirm = {
                                        KavachPreferences.clearLockState(context)
                                        showNoneUnlockConfirmDialog = false
                                },
                                onAddLock = {
                                        showNoneUnlockConfirmDialog = false
                                        showLockTypeSelection = true
                                }
                        )
                }

                // Delay Unlock Dialog
                if (showDelayUnlockDialog) {
                        val requestTime = KavachPreferences.getDelayUnlockRequestTime(context)
                        val delayDuration = KavachPreferences.getDelayDuration(context)
                        val isWaiting = requestTime > 0
                        val remainingTime =
                                if (isWaiting) {
                                        KavachPreferences.getDelayRemainingTime(context)
                                } else {
                                        delayDuration
                                }

                        DelayUnlockWaitingDialog(
                                remainingTimeMs = remainingTime,
                                isWaiting = isWaiting,
                                onStartWaiting = {
                                        KavachPreferences.setDelayUnlockRequestTime(
                                                context,
                                                System.currentTimeMillis()
                                        )
                                },
                                onCancelUnlock = {
                                        // Reset the unlock request time to cancel the countdown
                                        KavachPreferences.setDelayUnlockRequestTime(context, 0L)
                                        showDelayUnlockDialog = false
                                },
                                onDismiss = { showDelayUnlockDialog = false },
                                onUnlock = {
                                        if (KavachPreferences.isDelayUnlockReady(context)) {
                                                KavachPreferences.clearLockState(context)
                                                showDelayUnlockDialog = false
                                        }
                                }
                        )
                }

                // Random Text Unlock Dialog
                if (showRandomTextUnlockDialog) {
                        val textLength = KavachPreferences.getRandomTextLength(context)
                        RandomTextUnlockDialog(
                                textLength = textLength,
                                onDismiss = { showRandomTextUnlockDialog = false },
                                onUnlock = {
                                        KavachPreferences.clearLockState(context)
                                        showRandomTextUnlockDialog = false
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

        Dialog(onDismissRequest = onDismiss) {
                Column(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                                Brush.verticalGradient(
                                                        colors =
                                                                listOf(
                                                                        Color(0xFF1a1a2e),
                                                                        Color(0xFF16213e)
                                                                )
                                                )
                                        )
                                        .border(
                                                BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                                RoundedCornerShape(24.dp)
                                        )
                                        .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        // Icon
                        Box(
                                modifier =
                                        Modifier.size(64.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFef4444).copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                        ) {
                                Icon(
                                        Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFFef4444),
                                        modifier = Modifier.size(32.dp)
                                )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                                "Kavach Activated",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                                text = "You cannot change settings until the timer ends.",
                                color = Color.White.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Countdown
                        FlipClockTimer(durationMillis = timeLeft, modifier = Modifier.scale(0.9f))

                        Spacer(modifier = Modifier.height(32.dp))

                        // Actions
                        Column(modifier = Modifier.fillMaxWidth()) {
                                KavachActionButton(text = "Extend Time", onClick = onExtend)

                                Spacer(modifier = Modifier.height(12.dp))

                                TextButton(
                                        onClick = onDismiss,
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                ) {
                                        Text(
                                                "Close",
                                                color = Color.White.copy(alpha = 0.5f),
                                                fontSize = 16.sp
                                        )
                                }
                        }
                }
        }
}

@Composable
fun NoneUnlockConfirmDialog(onDismiss: () -> Unit, onConfirm: () -> Unit, onAddLock: () -> Unit) {
        val haptic = LocalHapticFeedback.current

        Dialog(onDismissRequest = onDismiss) {
                Column(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                                Brush.verticalGradient(
                                                        colors =
                                                                listOf(
                                                                        Color(0xFF1a1a2e),
                                                                        Color(0xFF16213e)
                                                                )
                                                )
                                        )
                                        .border(
                                                BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                                RoundedCornerShape(24.dp)
                                        )
                                        .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = KavachPurple,
                                modifier = Modifier.size(48.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                                "Blocker Active",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                                text =
                                        "You currently have no lock set. You can add a lock for better protection or turn off the blocker.",
                                color = Color.White.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Row for main actions (50-50 split)
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                                // Turn Off Button (Secondary/Destructive style but outlined to
                                // de-emphasize vs Add Lock)
                                OutlinedButton(
                                        onClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                onConfirm()
                                        },
                                        modifier = Modifier.weight(1f).height(50.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        border =
                                                BorderStroke(
                                                        1.dp,
                                                        Color(0xFFef4444).copy(alpha = 0.5f)
                                                ),
                                        colors =
                                                ButtonDefaults.outlinedButtonColors(
                                                        contentColor = Color(0xFFef4444)
                                                )
                                ) {
                                        Text(
                                                "Turn Off",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                        )
                                }

                                // Add Lock Button (Primary)
                                Button(
                                        onClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                onAddLock()
                                        },
                                        modifier = Modifier.weight(1f).height(50.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = KavachPurple,
                                                        contentColor = Color.White
                                                )
                                ) {
                                        Text(
                                                "Add Lock",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                        "Cancel",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 16.sp
                                )
                        }
                }
        }
}

@Composable
fun PermissionRequirementDialog(onDismiss: () -> Unit) {
        val context = LocalContext.current

        // Auto-refresh permission status to detect when user grants them
        var refreshTrigger by remember { mutableIntStateOf(0) }

        val lifecycleOwner = LocalLifecycleOwner.current
        LaunchedEffect(Unit) {
                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        refreshTrigger++ // Immediate check on resume
                        while (true) {
                                delay(500) // Check every 500ms
                                refreshTrigger++
                        }
                }
        }

        // Determine which permissions are missing
        val isAccessibilityEnabled =
                remember(refreshTrigger) { PermissionUtils.isAccessibilityServiceEnabled(context) }
        val isDeviceAdminEnabled =
                remember(refreshTrigger) { PermissionUtils.isDeviceAdminActive(context) }
        val isBatteryOptimizationDisabled =
                remember(refreshTrigger) { PermissionUtils.isBatteryOptimizationIgnored(context) }
        val isNotificationPermissionGranted =
                remember(refreshTrigger) {
                        PermissionUtils.isNotificationPermissionGranted(context)
                }

        // Auto-dismiss when all permissions are granted
        LaunchedEffect(
                isAccessibilityEnabled,
                isDeviceAdminEnabled,
                isBatteryOptimizationDisabled,
                isNotificationPermissionGranted
        ) {
                if (isAccessibilityEnabled &&
                                isDeviceAdminEnabled &&
                                isBatteryOptimizationDisabled &&
                                isNotificationPermissionGranted
                ) {
                        onDismiss()
                }
        }

        // Strict Order: Device Admin & Battery Optimization & Notification -> Accessibility Service
        val arePrerequisitesMet =
                isDeviceAdminEnabled &&
                        isBatteryOptimizationDisabled &&
                        isNotificationPermissionGranted

        // Notification permission launcher (Android 13+)
        val notificationPermissionLauncher =
                rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                        if (isGranted) {
                                // Permission granted, dialog will auto-refresh and detect it
                        }
                }

        Dialog(onDismissRequest = onDismiss) {
                Column(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                                Brush.verticalGradient(
                                                        colors =
                                                                listOf(
                                                                        Color(0xFF1a1a2e),
                                                                        Color(0xFF16213e)
                                                                )
                                                )
                                        )
                                        .border(
                                                BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                                RoundedCornerShape(24.dp)
                                        )
                                        .padding(24.dp)
                                        .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        // Icon
                        Box(
                                modifier =
                                        Modifier.size(64.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFf59e0b).copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                        ) {
                                Icon(
                                        Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFf59e0b),
                                        modifier = Modifier.size(32.dp)
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                                text = "Permissions Required",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                                text = "To use Kavach, please grant the following permissions:",
                                color = Color.White.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Column(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .background(
                                                        Color.White.copy(alpha = 0.05f),
                                                        RoundedCornerShape(12.dp)
                                                )
                                                .padding(16.dp)
                        ) {
                                if (!arePrerequisitesMet) {
                                        // Step 1: Initial Setup
                                        if (!isDeviceAdminEnabled) {
                                                PermissionItem(
                                                        text = "Device Admin",
                                                        subText = "Prevents uninstall attempts",
                                                        isMissing = true
                                                )
                                        }
                                        if (!isDeviceAdminEnabled && !isBatteryOptimizationDisabled
                                        ) {
                                                Spacer(modifier = Modifier.height(12.dp))
                                        }
                                        if (!isBatteryOptimizationDisabled) {
                                                PermissionItem(
                                                        text = "Ignore Battery Optimization",
                                                        subText = "Keeps app running in background",
                                                        isMissing = true
                                                )
                                        }
                                        if (!isNotificationPermissionGranted &&
                                                        Build.VERSION.SDK_INT >=
                                                                Build.VERSION_CODES.TIRAMISU
                                        ) {
                                                Spacer(modifier = Modifier.height(12.dp))
                                                PermissionItem(
                                                        text = "Notification Permission",
                                                        subText = "Required for timer alerts",
                                                        isMissing = true
                                                )
                                        }
                                } else if (!isAccessibilityEnabled) {
                                        // Step 2: Final Activation
                                        PermissionItem(
                                                text = "Accessibility Service",
                                                subText =
                                                        "Required to lock apps and detect power menu",
                                                isMissing = true
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Actions
                        Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                if (!arePrerequisitesMet) {
                                        if (!isDeviceAdminEnabled) {
                                                KavachActionButton(
                                                        text = "Enable Device Admin",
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
                                                        }
                                                )
                                                Spacer(modifier = Modifier.height(12.dp))
                                        }

                                        if (!isBatteryOptimizationDisabled) {
                                                KavachActionButton(
                                                        text = "Ignore Battery Optimization",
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
                                                        }
                                                )
                                                Spacer(modifier = Modifier.height(12.dp))
                                        }

                                        if (!isNotificationPermissionGranted &&
                                                        Build.VERSION.SDK_INT >=
                                                                Build.VERSION_CODES.TIRAMISU
                                        ) {
                                                KavachActionButton(
                                                        text = "Allow Notifications",
                                                        onClick = {
                                                                notificationPermissionLauncher
                                                                        .launch(
                                                                                Manifest.permission
                                                                                        .POST_NOTIFICATIONS
                                                                        )
                                                        }
                                                )
                                                Spacer(modifier = Modifier.height(12.dp))
                                        }
                                } else if (!isAccessibilityEnabled) {
                                        KavachActionButton(
                                                text = "Enable Accessibility",
                                                onClick = {
                                                        val intent =
                                                                android.content.Intent(
                                                                        android.provider.Settings
                                                                                .ACTION_ACCESSIBILITY_SETTINGS
                                                                )
                                                        context.startActivity(intent)
                                                        // Don't dismiss - dialog will auto-dismiss
                                                        // when permission is granted
                                                }
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                }

                                TextButton(
                                        onClick = onDismiss,
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                ) {
                                        Text(
                                                "Close",
                                                color = Color.White.copy(alpha = 0.5f),
                                                fontSize = 16.sp
                                        )
                                }
                        }
                }
        }
}

@Composable
fun PermissionItem(text: String, subText: String, isMissing: Boolean) {
        Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                        if (isMissing) Icons.Default.Warning else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isMissing) Color(0xFFef4444) else KavachGreen,
                        modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                        Text(
                                text,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                        )
                        Text(subText, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                }
        }
}

@Composable
fun KavachActionButton(text: String, onClick: () -> Unit) {
        Button(
                onClick = { onClick() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors =
                        ButtonDefaults.buttonColors(
                                containerColor = KavachPurple,
                                contentColor = Color.White
                        ),
                elevation =
                        ButtonDefaults.buttonElevation(
                                defaultElevation = 8.dp,
                                pressedElevation = 2.dp
                        )
        ) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
}
