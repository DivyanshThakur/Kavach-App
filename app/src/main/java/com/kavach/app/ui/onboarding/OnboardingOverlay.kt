package com.kavach.app.ui.onboarding

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kavach.app.util.KavachPreferences
import kotlinx.coroutines.launch

/** Orchestrates the contextual onboarding flow with navigation and dynamic UI targeting */
@Composable
fun OnboardingOverlay(
        pagerState: PagerState,
        onNavigateToTab: (Int) -> Unit,
        powerButtonPosition: UIElementPosition? = null,
        ruleTogglePosition: UIElementPosition? = null,
        ruleCardPosition: UIElementPosition? = null,
        onComplete: () -> Unit,
        modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var currentStepIndex by remember { mutableIntStateOf(0) }
  val steps = remember { OnboardingSteps.getSteps() }

  // Get current step
  val currentStep = steps.getOrNull(currentStepIndex)

  val density = androidx.compose.ui.platform.LocalDensity.current

  // Create spotlight target based on current step and UI positions
  val spotlightTarget =
          remember(currentStep, powerButtonPosition, ruleTogglePosition, ruleCardPosition) {
            currentStep?.let { step ->
              with(density) {
                val paddingPx = 24.dp.toPx()

                when (step.targetElement) {
                  OnboardingSteps.ELEMENT_POWER_BUTTON -> {
                    powerButtonPosition?.let {
                      SpotlightTarget.Bounds(
                              rect = it.toRect().inflate(paddingPx),
                              shape = SpotlightShape.Circle((it.size.width.dp / 2) + 24.dp)
                      )
                    }
                  }
                  OnboardingSteps.ELEMENT_RULE_TOGGLE -> {
                    ruleTogglePosition?.let {
                      SpotlightTarget.Bounds(
                              rect = it.toRect().inflate(paddingPx),
                              shape = SpotlightShape.RoundedRectangle(16.dp)
                      )
                    }
                  }
                  OnboardingSteps.ELEMENT_RULE_CARD -> {
                    ruleCardPosition?.let {
                      SpotlightTarget.Bounds(
                              rect = it.toRect().inflate(paddingPx),
                              shape = SpotlightShape.RoundedRectangle(24.dp)
                      )
                    }
                  }
                  else -> null
                }
              }
            }
          }

  // Create updated step with spotlight
  val updatedStep = currentStep?.copy(spotlightTarget = spotlightTarget)

  if (updatedStep != null) {
    Box(
            modifier =
                    modifier.fillMaxSize()
                            // Block all touches except on onboarding UI
                            .pointerInput(Unit) { detectTapGestures { /* Consume all gestures */} }
    ) {
      OnboardingCoachMark(
              step = updatedStep,
              currentStep = currentStepIndex,
              totalSteps = steps.size,
              onNext = {
                if (updatedStep.isLastStep) {
                  // Mark onboarding as completed
                  KavachPreferences.setOnboardingCompleted(context)
                  onComplete()
                } else {
                  // Check if we need to navigate to another tab
                  updatedStep.autoNavigateToTab?.let { targetTab ->
                    scope.launch {
                      onNavigateToTab(targetTab)
                      // Small delay to let navigation complete
                      kotlinx.coroutines.delay(300)
                      currentStepIndex++
                    }
                  }
                          ?: run {
                            // Just move to next step
                            currentStepIndex++
                          }
                }
              },
              onBack = {
                if (currentStepIndex > 0) {
                  val prevStep = steps[currentStepIndex - 1]
                  // Determine target tab for previous step
                  val targetTab =
                          when (prevStep.screen) {
                            OnboardingScreen.HOME -> 0
                            OnboardingScreen.RULES -> 1
                            else -> 0
                          }

                  if (pagerState.currentPage != targetTab) {
                    scope.launch {
                      onNavigateToTab(targetTab)
                      // Only change index after navigation start,
                      // though typically we want instant UI update.
                      // Let's change index immediately so spotlight updates while swiping
                      currentStepIndex--
                    }
                  } else {
                    currentStepIndex--
                  }
                }
              },
              onSkip = {
                // Mark onboarding as completed
                KavachPreferences.setOnboardingCompleted(context)
                onComplete()
              }
      )
    }
  }
}
