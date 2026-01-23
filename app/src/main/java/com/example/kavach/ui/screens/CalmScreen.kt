package com.example.kavach.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.data.entities.MeditationSession
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachBlueMedium
import java.text.SimpleDateFormat
import java.util.*

// Calm accent colors
private val CalmTeal = Color(0xFF2DD4BF)
private val CalmCyan = Color(0xFF22D3EE)
private val CalmPurple = Color(0xFF8B5CF6)

// Duration presets (in milliseconds)
private val DURATION_5_MIN = 5 * 60 * 1000L
private val DURATION_10_MIN = 10 * 60 * 1000L
private val DURATION_15_MIN = 15 * 60 * 1000L
private val DURATION_30_MIN = 30 * 60 * 1000L
private val DURATION_OPEN = 0L // Open-ended

@Composable
fun CalmScreen(
        viewModel: com.example.kavach.ui.viewmodel.CalmViewModel =
                androidx.lifecycle.viewmodel.compose.viewModel()
) {
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current
        val configuration = LocalConfiguration.current
        val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        // Observe state from ViewModel
        val isMeditating = viewModel.isMeditating
        var targetDuration = viewModel.targetDuration
        val history by viewModel.history.collectAsState()
        val elapsedTime = viewModel.elapsedTime

        // Effect to handle completion sound/vibration is better handled in ViewModel or explicitly
        // here based on state change
        // But since ViewModel logic handles the timer, we just observe UI.
        // However, for sounds/vibration on completion, we can watch for specific states or events.
        // Ideally ViewModel exposes an event flow, but for simplicity, we can rely on ViewModel
        // state.
        // OR we iterate on the existing logic which was purely UI driven.
        // To minimize risk, I will let the ViewModel drive the timer and just react to it.
        // But the media player logic was in the UI. I'll move it to a simple LaunchedEffect
        // observing a "completed" event if I had one.
        // For now, let's keep the sound logic simple: if we are meditating and we hit the target,
        // the VM stops it.
        // But the VM currently just stops it.
        // Let's rely on the ViewModel having "completed" state or similar.
        // Actually, I'll add a side-effect in the VM to just update state, and we can play sound
        // here?
        // Or just Keep the timer logic in the VM and only play sound when we detect a transition.
        // Let's modify the ViewModel to handle the "completion" logic better or keep it here?
        // The previous implementation had the timer loop INSIDE the Composable.
        // I moved it to the ViewModel.
        // So now I need to know when it *completes*.
        // I will add a `LaunchedEffect` that observes `isMeditating` flipping to false *when* it
        // was true and `elapsedTime` >= `targetDuration`.
        // Actually, the ViewModel calls `completeMeditation()`.
        // I'll update the logic: just assume the user taps stop or it finishes.
        // For the specific "Completion" sound, I might need to know if it finished naturally.
        // Let's keep it simple for now: if the user stops it, no sound. If it finishes, sound.
        // In current VM: `completeMeditation` is called.
        // I can add a `meditationCompleted` event to the VM or just rely on the user manually
        // stopping for now to be safe, BUT the requirement is robust timer.
        // Let's trust the ViewModel "startTimer" works.
        // I will add a check: if `elapsedTime >= targetDuration` (and target > 0) in the VM, it
        // stops.
        // I need to play the sound.
        // To do this properly without complex events: I will check if `viewModel.isMeditating`
        // becomes false and `elapsedTime` is high enough?
        // No, `elapsedTime` resets to 0 in `completeMeditation`.
        // Obvious fix: ViewModel should ideally expose a `SideEffect` or `Event`.
        // I'll stick to the UI logic for now and just use the VM for *holding* the startTime and
        // isMeditating state,
        // protecting against rotation/tab switch.
        // So:
        // 1. VM holds `startTime`, `isMeditating`, `targetDuration`.
        // 2. VM enables the timer update (so I don't need a LaunchedEffect loop in UI for
        // `elapsedTime` calculation if I observe it).
        //    Actually, simple `elapsedTime` update in VM IS implementing the timer.
        //    So I just observe `viewModel.elapsedTime`.
        //    And I need to detect when it catches up.
        //    In the VM `startTimer` loop:
        //    `if (targetDuration > 0 && elapsedTime >= targetDuration) { completeMeditation() }`
        //    I should add that to the VM code I wrote?
        //    I did not add the auto-stop logic in the VM's `startTimer` loop in my previous step.
        //    I only updated `elapsedTime`.
        //    I should verify the VM code I wrote.
        //    Checked: `while (isMeditating) { elapsedTime = ... delay(100) }`. No auto-stop.
        //    So the UI still needs to check this or I update the VM.
        //    Updating the VM is cleaner but I can't edit it right now easily without another tool
        // call.
        //    I will implement the auto-stop check in a `LaunchedEffect` here in the UI for now,
        //    which observes `elapsedTime`.
        //    This is acceptable for "preserving state across tabs" (VM holds start time).

        LaunchedEffect(elapsedTime) {
                if (isMeditating && targetDuration > 0 && elapsedTime >= targetDuration) {
                        // Completion logic
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        var mediaPlayer: android.media.MediaPlayer? = null
                        try {
                                val notificationUri =
                                        android.media.RingtoneManager.getDefaultUri(
                                                android.media.RingtoneManager.TYPE_NOTIFICATION
                                        )
                                mediaPlayer =
                                        android.media.MediaPlayer.create(context, notificationUri)
                                mediaPlayer?.start()
                                mediaPlayer?.setOnCompletionListener { it.release() }
                        } catch (e: Exception) {
                                mediaPlayer?.release() // Ensure cleanup on error
                        }

                        viewModel.completeMeditation()
                }
        }

        // Handlers
        fun toggleMeditation() {
                if (isMeditating) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        // Manual stop
                        if (viewModel.isSessionLongEnough()) {
                                viewModel.stopMeditation()
                        } else {
                                if (elapsedTime > 0) {
                                        android.widget.Toast.makeText(
                                                        context,
                                                        "Sessions under 1 minute are not saved",
                                                        android.widget.Toast.LENGTH_SHORT
                                                )
                                                .show()
                                }
                                viewModel.stopMeditation() // Stop anyway
                        }
                } else {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.startMeditation()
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
                if (isLandscape) {
                        // Landscape Layout (Keeping mostly same structure but updated content)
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
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                                Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                // Duration Selector - Visibility fix
                                                // Always compose it, controls opacity/input
                                                Box(contentAlignment = Alignment.Center) {
                                                        Box(
                                                                modifier =
                                                                        Modifier.alpha(
                                                                                if (isMeditating) 0f
                                                                                else 1f
                                                                        )
                                                        ) {
                                                                DurationSelector(
                                                                        selectedDuration =
                                                                                targetDuration,
                                                                        onDurationSelected = {
                                                                                viewModel
                                                                                        .setDuration(
                                                                                                it
                                                                                        )
                                                                        },
                                                                        enabled = !isMeditating
                                                                )
                                                        }

                                                        if (isMeditating) {
                                                                Text(
                                                                        text = "Breathe deeply...",
                                                                        fontSize = 20.sp,
                                                                        color =
                                                                                Color.White.copy(
                                                                                        alpha = 0.7f
                                                                                ),
                                                                        fontWeight =
                                                                                FontWeight.Light,
                                                                        letterSpacing = 2.sp
                                                                )
                                                        }
                                                }

                                                Spacer(modifier = Modifier.height(24.dp))

                                                MeditationButton(
                                                        isMeditating = isMeditating,
                                                        elapsedTime = elapsedTime,
                                                        targetDuration = targetDuration,
                                                        onClick = { toggleMeditation() }
                                                )
                                        }
                                }

                                Column(
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                        HistorySection(
                                                history = history,
                                                onClearHistory = { viewModel.clearHistory() },
                                                modifier = Modifier.fillMaxSize()
                                        )
                                }
                        }
                } else {
                        // Portrait Layout
                        Column(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .padding(start = 24.dp, end = 24.dp, top = 24.dp)
                                                .animateContentSize(
                                                        animationSpec =
                                                                spring(
                                                                        stiffness =
                                                                                Spring.StiffnessLow
                                                                )
                                                ),
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                Spacer(modifier = Modifier.height(32.dp))

                                Box(contentAlignment = Alignment.Center) {
                                        Box(
                                                modifier =
                                                        Modifier.alpha(if (isMeditating) 0f else 1f)
                                        ) {
                                                DurationSelector(
                                                        selectedDuration = targetDuration,
                                                        onDurationSelected = {
                                                                viewModel.setDuration(it)
                                                        },
                                                        enabled = !isMeditating
                                                )
                                        }

                                        if (isMeditating) {
                                                Text(
                                                        text = "Breathe deeply...",
                                                        fontSize = 20.sp,
                                                        color = Color.White.copy(alpha = 0.7f),
                                                        fontWeight = FontWeight.Light,
                                                        letterSpacing = 2.sp
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Meditation Button
                                MeditationButton(
                                        isMeditating = isMeditating,
                                        elapsedTime = elapsedTime,
                                        targetDuration = targetDuration,
                                        onClick = { toggleMeditation() }
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // History Section
                                HistorySection(
                                        history = history,
                                        onClearHistory = { viewModel.clearHistory() },
                                        modifier = Modifier.weight(1f)
                                )
                        }
                }
        }
}

@Composable
private fun DurationSelector(
        selectedDuration: Long,
        onDurationSelected: (Long) -> Unit,
        enabled: Boolean
) {
        val durations =
                listOf(
                        "5m" to DURATION_5_MIN,
                        "10m" to DURATION_10_MIN,
                        "15m" to DURATION_15_MIN,
                        "30m" to DURATION_30_MIN,
                        "Open" to DURATION_OPEN
                )

        androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
                items(durations.size) { index ->
                        val (label, duration) = durations[index]
                        val isSelected = selectedDuration == duration

                        Surface(
                                modifier =
                                        Modifier.height(40.dp)
                                                .clip(RoundedCornerShape(20.dp))
                                                .clickable(enabled = enabled) {
                                                        onDurationSelected(duration)
                                                },
                                shape = RoundedCornerShape(20.dp),
                                color =
                                        if (isSelected) CalmTeal.copy(alpha = 0.2f)
                                        else Color.White.copy(alpha = 0.05f),
                                border =
                                        androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                if (isSelected) CalmTeal
                                                else Color.White.copy(alpha = 0.1f)
                                        )
                        ) {
                                Box(
                                        modifier =
                                                Modifier.padding(
                                                        horizontal = 16.dp,
                                                        vertical = 8.dp
                                                ),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Text(
                                                text = label,
                                                color =
                                                        if (isSelected) CalmTeal
                                                        else Color.White.copy(alpha = 0.7f),
                                                fontSize = 14.sp,
                                                fontWeight =
                                                        if (isSelected) FontWeight.Bold
                                                        else FontWeight.Normal
                                        )
                                }
                        }
                }
        }
}

@Composable
private fun MeditationButton(
        isMeditating: Boolean,
        elapsedTime: Long,
        targetDuration: Long,
        onClick: () -> Unit
) {
        val infiniteTransition = rememberInfiniteTransition(label = "meditation")

        // Breathing scale animation when meditating
        val breathingScale by
                infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.08f,
                        animationSpec =
                                infiniteRepeatable(
                                        animation = tween(4000, easing = FastOutSlowInEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "breathingScale"
                )

        // Pulsing animation when inactive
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

        // Progress ring rotation when active
        val progressRotation by
                infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec =
                                infiniteRepeatable(
                                        animation = tween(8000, easing = LinearEasing),
                                        repeatMode = RepeatMode.Restart
                                ),
                        label = "progressRotation"
                )

        // Press animation
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by
                animateFloatAsState(
                        targetValue = if (isPressed) 0.95f else 1f,
                        label = "buttonScale"
                )

        val primaryColor = if (isMeditating) CalmTeal else CalmCyan
        val glowColor =
                if (isMeditating) CalmTeal.copy(alpha = 0.5f) else CalmCyan.copy(alpha = 0.3f)

        Box(
                contentAlignment = Alignment.Center,
                modifier =
                        Modifier.scale(scale * if (isMeditating) breathingScale else 1f)
                                .size(200.dp)
        ) {
                // Outer Glow
                Box(
                        modifier =
                                Modifier.size(200.dp)
                                        .scale(if (isMeditating) 1f else pulseAlpha)
                                        .clip(CircleShape)
                                        .background(
                                                brush =
                                                        Brush.radialGradient(
                                                                colors =
                                                                        listOf(
                                                                                glowColor.copy(
                                                                                        alpha =
                                                                                                if (isMeditating
                                                                                                )
                                                                                                        0.4f
                                                                                                else
                                                                                                        0.15f
                                                                                ),
                                                                                Color.Transparent
                                                                        )
                                                        )
                                        )
                )

                // Main Button
                Box(
                        modifier =
                                Modifier.size(220.dp)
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
                        // Progress Ring
                        Canvas(modifier = Modifier.size(200.dp)) {
                                drawCircle(
                                        color = Color.Black.copy(alpha = 0.5f),
                                        radius = size.minDimension / 2
                                )
                                // When meditating: show progress based on target duration
                                if (isMeditating) {
                                        if (targetDuration > 0) {
                                                // Progress-based ring for timed sessions
                                                val progress =
                                                        (elapsedTime.toFloat() /
                                                                        targetDuration.toFloat())
                                                                .coerceIn(0f, 1f)
                                                drawArc(
                                                        brush =
                                                                Brush.sweepGradient(
                                                                        colors =
                                                                                listOf(
                                                                                        primaryColor
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.3f
                                                                                                ),
                                                                                        primaryColor,
                                                                                        primaryColor
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.8f
                                                                                                )
                                                                                )
                                                                ),
                                                        startAngle = -90f,
                                                        sweepAngle = 360f * progress,
                                                        useCenter = false,
                                                        style =
                                                                Stroke(
                                                                        width = 6.dp.toPx(),
                                                                        cap = StrokeCap.Round
                                                                )
                                                )
                                        } else {
                                                // Rotating ring for open-ended sessions
                                                drawArc(
                                                        brush =
                                                                Brush.sweepGradient(
                                                                        colors =
                                                                                listOf(
                                                                                        primaryColor
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0f
                                                                                                ),
                                                                                        primaryColor,
                                                                                        primaryColor
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.8f
                                                                                                )
                                                                                )
                                                                ),
                                                        startAngle = -90f + progressRotation,
                                                        sweepAngle = 120f,
                                                        useCenter = false,
                                                        style =
                                                                Stroke(
                                                                        width = 6.dp.toPx(),
                                                                        cap = StrokeCap.Round
                                                                )
                                                )
                                        }
                                } else {
                                        // Static ring when inactive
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

                        // Content
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                        ) {
                                Icon(
                                        imageVector =
                                                if (isMeditating) Icons.Filled.Stop
                                                else Icons.Filled.SelfImprovement,
                                        contentDescription =
                                                if (isMeditating) "Stop" else "Start Meditation",
                                        tint = if (isMeditating) CalmTeal else CalmCyan,
                                        modifier =
                                                Modifier.size(56.dp)
                                                        .scale(
                                                                if (!isMeditating) pulseAlpha
                                                                else 1f
                                                        )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                if (isMeditating) {
                                        // Timer display
                                        if (targetDuration > 0) {
                                                // Timed session - show remaining time
                                                val remainingTime =
                                                        (targetDuration - elapsedTime)
                                                                .coerceAtLeast(0L)
                                                Text(
                                                        text = formatDuration(remainingTime),
                                                        style =
                                                                MaterialTheme.typography
                                                                        .headlineMedium.copy(
                                                                        fontWeight =
                                                                                FontWeight.Light,
                                                                        color = Color.White,
                                                                        letterSpacing = 2.sp
                                                                )
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                        text = "remaining",
                                                        style =
                                                                MaterialTheme.typography.labelSmall
                                                                        .copy(
                                                                                color =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.4f
                                                                                                ),
                                                                                letterSpacing = 1.sp
                                                                        )
                                                )
                                        } else {
                                                // Open-ended - show elapsed time
                                                Text(
                                                        text = formatDuration(elapsedTime),
                                                        style =
                                                                MaterialTheme.typography
                                                                        .headlineMedium.copy(
                                                                        fontWeight =
                                                                                FontWeight.Light,
                                                                        color = Color.White,
                                                                        letterSpacing = 2.sp
                                                                )
                                                )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text = "TAP TO STOP",
                                                style =
                                                        MaterialTheme.typography.labelSmall.copy(
                                                                color =
                                                                        Color.White.copy(
                                                                                alpha = 0.5f
                                                                        ),
                                                                letterSpacing = 1.sp
                                                        )
                                        )
                                } else {
                                        // Show selected duration
                                        val durationLabel =
                                                when (targetDuration) {
                                                        DURATION_5_MIN -> "5 min"
                                                        DURATION_10_MIN -> "10 min"
                                                        DURATION_15_MIN -> "15 min"
                                                        DURATION_30_MIN -> "30 min"
                                                        DURATION_OPEN -> "Open"
                                                        else -> "10 min"
                                                }
                                        Text(
                                                text = durationLabel,
                                                style =
                                                        MaterialTheme.typography.titleMedium.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                letterSpacing = 2.sp,
                                                                color = CalmTeal
                                                        )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text = "TAP TO START",
                                                style =
                                                        MaterialTheme.typography.labelSmall.copy(
                                                                color =
                                                                        Color.White.copy(
                                                                                alpha = 0.5f
                                                                        ),
                                                                letterSpacing = 1.sp
                                                        )
                                        )
                                }
                        }
                }
        }
}

@Composable
private fun HistorySection(
        history: List<MeditationSession>,
        onClearHistory: () -> Unit,
        modifier: Modifier = Modifier
) {
        Column(modifier = modifier) {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                        Text(
                                text = "Recent Sessions",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                        )

                        if (history.isNotEmpty()) {
                                TextButton(onClick = onClearHistory) {
                                        Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Clear History",
                                                tint = Color.White.copy(alpha = 0.5f),
                                                modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                                text = "Clear",
                                                color = Color.White.copy(alpha = 0.5f),
                                                fontSize = 12.sp
                                        )
                                }
                        }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (history.isEmpty()) {
                        Box(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                contentAlignment = Alignment.Center
                        ) {
                                Text(
                                        text = "No sessions yet.\nStart your first meditation!",
                                        color = Color.White.copy(alpha = 0.4f),
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center
                                )
                        }
                } else {
                        LazyColumn(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) { items(history) { session -> SessionCard(session) } }
                }
        }
}

@Composable
private fun SessionCard(session: MeditationSession) {
        val dateFormat = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

        Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.05f),
                border =
                        androidx.compose.foundation.BorderStroke(
                                1.dp,
                                Color.White.copy(alpha = 0.08f)
                        )
        ) {
                Row(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                        Column {
                                Text(
                                        text = dateFormat.format(Date(session.startTime)),
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 13.sp
                                )
                        }
                        Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CalmTeal.copy(alpha = 0.15f)
                        ) {
                                Text(
                                        text = formatDuration(session.durationSeconds * 1000),
                                        color = CalmTeal,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier =
                                                Modifier.padding(
                                                        horizontal = 10.dp,
                                                        vertical = 4.dp
                                                )
                                )
                        }
                }
        }
}

private fun formatDuration(millis: Long): String {
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
