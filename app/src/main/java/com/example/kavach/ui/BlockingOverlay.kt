package com.example.kavach.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachBlueLight
import com.example.kavach.ui.theme.KavachBlueMedium
import com.example.kavach.ui.theme.KavachPurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BlockingScreen(
        delayMs: Long,
        onClose: () -> Unit,
        message: String = "Don't leave your\nsafe zone",
        subMessage: String = "Power actions are blocked by Kavach",
        isDismissible: Boolean = true
) {
        var timeLeft by
                remember(delayMs, isDismissible) {
                        mutableLongStateOf(if (isDismissible) delayMs / 1000 else 0)
                }
        var isCloseButtonVisible by remember(isDismissible) { mutableStateOf(false) }

        // ... (Animation states unchanged)
        val pulseScale = remember { Animatable(1f) }
        val pulseAlpha = remember { Animatable(0.5f) }

        LaunchedEffect(isDismissible, delayMs) {
                if (isDismissible) {
                        timeLeft = delayMs / 1000
                        while (timeLeft > 0) {
                                delay(1000)
                                timeLeft--
                        }
                        isCloseButtonVisible = true
                } else {
                        // Strict Mode: No timer, Close button never appears
                        isCloseButtonVisible = false
                }
        }

        // Single Ripple Animation: Expand and fade out (Run once when close button becomes visible)
        LaunchedEffect(isCloseButtonVisible) {
                if (isCloseButtonVisible) {
                        launch {
                                pulseScale.animateTo(
                                        targetValue = 1.6f,
                                        animationSpec =
                                                tween(
                                                        durationMillis = 1000,
                                                        easing = FastOutSlowInEasing
                                                )
                                )
                        }
                        launch {
                                pulseAlpha.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(durationMillis = 1000)
                                )
                        }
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
                                                                        KavachBlueMedium,
                                                                        KavachBlueLight
                                                                )
                                                )
                                ),
                contentAlignment = Alignment.Center
        ) {
                Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(32.dp)
                ) {
                        // Shield Icon with glow effect
                        Box(
                                contentAlignment = Alignment.Center,
                                modifier =
                                        Modifier.size(120.dp)
                                                .background(
                                                        color =
                                                                Color(0xFF4a00e0)
                                                                        .copy(alpha = 0.3f),
                                                        shape = CircleShape
                                                )
                        ) {
                                Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = "Protected",
                                        tint = KavachPurple,
                                        modifier = Modifier.size(72.dp)
                                )
                        }

                        Spacer(modifier = Modifier.height(40.dp))

                        // Main message
                        Text(
                                text = message,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                lineHeight = 36.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Sub message
                        Text(
                                text = subMessage,
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(60.dp))

                        // Content Area (Button or Timer)
                        Box(contentAlignment = Alignment.Center) {
                                if (isCloseButtonVisible) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(contentAlignment = Alignment.Center) {
                                                        // Ripple Effect
                                                        Box(
                                                                modifier =
                                                                        Modifier.size(64.dp)
                                                                                .graphicsLayer {
                                                                                        scaleX =
                                                                                                pulseScale
                                                                                                        .value
                                                                                        scaleY =
                                                                                                pulseScale
                                                                                                        .value
                                                                                        alpha =
                                                                                                pulseAlpha
                                                                                                        .value
                                                                                }
                                                                                .background(
                                                                                        Color.White,
                                                                                        CircleShape
                                                                                )
                                                        )

                                                        // Close Button
                                                        FilledTonalButton(
                                                                onClick = onClose,
                                                                modifier = Modifier.size(64.dp),
                                                                shape = CircleShape,
                                                                colors =
                                                                        ButtonDefaults
                                                                                .filledTonalButtonColors(
                                                                                        containerColor =
                                                                                                Color.White
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.1f
                                                                                                        ),
                                                                                        contentColor =
                                                                                                Color.White
                                                                                )
                                                        ) {
                                                                Icon(
                                                                        imageVector =
                                                                                Icons.Default.Close,
                                                                        contentDescription =
                                                                                "Close",
                                                                        modifier =
                                                                                Modifier.size(32.dp)
                                                                )
                                                        }
                                                }

                                                Spacer(modifier = Modifier.height(16.dp))

                                                Text(
                                                        text = "Tap to close",
                                                        fontSize = 12.sp,
                                                        color = Color.White.copy(alpha = 0.4f),
                                                        textAlign = TextAlign.Center
                                                )
                                        }
                                } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier =
                                                                Modifier.size(64.dp)
                                                                        .background(
                                                                                Color.White.copy(
                                                                                        alpha =
                                                                                                0.05f
                                                                                ),
                                                                                CircleShape
                                                                        )
                                                ) {
                                                        Text(
                                                                text =
                                                                        if (isDismissible)
                                                                                "$timeLeft"
                                                                        else "∞",
                                                                fontSize = 24.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White
                                                        )
                                                }

                                                Spacer(modifier = Modifier.height(16.dp))

                                                Text(
                                                        text =
                                                                if (isDismissible) "Wait to unblock"
                                                                else "Charge device to unblock",
                                                        fontSize = 12.sp,
                                                        color = Color.White.copy(alpha = 0.4f),
                                                        textAlign = TextAlign.Center
                                                )
                                        }
                                }
                        }
                }
        }
}
