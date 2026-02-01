package com.kavach.app.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kavach.app.ui.theme.KavachPurple
import kotlin.math.min

/** Coach mark component that shows a spotlight overlay with an info card */
@Composable
fun OnboardingCoachMark(
        step: OnboardingStep,
        currentStep: Int,
        totalSteps: Int,
        onNext: () -> Unit,
        onBack: () -> Unit,
        onSkip: () -> Unit,
        modifier: Modifier = Modifier
) {
        val density = androidx.compose.ui.platform.LocalDensity.current

        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
                val screenHeightPx = constraints.maxHeight.toFloat()

                // Get target rect
                val targetRect = (step.spotlightTarget as? SpotlightTarget.Bounds)?.rect

                // Determine layout: Text BELOW target if target is in top half, else ABOVE
                val isTargetInTopHalf =
                        if (targetRect != null) {
                                targetRect.center.y < screenHeightPx / 2
                        } else {
                                // Default to top half (text at bottom) if no target (e.g. lock
                                // screen step)
                                // But actually for lock screen step (no target) we want centered or
                                // bottom
                                true
                        }

                // Spotlight Overlay (scrim)
                SpotlightOverlay(spotlightTarget = step.spotlightTarget)

                // Arrow visual (only if there is a target)
                if (targetRect != null) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 3.dp.toPx()
                                val arrowColor = Color.White

                                val startX: Float
                                val startY: Float
                                val endX: Float
                                val endY: Float
                                val controlX: Float
                                val controlY: Float

                                // Calculate arrow points
                                if (isTargetInTopHalf) {
                                        // Text is BELOW. Arrow starts at Text Top (estimated) and
                                        // goes UP to Target Bottom
                                        // Actually easier: Start at Target Bottom, End at Text Top

                                        val textTopY =
                                                targetRect.bottom + 60.dp.toPx() // Estimated gap

                                        startX = size.width / 2f // Text is centered
                                        startY = textTopY

                                        endX = targetRect.center.x
                                        endY =
                                                targetRect.bottom +
                                                        8.dp.toPx() // Little gap from target

                                        controlX = (startX + endX) / 2
                                        controlY = startY - 20.dp.toPx() // Curve up
                                } else {
                                        // Text is ABOVE. Arrow starts at Text Bottom and goes DOWN
                                        // to Target Top

                                        val textBottomY = targetRect.top - 60.dp.toPx()

                                        startX = size.width / 2f
                                        startY = textBottomY

                                        endX = targetRect.center.x
                                        endY = targetRect.top - 8.dp.toPx()

                                        controlX = (startX + endX) / 2
                                        controlY = startY + 20.dp.toPx() // Curve down
                                }

                                val path =
                                        Path().apply {
                                                moveTo(startX, startY)
                                                quadraticBezierTo(controlX, controlY, endX, endY)
                                        }

                                drawPath(
                                        path = path,
                                        color = arrowColor,
                                        style =
                                                androidx.compose.ui.graphics.drawscope.Stroke(
                                                        width = strokeWidth,
                                                        cap =
                                                                androidx.compose.ui.graphics
                                                                        .StrokeCap.Round
                                                )
                                )

                                // Draw Arrowhead
                                val arrowHeadSize = 8.dp.toPx()
                                val angle = kotlin.math.atan2(endY - controlY, endX - controlX)
                                val arrowPath =
                                        Path().apply {
                                                moveTo(endX, endY)
                                                lineTo(
                                                        endX -
                                                                arrowHeadSize *
                                                                        kotlin.math
                                                                                .cos(
                                                                                        angle -
                                                                                                kotlin.math
                                                                                                        .PI /
                                                                                                        6
                                                                                )
                                                                                .toFloat(),
                                                        endY -
                                                                arrowHeadSize *
                                                                        kotlin.math
                                                                                .sin(
                                                                                        angle -
                                                                                                kotlin.math
                                                                                                        .PI /
                                                                                                        6
                                                                                )
                                                                                .toFloat()
                                                )
                                                moveTo(endX, endY)
                                                lineTo(
                                                        endX -
                                                                arrowHeadSize *
                                                                        kotlin.math
                                                                                .cos(
                                                                                        angle +
                                                                                                kotlin.math
                                                                                                        .PI /
                                                                                                        6
                                                                                )
                                                                                .toFloat(),
                                                        endY -
                                                                arrowHeadSize *
                                                                        kotlin.math
                                                                                .sin(
                                                                                        angle +
                                                                                                kotlin.math
                                                                                                        .PI /
                                                                                                        6
                                                                                )
                                                                                .toFloat()
                                                )
                                        }
                                drawPath(
                                        path = arrowPath,
                                        color = arrowColor,
                                        style =
                                                androidx.compose.ui.graphics.drawscope.Stroke(
                                                        width = strokeWidth,
                                                        cap =
                                                                androidx.compose.ui.graphics
                                                                        .StrokeCap.Round
                                                )
                                )
                        }
                }

                // Text Content
                Column(
                        modifier =
                                Modifier.align(
                                                if (isTargetInTopHalf) Alignment.TopCenter
                                                else Alignment.BottomCenter
                                        )
                                        .padding(
                                                top =
                                                        if (isTargetInTopHalf && targetRect != null)
                                                                with(density) {
                                                                        targetRect.bottom.toDp() +
                                                                                64.dp
                                                                }
                                                        else 64.dp,
                                                bottom =
                                                        if (!isTargetInTopHalf && targetRect != null
                                                        )
                                                                with(density) {
                                                                        (screenHeightPx -
                                                                                        targetRect
                                                                                                .top)
                                                                                .toDp() + 64.dp
                                                                } // Padding from bottom to reach
                                                        // above target
                                                        else 64.dp
                                        )
                                        .fillMaxWidth()
                                        .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        FloatingCoachMarkContent(
                                step = step,
                                currentStep = currentStep,
                                totalSteps = totalSteps,
                                onNext = onNext,
                                onBack = onBack,
                                onSkip = onSkip
                        )
                }
        }
}

@Composable
private fun FloatingCoachMarkContent(
        step: OnboardingStep,
        currentStep: Int,
        totalSteps: Int,
        onNext: () -> Unit,
        onBack: () -> Unit,
        onSkip: () -> Unit
) {
        val enterTransition = fadeIn() + scaleIn(initialScale = 0.9f)
        val exitTransition = fadeOut() + scaleOut(targetScale = 0.9f)

        AnimatedVisibility(visible = true, enter = enterTransition, exit = exitTransition) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Title
                        Text(
                                text = step.title,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Description
                        Text(
                                text = step.description,
                                fontSize = 16.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center,
                                lineHeight = 24.sp,
                                modifier = Modifier.fillMaxWidth()
                        )

                        // Interaction Hint
                        if (step.interactionHint != null) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier =
                                                Modifier.background(
                                                                KavachPurple.copy(alpha = 0.3f),
                                                                RoundedCornerShape(20.dp)
                                                        )
                                                        .padding(
                                                                horizontal = 12.dp,
                                                                vertical = 6.dp
                                                        )
                                ) {
                                        Text(text = "💡", fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                                text = step.interactionHint,
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Buttons
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                        if (step.showSkip) Arrangement.SpaceBetween
                                        else Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                if (step.showSkip) {
                                        TextButton(
                                                onClick = onSkip,
                                                colors =
                                                        ButtonDefaults.textButtonColors(
                                                                contentColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.7f
                                                                        )
                                                        )
                                        ) { Text("Skip") }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (currentStep > 0) {
                                                TextButton(
                                                        onClick = onBack,
                                                        colors =
                                                                ButtonDefaults.textButtonColors(
                                                                        contentColor = Color.White
                                                                )
                                                ) { Text("Back", fontWeight = FontWeight.SemiBold) }
                                                Spacer(modifier = Modifier.width(16.dp))
                                        }

                                        Button(
                                                onClick = onNext,
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor = KavachPurple,
                                                                contentColor = Color.White
                                                        ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.height(48.dp)
                                        ) {
                                                Text(
                                                        text =
                                                                if (step.isLastStep) "Get Started"
                                                                else "Next",
                                                        fontWeight = FontWeight.Bold,
                                                        modifier =
                                                                Modifier.padding(horizontal = 16.dp)
                                                )
                                        }
                                }
                        }

                        // Step Indicator dots (subtle)
                        if (totalSteps > 1) {
                                Spacer(modifier = Modifier.height(24.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        repeat(totalSteps) { index ->
                                                Box(
                                                        modifier =
                                                                Modifier.size(8.dp)
                                                                        .background(
                                                                                color =
                                                                                        if (index ==
                                                                                                        currentStep
                                                                                        )
                                                                                                KavachPurple
                                                                                        else
                                                                                                Color.White
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.3f
                                                                                                        ),
                                                                                shape =
                                                                                        androidx.compose
                                                                                                .foundation
                                                                                                .shape
                                                                                                .CircleShape
                                                                        )
                                                )
                                        }
                                }
                        }
                }
        }
}

/** Dark overlay with a cutout spotlight on the target element */
@Composable
private fun SpotlightOverlay(spotlightTarget: SpotlightTarget?) {
        val alpha by
                animateFloatAsState(
                        targetValue = 0.85f,
                        animationSpec = tween(durationMillis = 300),
                        label = "spotlight_alpha"
                )

        Canvas(
                modifier =
                        Modifier.fillMaxSize().graphicsLayer {
                                compositingStrategy =
                                        androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                        }
        ) {
                val canvasSize = size

                // Draw dark overlay
                drawRect(color = Color.Black.copy(alpha = alpha), size = canvasSize)

                // Cut out spotlight if there's a target
                when (spotlightTarget) {
                        is SpotlightTarget.Bounds -> {
                                val rect = spotlightTarget.rect
                                val shape = spotlightTarget.shape

                                when (shape) {
                                        is SpotlightShape.Circle -> {
                                                val center =
                                                        Offset(
                                                                rect.left + rect.width / 2,
                                                                rect.top + rect.height / 2
                                                        )
                                                val radius = shape.radius.toPx()

                                                drawCircle(
                                                        color = Color.Transparent,
                                                        radius = radius,
                                                        center = center,
                                                        blendMode = BlendMode.Clear
                                                )

                                                // Add glowing border
                                                drawCircle(
                                                        color = KavachPurple.copy(alpha = 0.5f),
                                                        radius = radius + 4.dp.toPx(),
                                                        center = center,
                                                        style =
                                                                androidx.compose.ui.graphics
                                                                        .drawscope.Stroke(
                                                                        width = 3.dp.toPx()
                                                                )
                                                )
                                        }
                                        is SpotlightShape.RoundedRectangle -> {
                                                val path =
                                                        Path().apply {
                                                                addRoundRect(
                                                                        androidx.compose.ui.geometry
                                                                                .RoundRect(
                                                                                        rect = rect,
                                                                                        cornerRadius =
                                                                                                androidx.compose
                                                                                                        .ui
                                                                                                        .geometry
                                                                                                        .CornerRadius(
                                                                                                                shape.cornerRadius
                                                                                                                        .toPx()
                                                                                                        )
                                                                                )
                                                                )
                                                        }

                                                drawPath(
                                                        path = path,
                                                        color = Color.Transparent,
                                                        blendMode = BlendMode.Clear
                                                )

                                                // Add glowing border
                                                drawPath(
                                                        path = path,
                                                        color = KavachPurple.copy(alpha = 0.5f),
                                                        style =
                                                                androidx.compose.ui.graphics
                                                                        .drawscope.Stroke(
                                                                        width = 3.dp.toPx()
                                                                )
                                                )
                                        }
                                }
                        }
                        SpotlightTarget.None, null -> {
                                // No spotlight, just dark overlay
                        }
                }
        }
}

/** Floating card with onboarding information and navigation */
@Composable
private fun CoachMarkCard(
        step: OnboardingStep,
        currentStep: Int,
        totalSteps: Int,
        onNext: () -> Unit,
        onSkip: () -> Unit,
        modifier: Modifier = Modifier
) {
        val enterTransition =
                slideInVertically(
                        initialOffsetY = { it },
                        animationSpec =
                                spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                )
                ) + fadeIn()

        val exitTransition =
                slideOutVertically(targetOffsetY = { it }, animationSpec = tween(300)) + fadeOut()

        AnimatedVisibility(
                visible = true,
                enter = enterTransition,
                exit = exitTransition,
                modifier = modifier
        ) {
                Surface(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF1A1A2E).copy(alpha = 0.95f),
                        tonalElevation = 8.dp
                ) {
                        Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                // Step indicator
                                if (totalSteps > 1 && !step.isLastStep) {
                                        Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                        ) {
                                                Text(
                                                        text = "${currentStep + 1}/$totalSteps",
                                                        fontSize = 14.sp,
                                                        color = KavachPurple,
                                                        fontWeight = FontWeight.Medium
                                                )

                                                // Progress dots
                                                Row(
                                                        horizontalArrangement =
                                                                Arrangement.spacedBy(6.dp)
                                                ) {
                                                        repeat(totalSteps) { index ->
                                                                Box(
                                                                        modifier =
                                                                                Modifier.size(
                                                                                                width =
                                                                                                        if (index ==
                                                                                                                        currentStep
                                                                                                        )
                                                                                                                24.dp
                                                                                                        else
                                                                                                                8.dp,
                                                                                                height =
                                                                                                        8.dp
                                                                                        )
                                                                                        .animateContentSize()
                                                                                        .background(
                                                                                                color =
                                                                                                        if (index ==
                                                                                                                        currentStep
                                                                                                        )
                                                                                                                KavachPurple
                                                                                                        else
                                                                                                                KavachPurple
                                                                                                                        .copy(
                                                                                                                                alpha =
                                                                                                                                        0.3f
                                                                                                                        ),
                                                                                                shape =
                                                                                                        RoundedCornerShape(
                                                                                                                4.dp
                                                                                                        )
                                                                                        )
                                                                )
                                                        }
                                                }
                                        }

                                        Spacer(modifier = Modifier.height(20.dp))
                                }

                                // Title
                                Text(
                                        text = step.title,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Description
                                Text(
                                        text = step.description,
                                        fontSize = 15.sp,
                                        color = Color.White.copy(alpha = 0.8f),
                                        textAlign = TextAlign.Center,
                                        lineHeight = 22.sp,
                                        modifier = Modifier.fillMaxWidth()
                                )

                                // Interaction hint
                                if (step.interactionHint != null) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Surface(
                                                color = KavachPurple.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(12.dp)
                                        ) {
                                                Text(
                                                        text = "💡 ${step.interactionHint}",
                                                        fontSize = 13.sp,
                                                        color = KavachPurple,
                                                        fontWeight = FontWeight.Medium,
                                                        modifier =
                                                                Modifier.padding(
                                                                        horizontal = 12.dp,
                                                                        vertical = 8.dp
                                                                )
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Buttons
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement =
                                                if (step.showSkip) Arrangement.SpaceBetween
                                                else Arrangement.Center
                                ) {
                                        if (step.showSkip) {
                                                TextButton(
                                                        onClick = onSkip,
                                                        colors =
                                                                ButtonDefaults.textButtonColors(
                                                                        contentColor =
                                                                                Color.White.copy(
                                                                                        alpha = 0.6f
                                                                                )
                                                                )
                                                ) { Text("Skip", fontSize = 16.sp) }
                                        }

                                        Button(
                                                onClick = onNext,
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor = KavachPurple,
                                                                contentColor = Color.White
                                                        ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.widthIn(min = 120.dp)
                                        ) {
                                                Text(
                                                        text =
                                                                if (step.isLastStep) "Get Started"
                                                                else "Next",
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier =
                                                                Modifier.padding(
                                                                        vertical = 4.dp,
                                                                        horizontal = 8.dp
                                                                )
                                                )
                                        }
                                }
                        }
                }
        }
}
