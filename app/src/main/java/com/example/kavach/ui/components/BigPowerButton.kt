package com.example.kavach.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.ui.theme.KavachGreen
import com.example.kavach.util.StreakState
import kotlin.math.abs

@Composable
fun BigPowerButton(
        isLocked: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        streakState: StreakState? = null,
        onFlipStateChanged: ((isFlipped: Boolean) -> Unit)? = null
) {
        val haptic = LocalHapticFeedback.current

        // Animation constants
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")

        // Pulsing effect for the "Active" state or "Ready" state
        val pulseAlpha by
                infiniteTransition.animateFloat(
                        initialValue = 0.6f,
                        targetValue = 1f,
                        animationSpec =
                                infiniteRepeatable(
                                        animation = tween(2000, easing = FastOutSlowInEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "pulseAlpha"
                )

        // Scale effect on press
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by
                animateFloatAsState(
                        targetValue = if (isPressed) 0.95f else 1f,
                        label = "buttonScale"
                )

        // Smoothly animate the progress
        val animatedProgress by
                animateFloatAsState(
                        targetValue = streakState?.progress ?: 0f,
                        animationSpec = tween(durationMillis = 500, easing = LinearOutSlowInEasing),
                        label = "progressAnimation"
                )

        // Flip state - only applicable when locked
        var isFlipped by remember { mutableStateOf(false) }

        // Reset flip state when blocker is deactivated
        LaunchedEffect(isLocked) {
                if (!isLocked) {
                        isFlipped = false
                        onFlipStateChanged?.invoke(false)
                }
        }

        // Flip animation with spring
        val flipRotation by
                animateFloatAsState(
                        targetValue = if (isFlipped) 180f else 0f,
                        animationSpec =
                                spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                ),
                        label = "flipRotation"
                )

        // Determine which flip axis to use (horizontal by default)
        var flipAxisY by remember { mutableStateOf(true) } // true = Y axis (horizontal flip)

        // Colors based on state
        val primaryColor = if (isLocked) KavachGreen else Color(0xFF4FC3F7) // Light Blue for OFF

        val glowColor =
                if (isLocked) KavachGreen.copy(alpha = 0.5f)
                else Color(0xFF4FC3F7).copy(alpha = 0.3f)

        // Gesture threshold for flip
        val flipThreshold = 50f

        Box(
                contentAlignment = Alignment.Center,
                modifier =
                        modifier.scale(scale)
                                .size(260.dp) // Slightly larger container for glow
                                .then(
                                        if (isLocked) {
                                                Modifier.pointerInput(Unit) {
                                                        var dragAccumulator = Offset.Zero
                                                        var gestureConsumed = false

                                                        detectDragGestures(
                                                                onDragStart = {
                                                                        dragAccumulator =
                                                                                Offset.Zero
                                                                        gestureConsumed = false
                                                                        // Optional: Reset flip axis
                                                                        // default if needed
                                                                        // flipAxisY = true
                                                                },
                                                                onDragEnd = {},
                                                                onDragCancel = {},
                                                                onDrag = { change, dragAmount ->
                                                                        change.consume()
                                                                        if (!gestureConsumed) {
                                                                                dragAccumulator +=
                                                                                        dragAmount
                                                                                val absX =
                                                                                        abs(
                                                                                                dragAccumulator
                                                                                                        .x
                                                                                        )
                                                                                val absY =
                                                                                        abs(
                                                                                                dragAccumulator
                                                                                                        .y
                                                                                        )

                                                                                if (absX >
                                                                                                flipThreshold ||
                                                                                                absY >
                                                                                                        flipThreshold
                                                                                ) {
                                                                                        flipAxisY =
                                                                                                absX >=
                                                                                                        absY
                                                                                        isFlipped =
                                                                                                !isFlipped
                                                                                        onFlipStateChanged
                                                                                                ?.invoke(
                                                                                                        isFlipped
                                                                                                )
                                                                                        haptic.performHapticFeedback(
                                                                                                HapticFeedbackType
                                                                                                        .LongPress
                                                                                        )
                                                                                        gestureConsumed =
                                                                                                true
                                                                                }
                                                                        }
                                                                }
                                                        )
                                                }
                                        } else Modifier
                                )
        ) {
                // 1. Outer Glow / Pulse Ring
                Box(
                        modifier =
                                Modifier.size(260.dp)
                                        .scale(if (isLocked) pulseAlpha else 1f)
                                        .clip(CircleShape)
                                        .background(
                                                brush =
                                                        Brush.radialGradient(
                                                                colors =
                                                                        listOf(
                                                                                glowColor.copy(
                                                                                        alpha =
                                                                                                if (isLocked
                                                                                                )
                                                                                                        0.3f
                                                                                                else
                                                                                                        0.1f
                                                                                ),
                                                                                Color.Transparent
                                                                        )
                                                        )
                                        )
                )

                // Ring rotation on press
                val ringRotation by
                        animateFloatAsState(
                                targetValue = if (isPressed) 15f else 0f,
                                animationSpec = spring(stiffness = Spring.StiffnessLow),
                                label = "ringRotation"
                        )

                // 2. Main Button with 3D Flip
                Box(
                        modifier =
                                Modifier.size(220.dp)
                                        .graphicsLayer {
                                                // Apply 3D rotation for flip effect
                                                if (flipAxisY) {
                                                        rotationY = flipRotation
                                                } else {
                                                        rotationX = flipRotation
                                                }

                                                // Add slight rotation on z-axis when pressed
                                                rotationZ = ringRotation

                                                cameraDistance = 12f * density
                                        }
                                        .shadow(
                                                elevation = 20.dp,
                                                shape = CircleShape,
                                                spotColor = primaryColor
                                        )
                                        .clip(CircleShape)
                                        .background(
                                                brush =
                                                        Brush.linearGradient(
                                                                colors =
                                                                        listOf(
                                                                                Color(0xFF2E3244),
                                                                                Color(0xFF151722)
                                                                        ),
                                                                start = Offset(0f, 0f),
                                                                end =
                                                                        Offset(
                                                                                0f,
                                                                                Float.POSITIVE_INFINITY
                                                                        )
                                                        )
                                        )
                                        .border(
                                                width = 4.dp,
                                                brush =
                                                        Brush.linearGradient(
                                                                colors =
                                                                        listOf(
                                                                                Color.White.copy(
                                                                                        alpha = 0.1f
                                                                                ),
                                                                                Color.Black.copy(
                                                                                        alpha = 0.3f
                                                                                )
                                                                        )
                                                        ),
                                                shape = CircleShape
                                        )
                                        .clickable(
                                                interactionSource = interactionSource,
                                                indication = null,
                                                onClick = onClick
                                        ),
                        contentAlignment = Alignment.Center
                ) {
                        // 3. Inner Progress Indicator / Ring
                        // Apply counter-scale to keep arc direction consistent when flipped
                        val showBackSide = flipRotation > 90f
                        Canvas(
                                modifier =
                                        Modifier.size(200.dp).graphicsLayer {
                                                // Counter the mirror effect when flipped
                                                if (showBackSide) {
                                                        if (flipAxisY) {
                                                                scaleX = -1f
                                                        } else {
                                                                scaleY = -1f
                                                        }
                                                }
                                        }
                        ) {
                                drawCircle(
                                        color = Color.Black.copy(alpha = 0.5f),
                                        radius = size.minDimension / 2
                                )

                                // Draw full circle background track for progress (only on streak
                                // side)
                                if (isLocked && showBackSide) {
                                        drawCircle(
                                                color = primaryColor.copy(alpha = 0.2f),
                                                radius = size.minDimension / 2,
                                                style = Stroke(width = 4.dp.toPx())
                                        )
                                }

                                // Progress Arc - only visible when showing streak info (back side)
                                if (isLocked && showBackSide) {
                                        // Active State: Solid Color, Animated Progress
                                        drawArc(
                                                color = primaryColor,
                                                startAngle = -90f,
                                                sweepAngle =
                                                        (animatedProgress * 360f).coerceAtLeast(
                                                                0.1f
                                                        ),
                                                useCenter = false,
                                                style =
                                                        Stroke(
                                                                width = 4.dp.toPx(),
                                                                cap = StrokeCap.Round
                                                        )
                                        )
                                } else if (!isLocked) {
                                        // Inactive State: Gradient Fade Spinner (Visual 'Ready'
                                        // state)
                                        drawArc(
                                                brush =
                                                        Brush.sweepGradient(
                                                                colors =
                                                                        listOf(
                                                                                primaryColor.copy(
                                                                                        alpha = 0f
                                                                                ),
                                                                                primaryColor.copy(
                                                                                        alpha = 0.5f
                                                                                ),
                                                                                primaryColor
                                                                        )
                                                        ),
                                                startAngle = -90f,
                                                sweepAngle = 270f,
                                                useCenter = false,
                                                style =
                                                        Stroke(
                                                                width = 4.dp.toPx(),
                                                                cap = StrokeCap.Round
                                                        )
                                        )
                                }
                        }

                        // 4. Content - conditionally show front or back based on flip state
                        // Content needs to be counter-rotated when flipped to appear correctly
                        Box(
                                modifier =
                                        Modifier.graphicsLayer {
                                                        // Counter-rotate content when flipped
                                                        if (flipAxisY) {
                                                                rotationY =
                                                                        if (flipRotation > 90f) 180f
                                                                        else 0f
                                                        } else {
                                                                rotationX =
                                                                        if (flipRotation > 90f) 180f
                                                                        else 0f
                                                        }
                                                }
                                                .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.Center
                        ) {
                                if (isLocked) {
                                        // Determine which side to show based on rotation

                                        AnimatedContent(
                                                targetState = showBackSide,
                                                transitionSpec = {
                                                        fadeIn(
                                                                animationSpec = tween(150)
                                                        ) togetherWith
                                                                fadeOut(animationSpec = tween(150))
                                                },
                                                label = "flipContent"
                                        ) { showBack ->
                                                if (showBack) {
                                                        // BACK SIDE: Streak info with time
                                                        // remaining
                                                        StreakInfoContent(streakState = streakState)
                                                } else {
                                                        // FRONT SIDE: Secured with lock icon
                                                        SecuredContent()
                                                }
                                        }
                                } else {
                                        // Inactive state - Activate button
                                        Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                        ) {
                                                Icon(
                                                        imageVector = Icons.Filled.Security,
                                                        contentDescription = "Start",
                                                        tint = primaryColor,
                                                        modifier =
                                                                Modifier.size(56.dp)
                                                                        .scale(pulseAlpha)
                                                )
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Text(
                                                        text = "SECURE NOW",
                                                        style =
                                                                MaterialTheme.typography.titleMedium
                                                                        .copy(
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .Bold,
                                                                                letterSpacing =
                                                                                        2.sp,
                                                                                color =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.9f
                                                                                                )
                                                                        )
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                        text = "Start focus session",
                                                        style =
                                                                MaterialTheme.typography.labelSmall
                                                                        .copy(
                                                                                color =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.5f
                                                                                                )
                                                                        )
                                                )
                                        }
                                }
                        }
                }
        }
}

@Composable
private fun SecuredContent() {
        Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
        ) {
                Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Secured",
                        tint = KavachGreen,
                        modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                        text = "SECURED",
                        style =
                                MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp,
                                        color = KavachGreen
                                )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                        text = "Swipe to see your next target",
                        style =
                                MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.5f)
                                ),
                        textAlign = TextAlign.Center
                )
        }
}

@Composable
private fun StreakInfoContent(streakState: StreakState?) {
        // Show next target for first 5 seconds, then only time remaining
        // Also show when milestone changes
        var showNextTarget by remember { mutableStateOf(true) }

        // Update trigger to include nextMilestoneLabel changes
        LaunchedEffect(streakState?.nextMilestoneLabel) {
                showNextTarget = true
                kotlinx.coroutines.delay(5000)
                showNextTarget = false
        }

        Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
        ) {
                Text(
                        text = "STREAK",
                        style =
                                MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                )
                )
                Spacer(modifier = Modifier.height(8.dp))

                AnimatedContent(
                        targetState = showNextTarget && streakState?.nextMilestoneLabel != null,
                        transitionSpec = {
                                (scaleIn() + fadeIn()).togetherWith(scaleOut() + fadeOut())
                        },
                        label = "textTransition"
                ) { show ->
                        if (show) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        // Show next target for first 5 seconds
                                        Text(
                                                text = "Next Target",
                                                style =
                                                        MaterialTheme.typography.labelSmall.copy(
                                                                color =
                                                                        Color.White.copy(
                                                                                alpha = 0.5f
                                                                        )
                                                        ),
                                                textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text = streakState?.nextMilestoneLabelFull
                                                                ?: streakState?.nextMilestoneLabel
                                                                        ?: "",
                                                style =
                                                        MaterialTheme.typography.headlineMedium
                                                                .copy(
                                                                        fontWeight =
                                                                                FontWeight.Bold,
                                                                        color = KavachGreen
                                                                ),
                                                textAlign = TextAlign.Center
                                        )
                                }
                        } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        // Show time remaining (with seconds and full units)
                                        val timeRemaining =
                                                streakState?.let {
                                                        val parts = mutableListOf<String>()
                                                        val nextMilestoneSeconds =
                                                                it.nextMilestoneLabel?.let { label
                                                                        ->
                                                                        when {
                                                                                label.endsWith(
                                                                                        "m"
                                                                                ) ->
                                                                                        label.dropLast(
                                                                                                        1
                                                                                                )
                                                                                                .toLongOrNull()
                                                                                                ?.times(
                                                                                                        60
                                                                                                )
                                                                                label.endsWith(
                                                                                        "h"
                                                                                ) ->
                                                                                        label.dropLast(
                                                                                                        1
                                                                                                )
                                                                                                .toLongOrNull()
                                                                                                ?.times(
                                                                                                        3600
                                                                                                )
                                                                                label.endsWith(
                                                                                        "d"
                                                                                ) ->
                                                                                        label.dropLast(
                                                                                                        1
                                                                                                )
                                                                                                .toLongOrNull()
                                                                                                ?.times(
                                                                                                        86400
                                                                                                )
                                                                                else -> null
                                                                        }
                                                                }

                                                        if (nextMilestoneSeconds != null) {
                                                                val remainingSeconds =
                                                                        nextMilestoneSeconds -
                                                                                it.elapsedSeconds
                                                                if (remainingSeconds > 0) {
                                                                        val days =
                                                                                remainingSeconds /
                                                                                        86400
                                                                        val hours =
                                                                                (remainingSeconds %
                                                                                        86400) /
                                                                                        3600
                                                                        val minutes =
                                                                                (remainingSeconds %
                                                                                        3600) / 60
                                                                        val seconds =
                                                                                remainingSeconds %
                                                                                        60

                                                                        if (days > 0)
                                                                                parts.add(
                                                                                        "$days ${if (days == 1L) "Day" else "Days"}"
                                                                                )
                                                                        if (hours > 0)
                                                                                parts.add(
                                                                                        "$hours ${if (hours == 1L) "Hr" else "Hrs"}"
                                                                                )
                                                                        if (minutes > 0)
                                                                                parts.add(
                                                                                        "$minutes ${if (minutes == 1L) "Min" else "Mins"}"
                                                                                )
                                                                        if (seconds > 0 ||
                                                                                        parts.isEmpty()
                                                                        )
                                                                                parts.add(
                                                                                        "$seconds ${if (seconds == 1L) "Sec" else "Secs"}"
                                                                                )
                                                                }
                                                        }
                                                        if (parts.isNotEmpty())
                                                                parts.take(2).joinToString(" ")
                                                        else null
                                                }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                                text = timeRemaining ?: "0m",
                                                style =
                                                        MaterialTheme.typography.titleLarge.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                color = KavachGreen
                                                        ),
                                                textAlign = TextAlign.Center
                                        )

                                        // Added "remaining" text below timer
                                        Text(
                                                text = "remaining",
                                                style =
                                                        MaterialTheme.typography.labelSmall.copy(
                                                                color =
                                                                        Color.White.copy(
                                                                                alpha = 0.5f
                                                                        )
                                                        ),
                                                textAlign = TextAlign.Center
                                        )
                                }
                        }
                }
        }
}
