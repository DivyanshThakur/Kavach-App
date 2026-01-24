package com.example.kavach.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ========================================
// Kavach Consolidated Color Palette
// ========================================

// Primary Brand Colors
val KavachPurple = Color(0xFF8e2de2) // Primary accent color
val KavachGreen = Color(0xFF4ade80) // Success / Secondary color

// Surface & Background Colors
val KavachBlueDark = Color(0xFF1a1a2e) // Background color
val KavachBlueMedium = Color(0xFF16213e) // Surface color
val KavachBlueLight = Color(0xFF0f0f23) // Used in gradients
val KavachSurfaceVariant = Color(0xFF2E3244) // Card surfaces, elevated components

// Semantic Colors
val KavachError = Color(0xFFef4444) // Error / Destructive actions
val KavachWarning = Color(0xFFf59e0b) // Warnings / Caution

// Text Colors
val KavachTextWhite = Color.White

// ========================================
// Common Gradients
// ========================================

/**
 * Standard background gradient used across screens (HomeScreen, CalmScreen, RulesScreen,
 * InsightsScreen, etc.)
 */
val KavachBackgroundGradient =
        Brush.verticalGradient(colors = listOf(KavachBlueDark, KavachBlueMedium))

/** Glass card gradient for glassmorphism effects Used in KavachGlassCard component */
val KavachGlassGradient =
        Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.03f))
        )
