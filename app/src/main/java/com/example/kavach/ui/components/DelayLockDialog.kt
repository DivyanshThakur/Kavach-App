package com.example.kavach.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.kavach.ui.theme.KavachPurple
import java.util.concurrent.TimeUnit

data class DelayOption(val label: String, val durationMs: Long)

private val delayOptions =
        listOf(
                DelayOption("30 Minutes", TimeUnit.MINUTES.toMillis(30)),
                DelayOption("1 Hour", TimeUnit.HOURS.toMillis(1)),
                DelayOption("3 Hours", TimeUnit.HOURS.toMillis(3)),
                DelayOption("6 Hours", TimeUnit.HOURS.toMillis(6)),
                DelayOption("12 Hours", TimeUnit.HOURS.toMillis(12)),
                DelayOption("1 Day", TimeUnit.DAYS.toMillis(1)),
                DelayOption("3 Days", TimeUnit.DAYS.toMillis(3)),
                DelayOption("7 Days", TimeUnit.DAYS.toMillis(7))
        )

@Composable
fun DelayLockDialog(
        onDismiss: () -> Unit,
        onConfirm: (Long) -> Unit,
        initialDelayMs: Long? = null
) {
        val haptic = LocalHapticFeedback.current

        var selectedIndex by remember {
                mutableIntStateOf(
                        delayOptions.indexOfFirst { it.durationMs == initialDelayMs }.takeIf {
                                it >= 0
                        }
                                ?: 0
                )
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
                                        .verticalScroll(rememberScrollState())
                ) {
                        // Header
                        Box(
                                modifier =
                                        Modifier.size(64.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(KavachPurple.copy(alpha = 0.2f))
                                                .align(Alignment.CenterHorizontally),
                                contentAlignment = Alignment.Center
                        ) {
                                Icon(
                                        imageVector = Icons.Default.HourglassEmpty,
                                        contentDescription = null,
                                        tint = KavachPurple,
                                        modifier = Modifier.size(32.dp)
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                                text = "Delay Unlock",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                                text =
                                        "When you want to unlock, you'll need to wait this long first",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Delay Options Grid
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                delayOptions.chunked(2).forEach { rowOptions ->
                                        Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                                rowOptions.forEach { option ->
                                                        val index = delayOptions.indexOf(option)
                                                        val isSelected = index == selectedIndex

                                                        DelayOptionChip(
                                                                label = option.label,
                                                                isSelected = isSelected,
                                                                onClick = {
                                                                        haptic.performHapticFeedback(
                                                                                HapticFeedbackType
                                                                                        .TextHandleMove
                                                                        )
                                                                        selectedIndex = index
                                                                },
                                                                modifier = Modifier.weight(1f)
                                                        )
                                                }
                                                // Fill remaining space if odd number
                                                if (rowOptions.size == 1) {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                }
                                        }
                                }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Explanation
                        Surface(
                                color = Color(0xFFf59e0b).copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp)
                        ) {
                                Text(
                                        text =
                                                "⚡ This adds friction when you're tempted to disable blockers. " +
                                                        "You'll have to wait ${delayOptions[selectedIndex].label} before you can turn off protection.",
                                        fontSize = 13.sp,
                                        color = Color(0xFFf59e0b).copy(alpha = 0.9f),
                                        lineHeight = 20.sp,
                                        modifier = Modifier.padding(16.dp)
                                )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Confirm Button
                        Button(
                                onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onConfirm(delayOptions[selectedIndex].durationMs)
                                },
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = KavachPurple,
                                                contentColor = Color.White
                                        ),
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                elevation =
                                        ButtonDefaults.buttonElevation(
                                                defaultElevation = 8.dp,
                                                pressedElevation = 2.dp
                                        )
                        ) { Text("Activate Lock", fontSize = 17.sp, fontWeight = FontWeight.Bold) }

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(
                                onClick = onDismiss,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                        ) {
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
private fun DelayOptionChip(
        label: String,
        isSelected: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
) {
        Surface(
                modifier =
                        modifier.height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onClick),
                color = if (isSelected) KavachPurple else Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(12.dp),
                border =
                        BorderStroke(
                                1.dp,
                                if (isSelected) KavachPurple else Color.White.copy(alpha = 0.2f)
                        )
        ) {
                Box(contentAlignment = Alignment.Center) {
                        Text(
                                text = label,
                                color =
                                        if (isSelected) Color.White
                                        else Color.White.copy(alpha = 0.7f),
                                fontSize = 14.sp,
                                fontWeight =
                                        if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                }
        }
}

/**
 * Dialog shown when user tries to unlock with delay lock active. Either starts the countdown or
 * shows remaining time.
 */
@Composable
fun DelayUnlockWaitingDialog(
        remainingTimeMs: Long,
        isWaiting: Boolean, // true if countdown already started
        onStartWaiting: () -> Unit,
        onCancelUnlock: () -> Unit, // New: cancel the countdown
        onDismiss: () -> Unit,
        onUnlock: () -> Unit
) {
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
                                imageVector = Icons.Default.HourglassEmpty,
                                contentDescription = null,
                                tint = KavachPurple,
                                modifier = Modifier.size(48.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (isWaiting) {
                                Text(
                                        text = "Waiting to Unlock",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Show countdown
                                FlipClockTimer(
                                        durationMillis = remainingTimeMs,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                        text = "Stay strong! The unlock delay is almost over.",
                                        fontSize = 14.sp,
                                        color = Color.White.copy(alpha = 0.6f),
                                        textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                if (remainingTimeMs <= 0) {
                                        Button(
                                                onClick = {
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.LongPress
                                                        )
                                                        onUnlock()
                                                },
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor = KavachPurple,
                                                                contentColor = Color.White
                                                        ),
                                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                                shape = RoundedCornerShape(16.dp)
                                        ) {
                                                Text(
                                                        "Unlock Now",
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.Bold
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Cancel Unlock Button - user can cancel the countdown if they
                                // changed their mind
                                OutlinedButton(
                                        onClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                onCancelUnlock()
                                        },
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                                        colors =
                                                ButtonDefaults.outlinedButtonColors(
                                                        contentColor =
                                                                Color.White.copy(alpha = 0.7f)
                                                )
                                ) {
                                        Text(
                                                "Cancel Unlock",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Medium
                                        )
                                }
                        } else {
                                Text(
                                        text = "Start Unlock Delay?",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                val delayText = formatDuration(remainingTimeMs)
                                Text(
                                        text =
                                                "You'll need to wait $delayText before you can unlock the blocker.",
                                        fontSize = 14.sp,
                                        color = Color.White.copy(alpha = 0.6f),
                                        textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                        onClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                onStartWaiting()
                                        },
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = KavachPurple,
                                                        contentColor = Color.White
                                                ),
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        shape = RoundedCornerShape(16.dp)
                                ) {
                                        Text(
                                                "Start Countdown",
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                        "Close",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 16.sp
                                )
                        }
                }
        }
}

private fun formatDuration(durationMs: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(durationMs)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60
        val days = TimeUnit.MILLISECONDS.toDays(durationMs)

        return when {
                days > 0 -> if (days == 1L) "1 day" else "$days days"
                hours > 0 -> if (hours == 1L) "1 hour" else "$hours hours"
                minutes > 0 -> if (minutes == 1L) "1 minute" else "$minutes minutes"
                else -> "a moment"
        }
}
