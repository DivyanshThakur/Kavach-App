package com.example.kavach.ui.screens

import android.content.res.Configuration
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
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachBlueMedium
import com.example.kavach.util.KavachPreferences
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay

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
fun CalmScreen() {
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current
        val configuration = LocalConfiguration.current
        val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        // Meditation state
        var isMeditating by remember { mutableStateOf(false) }
        var meditationStartTime by remember { mutableLongStateOf(0L) }
        var elapsedTime by remember { mutableLongStateOf(0L) }
        var targetDuration by remember { mutableLongStateOf(DURATION_10_MIN) } // Default to 10 min
        var history by remember { mutableStateOf(KavachPreferences.getMeditationHistory(context)) }

        // Timer effect with completion detection
        LaunchedEffect(isMeditating, targetDuration) {
                while (isMeditating) {
                        elapsedTime = System.currentTimeMillis() - meditationStartTime

                        // Check if target duration reached
                        if (targetDuration > 0 && elapsedTime >= targetDuration) {
                                // Completion notification
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                                // Play completion sound
                                try {
                                        val notificationUri =
                                                android.media.RingtoneManager.getDefaultUri(
                                                        android.media.RingtoneManager
                                                                .TYPE_NOTIFICATION
                                                )
                                        val mediaPlayer =
                                                android.media.MediaPlayer.create(
                                                        context,
                                                        notificationUri
                                                )
                                        mediaPlayer?.start()

                                        // Release after playing
                                        mediaPlayer?.setOnCompletionListener { it.release() }
                                } catch (e: Exception) {
                                        // Ignore if sound fails
                                }

                                // Save session and stop
                                KavachPreferences.addMeditationSession(
                                        context,
                                        meditationStartTime,
                                        elapsedTime
                                )
                                history = KavachPreferences.getMeditationHistory(context)
                                isMeditating = false
                                elapsedTime = 0L
                        }

                        delay(100)
                }
        }

        fun startMeditation() {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                meditationStartTime = System.currentTimeMillis()
                elapsedTime = 0L
                isMeditating = true
        }

        fun stopMeditation() {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                isMeditating = false
                if (elapsedTime > 60000) { // Only save sessions > 1 minute
                        KavachPreferences.addMeditationSession(
                                context,
                                meditationStartTime,
                                elapsedTime
                        )
                        history = KavachPreferences.getMeditationHistory(context)
                } else if (elapsedTime > 0) {
                        // Notify user that session was too short
                        android.widget.Toast.makeText(
                                        context,
                                        "Sessions under 1 minute are not saved",
                                        android.widget.Toast.LENGTH_SHORT
                                )
                                .show()
                }
                elapsedTime = 0L
        }

        fun clearHistory() {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                KavachPreferences.clearMeditationHistory(context)
                history = emptyList()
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
                        // Landscape Layout
                        Row(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                                // Left: Meditation Button
                                Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                // Duration Selector (only when not meditating)
                                                if (!isMeditating) {
                                                        DurationSelector(
                                                                selectedDuration = targetDuration,
                                                                onDurationSelected = {
                                                                        targetDuration = it
                                                                },
                                                                enabled = !isMeditating
                                                        )
                                                        Spacer(modifier = Modifier.height(24.dp))
                                                }

                                                MeditationButton(
                                                        isMeditating = isMeditating,
                                                        elapsedTime = elapsedTime,
                                                        targetDuration = targetDuration,
                                                        onClick = {
                                                                if (isMeditating) stopMeditation()
                                                                else startMeditation()
                                                        }
                                                )
                                        }
                                }

                                // Right: History
                                Column(
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                        HistorySection(
                                                history = history,
                                                onClearHistory = ::clearHistory,
                                                modifier = Modifier.fillMaxSize()
                                        )
                                }
                        }
                } else {
                        // Portrait Layout
                        Column(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .padding(start = 24.dp, end = 24.dp, top = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                Spacer(modifier = Modifier.height(16.dp))

                                // Title
                                Text(
                                        text = "Mindful Moment",
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                        text =
                                                if (isMeditating) "Breathe deeply..."
                                                else "Tap to begin meditation",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 14.sp
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                // Duration Selector (only when not meditating)
                                if (!isMeditating) {
                                        DurationSelector(
                                                selectedDuration = targetDuration,
                                                onDurationSelected = { targetDuration = it },
                                                enabled = !isMeditating
                                        )
                                        Spacer(modifier = Modifier.height(24.dp))
                                }

                                // Meditation Button
                                MeditationButton(
                                        isMeditating = isMeditating,
                                        elapsedTime = elapsedTime,
                                        targetDuration = targetDuration,
                                        onClick = {
                                                if (isMeditating) stopMeditation()
                                                else startMeditation()
                                        }
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // History Section
                                HistorySection(
                                        history = history,
                                        onClearHistory = ::clearHistory,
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
        history: List<KavachPreferences.MeditationSession>,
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
private fun SessionCard(session: KavachPreferences.MeditationSession) {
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
                                        text = formatDuration(session.durationMs),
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
