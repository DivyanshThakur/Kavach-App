package com.example.kavach.ui.screens

import android.Manifest
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.kavach.ui.components.BigPowerButton
import com.example.kavach.ui.components.ConfettiOverlay
import com.example.kavach.ui.components.DelayLockDialog
import com.example.kavach.ui.components.DelayUnlockWaitingDialog
import com.example.kavach.ui.components.FlipClockTimer
import com.example.kavach.ui.components.LockDurationDialog
import com.example.kavach.ui.components.LockTypeOption
import com.example.kavach.ui.components.LockTypeSelectionDialog
import com.example.kavach.ui.components.RandomTextLockConfigDialog
import com.example.kavach.ui.components.RandomTextUnlockDialog
import com.example.kavach.ui.components.shared.KavachDialog
import com.example.kavach.ui.components.shared.KavachIconBox
import com.example.kavach.ui.components.shared.KavachPrimaryButton
import com.example.kavach.ui.components.shared.KavachSecondaryButton
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachBlueMedium
import com.example.kavach.ui.theme.KavachError
import com.example.kavach.ui.theme.KavachGreen
import com.example.kavach.ui.theme.KavachPurple
import com.example.kavach.ui.theme.KavachWarning
import com.example.kavach.util.KavachPreferences
import com.example.kavach.util.KavachRepository
import com.example.kavach.util.PermissionUtils
import com.example.kavach.util.StreakUtils
import kotlinx.coroutines.delay

@Composable
fun HomeScreen() {
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current
        val lifecycleOwner = LocalLifecycleOwner.current
        val currentTime by
                produceState(initialValue = System.currentTimeMillis()) {
                        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                                while (true) {
                                        delay(
                                                100
                                        ) // Smooth update frequency (10fps for UI progress)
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
                                                        KavachPreferences.clearLockState(
                                                                context,
                                                                forceDisable = true
                                                        )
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

        // Streak State
        val streakState =
                remember(streakStartTime, currentTime) {
                        StreakUtils.getStreakState(streakStartTime)
                }

        // Stats
        val bestStreak by KavachRepository.bestFocusStreak.collectAsState()
        val totalSessions by KavachRepository.totalSessions.collectAsState()

        // Dialogs
        var showLockDialog by remember { mutableStateOf(false) }
        var showStatusOverlay by remember { mutableStateOf(false) }
        var showPermissionDialog by remember { mutableStateOf(false) }
        var showCelebrationDialog by remember { mutableStateOf(false) }

        // Milestone Celebration Logic
        LaunchedEffect(streakState.currentMilestoneIndex) {
                if (isLocked && streakState.currentMilestoneIndex >= 0) {
                        val lastCelebrated =
                                KavachPreferences.getLastCelebratedMilestoneIndex(context)
                        if (streakState.currentMilestoneIndex > lastCelebrated) {
                                showCelebrationDialog = true
                                KavachPreferences.setLastCelebratedMilestoneIndex(
                                        context,
                                        streakState.currentMilestoneIndex
                                )
                        }
                }
        }

        // Lock Type Selection Dialogs
        var showLockTypeSelection by remember { mutableStateOf(false) }
        var showDelayConfigDialog by remember { mutableStateOf(false) }
        var showRandomTextConfigDialog by remember { mutableStateOf(false) }

        // Unlock Dialogs
        var showDelayUnlockDialog by remember { mutableStateOf(false) }
        var showRandomTextUnlockDialog by remember { mutableStateOf(false) }
        var showNoneUnlockConfirmDialog by remember { mutableStateOf(false) }

        // Flip state for BigPowerButton
        var isButtonFlipped by remember { mutableStateOf(false) }

        // Check for Timer Expiry and handle Auto-Disable logic
        LaunchedEffect(currentTime) {
                val currentType = KavachPreferences.getLockType(context)
                val currentEndTime = KavachPreferences.getLockEndTime(context)

                // If we are in TIMER mode and the time has expired, seamless transition to NONE
                // Use >= to ensure we trigger as soon as it hits 0 or passes it
                if (currentType == "TIMER" && currentEndTime > 0 && currentTime >= currentEndTime) {
                        KavachRepository.endFocusSession()
                        KavachPreferences.clearLockState(context, forceDisable = false)
                }
        }

        // Auto-dismiss Timer Status Overlay if lock type changes (e.g. Timer -> None)
        LaunchedEffect(lockType) {
                if (lockType != "TIMER" && showStatusOverlay) {
                        showStatusOverlay = false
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
                                                        // No explicit exit animation to avoid
                                                        // jumpiness during replace
                                                        ) {
                                                        Column(
                                                                horizontalAlignment =
                                                                        Alignment.CenterHorizontally
                                                        ) {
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
                                                        onClick = onButtonClick,
                                                        streakState = streakState,
                                                        onFlipStateChanged = { flipped ->
                                                                isButtonFlipped = flipped
                                                        }
                                                )

                                                AnimatedVisibility(
                                                        visible = !isLocked,
                                                        enter = fadeIn() + expandVertically(),
                                                        exit = fadeOut() + shrinkVertically()
                                                ) {
                                                        Text(
                                                                text =
                                                                        "No apps are blocked until you start.",
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .labelSmall.copy(
                                                                                color =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.3f
                                                                                                ),
                                                                                fontSize = 11.sp
                                                                        ),
                                                                modifier =
                                                                        Modifier.padding(
                                                                                top = 16.dp
                                                                        ),
                                                                textAlign = TextAlign.Center
                                                        )
                                                }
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
                                                        text = "Protection Off",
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
                                        // Container with fixed height to prevent layout shift
                                        Box(
                                                modifier = Modifier.height(100.dp),
                                                contentAlignment = Alignment.Center
                                        ) {
                                                AnimatedContent(
                                                        targetState = isButtonFlipped,
                                                        transitionSpec = {
                                                                (fadeIn(
                                                                                animationSpec =
                                                                                        spring(
                                                                                                stiffness =
                                                                                                        Spring.StiffnessLow
                                                                                        )
                                                                        ) +
                                                                                scaleIn(
                                                                                        initialScale =
                                                                                                0.9f,
                                                                                        animationSpec =
                                                                                                spring(
                                                                                                        stiffness =
                                                                                                                Spring.StiffnessLow
                                                                                                )
                                                                                ))
                                                                        .togetherWith(
                                                                                fadeOut(
                                                                                        animationSpec =
                                                                                                spring(
                                                                                                        stiffness =
                                                                                                                Spring.StiffnessLow
                                                                                                )
                                                                                ) +
                                                                                        scaleOut(
                                                                                                targetScale =
                                                                                                        0.9f,
                                                                                                animationSpec =
                                                                                                        spring(
                                                                                                                stiffness =
                                                                                                                        Spring.StiffnessLow
                                                                                                        )
                                                                                        )
                                                                        )
                                                        },
                                                        label = "flipClockStatsSwap"
                                                ) { flipped ->
                                                        if (!flipped) {
                                                                // Show FlipClock when button shows
                                                                // "Secured" (not flipped)
                                                                Column(
                                                                        horizontalAlignment =
                                                                                Alignment
                                                                                        .CenterHorizontally
                                                                ) {
                                                                        Text(
                                                                                text =
                                                                                        "PROTECTED FOR",
                                                                                color =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.5f
                                                                                                ),
                                                                                fontSize = 12.sp,
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .SemiBold,
                                                                                letterSpacing = 2.sp
                                                                        )
                                                                        Spacer(
                                                                                modifier =
                                                                                        Modifier.height(
                                                                                                8.dp
                                                                                        )
                                                                        )
                                                                        FlipClockTimer(
                                                                                durationMillis =
                                                                                        if (isLocked
                                                                                        )
                                                                                                currentTime -
                                                                                                        streakStartTime
                                                                                        else 0L
                                                                        )

                                                                        // One-time helper text
                                                                        var showHelper by remember {
                                                                                mutableStateOf(
                                                                                        false
                                                                                )
                                                                        }
                                                                        LaunchedEffect(isLocked) {
                                                                                if (isLocked) {
                                                                                        val count =
                                                                                                KavachPreferences
                                                                                                        .getTimerHelperShownCount(
                                                                                                                context
                                                                                                        )
                                                                                        if (count <
                                                                                                        3
                                                                                        ) {
                                                                                                showHelper =
                                                                                                        true
                                                                                                delay(
                                                                                                        5000
                                                                                                ) // Show for 5 seconds
                                                                                                showHelper =
                                                                                                        false
                                                                                                KavachPreferences
                                                                                                        .incrementTimerHelperShownCount(
                                                                                                                context
                                                                                                        )
                                                                                        }
                                                                                }
                                                                        }

                                                                        AnimatedVisibility(
                                                                                visible =
                                                                                        showHelper,
                                                                                enter =
                                                                                        fadeIn() +
                                                                                                expandVertically(),
                                                                                exit =
                                                                                        fadeOut() +
                                                                                                shrinkVertically()
                                                                        ) {
                                                                                Text(
                                                                                        text =
                                                                                                "This timer counts up while the blocker is active.",
                                                                                        color =
                                                                                                Color.White
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.3f
                                                                                                        ),
                                                                                        fontSize =
                                                                                                10.sp,
                                                                                        textAlign =
                                                                                                TextAlign
                                                                                                        .Center,
                                                                                        modifier =
                                                                                                Modifier.padding(
                                                                                                        top =
                                                                                                                12.dp
                                                                                                )
                                                                                )
                                                                        }
                                                                }
                                                        } else {
                                                                // Show Stats when button shows
                                                                // streak info (flipped)
                                                                Row(
                                                                        modifier =
                                                                                Modifier.fillMaxWidth(),
                                                                        horizontalArrangement =
                                                                                Arrangement
                                                                                        .SpaceEvenly
                                                                ) {
                                                                        Column(
                                                                                horizontalAlignment =
                                                                                        Alignment
                                                                                                .CenterHorizontally
                                                                        ) {
                                                                                Text(
                                                                                        text =
                                                                                                buildAnnotatedString {
                                                                                                        val formatted =
                                                                                                                StreakUtils
                                                                                                                        .formatDurationFull(
                                                                                                                                bestStreak /
                                                                                                                                        1000
                                                                                                                        )
                                                                                                                        .uppercase()
                                                                                                        val parts =
                                                                                                                formatted
                                                                                                                        .split(
                                                                                                                                " "
                                                                                                                        )
                                                                                                        if (parts.isNotEmpty()
                                                                                                        ) {
                                                                                                                append(
                                                                                                                        parts[
                                                                                                                                0]
                                                                                                                )
                                                                                                                if (parts.size >
                                                                                                                                1
                                                                                                                ) {
                                                                                                                        append(
                                                                                                                                " "
                                                                                                                        )
                                                                                                                        withStyle(
                                                                                                                                SpanStyle(
                                                                                                                                        fontSize =
                                                                                                                                                14.sp
                                                                                                                                )
                                                                                                                        ) {
                                                                                                                                append(
                                                                                                                                        parts.drop(
                                                                                                                                                        1
                                                                                                                                                )
                                                                                                                                                .joinToString(
                                                                                                                                                        " "
                                                                                                                                                )
                                                                                                                                )
                                                                                                                        }
                                                                                                                }
                                                                                                        } else {
                                                                                                                append(
                                                                                                                        formatted
                                                                                                                )
                                                                                                        }
                                                                                                },
                                                                                        style =
                                                                                                MaterialTheme
                                                                                                        .typography
                                                                                                        .titleLarge
                                                                                                        .copy(
                                                                                                                fontWeight =
                                                                                                                        FontWeight
                                                                                                                                .Bold,
                                                                                                                color =
                                                                                                                        Color.White
                                                                                                        )
                                                                                )
                                                                                Text(
                                                                                        text =
                                                                                                "BEST STREAK",
                                                                                        style =
                                                                                                MaterialTheme
                                                                                                        .typography
                                                                                                        .labelSmall
                                                                                                        .copy(
                                                                                                                color =
                                                                                                                        Color.White
                                                                                                                                .copy(
                                                                                                                                        alpha =
                                                                                                                                                0.5f
                                                                                                                                ),
                                                                                                                fontWeight =
                                                                                                                        FontWeight
                                                                                                                                .SemiBold,
                                                                                                                letterSpacing =
                                                                                                                        1.sp
                                                                                                        )
                                                                                )
                                                                        }

                                                                        Column(
                                                                                horizontalAlignment =
                                                                                        Alignment
                                                                                                .CenterHorizontally
                                                                        ) {
                                                                                Text(
                                                                                        text =
                                                                                                buildAnnotatedString {
                                                                                                        val formatted =
                                                                                                                StreakUtils
                                                                                                                        .formatOrdinal(
                                                                                                                                totalSessions
                                                                                                                        )
                                                                                                        val number =
                                                                                                                formatted
                                                                                                                        .takeWhile {
                                                                                                                                it.isDigit()
                                                                                                                        }
                                                                                                        val suffix =
                                                                                                                formatted
                                                                                                                        .dropWhile {
                                                                                                                                it.isDigit()
                                                                                                                        }
                                                                                                        append(
                                                                                                                number
                                                                                                        )
                                                                                                        withStyle(
                                                                                                                SpanStyle(
                                                                                                                        fontSize =
                                                                                                                                14.sp
                                                                                                                )
                                                                                                        ) {
                                                                                                                append(
                                                                                                                        suffix
                                                                                                                )
                                                                                                        }
                                                                                                },
                                                                                        style =
                                                                                                MaterialTheme
                                                                                                        .typography
                                                                                                        .titleLarge
                                                                                                        .copy(
                                                                                                                fontWeight =
                                                                                                                        FontWeight
                                                                                                                                .Bold,
                                                                                                                color =
                                                                                                                        Color.White
                                                                                                        )
                                                                                )
                                                                                Text(
                                                                                        text =
                                                                                                "ATTEMPTS",
                                                                                        style =
                                                                                                MaterialTheme
                                                                                                        .typography
                                                                                                        .labelSmall
                                                                                                        .copy(
                                                                                                                color =
                                                                                                                        Color.White
                                                                                                                                .copy(
                                                                                                                                        alpha =
                                                                                                                                                0.5f
                                                                                                                                ),
                                                                                                                fontWeight =
                                                                                                                        FontWeight
                                                                                                                                .SemiBold,
                                                                                                                letterSpacing =
                                                                                                                        1.sp
                                                                                                        )
                                                                                )
                                                                        }
                                                                }
                                                        }
                                                }
                                        }
                                        Spacer(modifier = Modifier.height(32.dp))
                                }

                                BigPowerButton(
                                        isLocked = isLocked,
                                        onClick = onButtonClick,
                                        streakState = streakState,
                                        onFlipStateChanged = { flipped ->
                                                isButtonFlipped = flipped
                                        }
                                )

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
                                                        KavachPreferences.setLockConfiguration(
                                                                context,
                                                                "NONE",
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
                                                                // Start tracking focus session
                                                                KavachRepository.startFocusSession()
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

                                        KavachPreferences.setLockConfiguration(
                                                context,
                                                "TIMER",
                                                newEndTime
                                        )
                                        // Reset streak only if starting fresh
                                        if (!isLocked) {
                                                KavachPreferences.setStreakStartTime(context, now)
                                                // Start tracking focus session
                                                KavachRepository.startFocusSession()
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
                                        KavachPreferences.setLockConfiguration(
                                                context,
                                                "DELAY",
                                                Long.MAX_VALUE
                                        )
                                        KavachPreferences.setDelayDuration(context, delayMs)
                                        KavachPreferences.setDelayUnlockRequestTime(context, 0L)
                                        if (!isLocked) {
                                                KavachPreferences.setStreakStartTime(context, now)
                                                // Start tracking focus session
                                                KavachRepository.startFocusSession()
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
                                        KavachPreferences.setLockConfiguration(
                                                context,
                                                "RANDOM_TEXT",
                                                Long.MAX_VALUE
                                        )
                                        KavachPreferences.setRandomTextLength(context, textLength)
                                        if (!isLocked) {
                                                KavachPreferences.setStreakStartTime(context, now)
                                                // Start tracking focus session
                                                KavachRepository.startFocusSession()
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
                                        // End focus session before clearing lock
                                        KavachRepository.endFocusSession()
                                        KavachPreferences.clearLockState(
                                                context,
                                                forceDisable = true
                                        )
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
                                                // End focus session before clearing lock
                                                KavachRepository.endFocusSession()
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
                                        // End focus session before clearing lock
                                        KavachRepository.endFocusSession()
                                        KavachPreferences.clearLockState(context)
                                        showRandomTextUnlockDialog = false
                                }
                        )
                }

                // Milestone Celebration (Confetti Overlay)
                // Auto-dismiss after 4 seconds
                LaunchedEffect(showCelebrationDialog) {
                        if (showCelebrationDialog) {
                                delay(4000)
                                showCelebrationDialog = false
                        }
                }

                if (showCelebrationDialog && streakState.currentMilestoneIndex >= 0) {
                        ConfettiOverlay()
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

        KavachDialog(onDismissRequest = onDismiss) {
                // Icon
                Box(
                        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                        contentAlignment = Alignment.Center
                ) {
                        KavachIconBox(
                                icon = Icons.Default.Lock,
                                tint = KavachError,
                                containerColor = KavachError.copy(alpha = 0.1f),
                                boxSize = 64.dp,
                                iconSize = 32.dp,
                                shape = CircleShape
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
                        KavachPrimaryButton(text = "Extend Time", onClick = onExtend)

                        Spacer(modifier = Modifier.height(12.dp))

                        KavachSecondaryButton(text = "Close", onClick = onDismiss)
                }
        }
}

@Composable
fun NoneUnlockConfirmDialog(onDismiss: () -> Unit, onConfirm: () -> Unit, onAddLock: () -> Unit) {
        val haptic = LocalHapticFeedback.current
        var showConfirmation by remember { mutableStateOf(false) }

        KavachDialog(onDismissRequest = onDismiss) {
                if (!showConfirmation) {
                        // State 1: Main Dialog
                        Box(
                                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                                contentAlignment = Alignment.Center
                        ) {
                                KavachIconBox(
                                        icon = Icons.Default.Lock,
                                        tint = KavachPurple,
                                        containerColor = KavachPurple.copy(alpha = 0.2f),
                                        boxSize = 64.dp,
                                        iconSize = 32.dp,
                                        shape = CircleShape
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                                "Blocker Active",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                                text =
                                        "This session has no lock.\nWithout a lock, it can be turned off instantly.",
                                color = Color.White.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                KavachPrimaryButton(
                                        text = "Add Lock",
                                        onClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                onAddLock()
                                        }
                                )

                                KavachSecondaryButton(
                                        text = "End Session",
                                        onClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                showConfirmation = true
                                        }
                                )
                        }
                } else {
                        // State 2: Confirmation
                        Box(
                                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                                contentAlignment = Alignment.Center
                        ) {
                                KavachIconBox(
                                        icon = Icons.Default.Warning,
                                        tint = KavachWarning,
                                        containerColor = KavachWarning.copy(alpha = 0.2f),
                                        boxSize = 64.dp,
                                        iconSize = 32.dp,
                                        shape = CircleShape
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                                "End Session?",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                                text = "End this blocker session without any protection?",
                                color = Color.White.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                KavachPrimaryButton(
                                        text = "Add Lock Instead",
                                        onClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                onAddLock()
                                        }
                                )

                                OutlinedButton(
                                        onClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                onConfirm()
                                        },
                                        modifier = Modifier.fillMaxWidth().height(50.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, KavachError.copy(alpha = 0.5f)),
                                        colors =
                                                ButtonDefaults.outlinedButtonColors(
                                                        contentColor = KavachError
                                                )
                                ) {
                                        Text(
                                                "Yes, End Session",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold
                                        )
                                }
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

        KavachDialog(onDismissRequest = onDismiss) {
                Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        // Icon
                        Box(
                                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                                contentAlignment = Alignment.Center
                        ) {
                                KavachIconBox(
                                        icon = Icons.Default.Warning,
                                        tint = KavachWarning,
                                        containerColor = KavachWarning.copy(alpha = 0.1f),
                                        boxSize = 64.dp,
                                        iconSize = 32.dp,
                                        shape = CircleShape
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
                                                KavachPrimaryButton(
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
                                                KavachPrimaryButton(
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
                                                KavachPrimaryButton(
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
                                        KavachPrimaryButton(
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

                                KavachSecondaryButton(text = "Close", onClick = onDismiss)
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
                        tint = if (isMissing) KavachError else KavachGreen,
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
