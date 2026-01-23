package com.example.kavach.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import java.lang.Math.random
import kotlin.math.sin

@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
        val confettiState = remember { ConfettiState(50) } // 50 particles

        LaunchedEffect(Unit) { confettiState.start() }

        // Full screen canvas that ignores touches so users can still interact below if needed,
        // or block touches if that's desired. Assuming non-blocking for "nice confetti".
        Canvas(modifier = modifier.fillMaxSize().graphicsLayer { alpha = 0.9f }) {
                confettiState.particles.forEach { particle ->
                        drawCircle(
                                color = particle.color,
                                radius = particle.size,
                                center = Offset(particle.x, particle.y)
                        )
                }
        }
}

class ConfettiState(count: Int) {
        val particles = List(count) { Particle() }

        suspend fun start() {
                var time = 0f
                while (true) {
                        val dt = 16f // approx 60fps
                        time += dt
                        particles.forEach { it.update(dt) }
                        kotlinx.coroutines.delay(16)
                }
        }
}

class Particle {
        var x by mutableStateOf(random().toFloat() * 1000f) // Random start X (broad range)
        var y by mutableStateOf(-random().toFloat() * 1000f) // Start above screen
        var size by mutableStateOf(10f + random().toFloat() * 15f)
        var color by mutableStateOf(randomColor())

        private var speedY = 5f + random().toFloat() * 15f
        private var speedX = -2f + random().toFloat() * 4f

        fun update(dt: Float) {
                y += speedY
                x += speedX + (sin(y / 100f) * 2f).toFloat() // Slight sway

                // Reset if goes far below screen
                if (y > 2500f) {
                        y = -50f
                        x = random().toFloat() * 1000f
                        speedY = 5f + random().toFloat() * 10f
                }
        }

        private fun randomColor(): Color {
                val colors =
                        listOf(
                                Color(0xFFFFC107), // Gold
                                Color(0xFF4CAF50), // Green
                                Color(0xFF2196F3), // Blue
                                Color(0xFFE91E63), // Pink
                                Color(0xFF9C27B0) // Purple
                        )
                return colors[(random() * colors.size).toInt()]
        }
}
