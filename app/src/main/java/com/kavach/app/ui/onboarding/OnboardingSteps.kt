package com.kavach.app.ui.onboarding

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Represents a single step in the onboarding flow */
data class OnboardingStep(
        val id: Int,
        val screen: OnboardingScreen, // Which screen this step belongs to
        val targetElement: String?, // ID of UI element to highlight
        val title: String,
        val description: String,
        val spotlightTarget: SpotlightTarget? = null, // Dynamically set at runtime
        val showSkip: Boolean = true,
        val isLastStep: Boolean = false,
        val autoNavigateToTab: Int? = null, // Auto-navigate to this tab after Next
        val interactionHint: String? = null // Quick hint text (e.g. "Tap to toggle")
)

/** Defines what UI element to highlight with spotlight */
sealed class SpotlightTarget {
        data class Bounds(
                val rect: Rect,
                val shape: SpotlightShape = SpotlightShape.RoundedRectangle(16.dp)
        ) : SpotlightTarget()

        object None : SpotlightTarget()
}

/** Shape of the spotlight cutout */
sealed class SpotlightShape {
        data class Circle(val radius: Dp) : SpotlightShape()
        data class RoundedRectangle(val cornerRadius: Dp) : SpotlightShape()
}

/** Contextual onboarding steps for Kavach */
object OnboardingSteps {

        // Element IDs for targeting
        const val ELEMENT_POWER_BUTTON = "power_button"
        const val ELEMENT_RULE_TOGGLE = "rule_toggle"
        const val ELEMENT_RULE_CARD = "rule_card"

        fun getSteps(): List<OnboardingStep> {
                return listOf(
                        // Step 1: Home Screen - Power Button
                        OnboardingStep(
                                id = 0,
                                screen = OnboardingScreen.HOME,
                                targetElement = ELEMENT_POWER_BUTTON,
                                title = "This is Your Blocker Button",
                                description =
                                        "Tap this button to start blocking distracting apps and stay focused. It's that simple!",
                                showSkip = true,
                                isLastStep = false,
                                autoNavigateToTab = null
                        ),

                        // Step 2: Home Screen - Lock Types (then navigate to Rules)
                        OnboardingStep(
                                id = 1,
                                screen = OnboardingScreen.HOME,
                                targetElement = null, // No specific element, just explanation
                                title = "Choose Your Lock Type",
                                description =
                                        "You'll choose how hard it is to unlock:\n\n" +
                                                "💡 Start with \"No Lock\" for your first time - you can unlock instantly to learn how everything works safely.",
                                showSkip = true,
                                isLastStep = false,
                                autoNavigateToTab = 1 // Navigate to Rules tab after Next
                        ),

                        // Step 3: Rules Screen - Toggle Switches
                        OnboardingStep(
                                id = 2,
                                screen = OnboardingScreen.RULES,
                                targetElement = ELEMENT_RULE_TOGGLE,
                                title = "Control Which Apps Get Blocked",
                                description =
                                        "Use these toggles to choose which apps to block. Try enabling Instagram Reels or YouTube Shorts - they're the biggest time sinks!",
                                showSkip = true,
                                isLastStep = false,
                                autoNavigateToTab = null
                        ),

                        // Step 4: Rules Screen - Long Press
                        OnboardingStep(
                                id = 3,
                                screen = OnboardingScreen.RULES,
                                targetElement = ELEMENT_RULE_CARD,
                                title = "Long-Press for Details",
                                description =
                                        "Long-press any rule card to see what it blocks and how it works. Now you're ready to focus! 🎉",
                                showSkip = false,
                                isLastStep = true,
                                autoNavigateToTab = null
                        )
                )
        }
}
