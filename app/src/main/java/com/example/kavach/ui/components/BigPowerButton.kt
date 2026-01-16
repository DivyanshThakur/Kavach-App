package com.example.kavach.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachGreen
import com.example.kavach.ui.theme.KavachPurple

@Composable
fun BigPowerButton(
        isLocked: Boolean,
        onClick: () -> Unit,
        streakStartTime: Long = 0L,
        currentTime: Long = 0L,
        modifier: Modifier = Modifier
) {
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

        // Colors based on state
        val primaryColor = if (isLocked) KavachGreen else Color(0xFF4FC3F7) // Light Blue for OFF
        val secondaryColor = if (isLocked) KavachPurple else KavachBlueDark
        val glowColor =
                if (isLocked) KavachGreen.copy(alpha = 0.5f)
                else Color(0xFF4FC3F7).copy(alpha = 0.3f)

        Box(
                contentAlignment = Alignment.Center,
                modifier = modifier.scale(scale).size(260.dp) // Slightly larger container for glow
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

                // 2. Main Button Bezel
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
                        // 3. Inner Progress Indicator / Ring
                        Canvas(modifier = Modifier.size(200.dp)) {
                                drawCircle(
                                        color = Color.Black.copy(alpha = 0.5f),
                                        radius = size.minDimension / 2
                                )
                                // Decorative arc
                                drawArc(
                                        brush =
                                                Brush.sweepGradient(
                                                        colors =
                                                                listOf(
                                                                        primaryColor.copy(
                                                                                alpha = 0.0f
                                                                        ),
                                                                        primaryColor.copy(
                                                                                alpha = 0.5f
                                                                        ),
                                                                        primaryColor
                                                                )
                                                ),
                                        startAngle = -90f,
                                        sweepAngle = if (isLocked) 360f else 270f,
                                        useCenter = false,
                                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                )
                        }

                        // 4. Content Content
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                        ) {
                                Icon(
                                        imageVector =
                                                if (isLocked) Icons.Filled.Lock
                                                else Icons.Filled.PowerSettingsNew,
                                        contentDescription = if (isLocked) "Protected" else "Start",
                                        tint = if (isLocked) Color.White else primaryColor,
                                        modifier =
                                                Modifier.size(56.dp)
                                                        .scale(if (isLocked) 1f else pulseAlpha)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                        text = if (isLocked) "SECURED" else "ACTIVATE",
                                        style =
                                                MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 2.sp,
                                                        color = Color.White.copy(alpha = 0.9f)
                                                )
                                )

                                if (!isLocked) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text = "Tap to Secure",
                                                style =
                                                        MaterialTheme.typography.labelSmall.copy(
                                                                color =
                                                                        Color.White.copy(
                                                                                alpha = 0.5f
                                                                        )
                                                        )
                                        )
                                }
                        }
                }
        }
}
