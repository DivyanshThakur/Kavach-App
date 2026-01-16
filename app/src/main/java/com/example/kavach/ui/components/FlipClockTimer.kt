package com.example.kavach.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.concurrent.TimeUnit

@Composable
fun FlipClockTimer(durationMillis: Long, modifier: Modifier = Modifier) {
        val days = TimeUnit.MILLISECONDS.toDays(durationMillis)
        val hours = TimeUnit.MILLISECONDS.toHours(durationMillis) % 24
        val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMillis) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMillis) % 60

        // Compact Layout
        Row(
                modifier = modifier,
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
        ) {
                if (days > 0) {
                        FlipDigitGroup(value = days.toInt(), label = "DAYS")
                        Spacer(modifier = Modifier.width(4.dp))
                        ClockSeparator()
                        Spacer(modifier = Modifier.width(4.dp))
                }

                FlipDigitGroup(value = hours.toInt(), label = "HRS")
                Spacer(modifier = Modifier.width(4.dp))
                ClockSeparator()
                Spacer(modifier = Modifier.width(4.dp))

                FlipDigitGroup(value = minutes.toInt(), label = "MINS")
                Spacer(modifier = Modifier.width(4.dp))
                ClockSeparator()
                Spacer(modifier = Modifier.width(4.dp))

                FlipDigitGroup(value = seconds.toInt(), label = "SECS")
        }
}

@Composable
fun ClockSeparator() {
        Text(
                text = ":",
                fontSize = 26.sp, // Reduced from 30.sp to save space
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.padding(bottom = 14.dp)
        )
}

@Composable
fun FlipDigitGroup(value: Int, label: String) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        val valClamped = value.coerceAtMost(99)
                        val tens = valClamped / 10
                        val ones = valClamped % 10
                        FlipCard(tens)
                        FlipCard(ones)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                        text = label,
                        fontSize = 10.sp, // Was 8.sp
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.5f),
                        letterSpacing = 1.sp
                )
        }
}

@Composable
fun FlipCard(digit: Int) {
        Box(
                contentAlignment = Alignment.Center,
                modifier =
                        Modifier
                                // Adjusted size: 28dp width (was 30dp) to prevent overflow
                                .size(width = 28.dp, height = 42.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF2a2a40))
        ) {
                AnimatedContent(
                        targetState = digit,
                        transitionSpec = {
                                (slideInVertically { height -> -height } + fadeIn()).togetherWith(
                                        slideOutVertically { height -> height } + fadeOut()
                                )
                        },
                        label = "FlipAnimation"
                ) { targetDigit ->
                        Text(
                                text = "$targetDigit",
                                fontSize = 22.sp, // Reduced from 24.sp
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                        )
                }

                // Horizontal split line overlay
                Box(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFF1a1a2e))
                                        .align(Alignment.Center)
                )
        }
}
