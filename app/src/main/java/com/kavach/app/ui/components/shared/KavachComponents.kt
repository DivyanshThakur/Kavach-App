package com.kavach.app.ui.components.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DoNotDisturb
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kavach.app.ui.theme.KavachBlueDark
import com.kavach.app.ui.theme.KavachBlueMedium
import com.kavach.app.ui.theme.KavachError
import com.kavach.app.ui.theme.KavachGlassGradient
import com.kavach.app.ui.theme.KavachGreen
import com.kavach.app.ui.theme.KavachPurple

/** Data class for rule info dialogs. */
data class RuleInfo(
        val title: String,
        val description: String? = null,
        val enabledText: String? = null,
        val disabledText: String? = null,
        val details: List<Pair<String, String>>? = null
)

/** A glass-morphism styled card container. */
@Composable
fun KavachGlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
        Column(
                modifier =
                        modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                        Brush.verticalGradient(
                                                colors =
                                                        listOf(
                                                                Color.White.copy(alpha = 0.08f),
                                                                Color.White.copy(alpha = 0.03f)
                                                        )
                                        )
                                )
                                .border(
                                        BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                        RoundedCornerShape(24.dp)
                                )
                                .padding(20.dp)
        ) { content() }
}

@Composable
fun KavachDialog(onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
        Dialog(onDismissRequest = onDismissRequest) {
                Column(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                                Brush.verticalGradient(
                                                        colors =
                                                                listOf(
                                                                        KavachBlueDark,
                                                                        KavachBlueMedium
                                                                )
                                                )
                                        )
                                        .border(
                                                BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                                RoundedCornerShape(24.dp)
                                        )
                                        .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        content = content
                )
        }
}

@Composable
fun KavachPrimaryButton(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true
) {
        val haptic = LocalHapticFeedback.current
        Button(
                onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onClick()
                },
                enabled = enabled,
                colors =
                        ButtonDefaults.buttonColors(
                                containerColor = KavachPurple,
                                disabledContainerColor = KavachPurple.copy(alpha = 0.3f),
                                contentColor = Color.White,
                                disabledContentColor = Color.White.copy(alpha = 0.5f)
                        ),
                modifier = modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                elevation =
                        ButtonDefaults.buttonElevation(
                                defaultElevation = 8.dp,
                                pressedElevation = 2.dp
                        )
        ) { Text(text = text, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun KavachSecondaryButton(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        isOutlined: Boolean = false
) {
        if (isOutlined) {
                OutlinedButton(
                        onClick = onClick,
                        modifier = modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        colors =
                                ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color.White.copy(alpha = 0.7f)
                                )
                ) { Text(text = text, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
        } else {
                TextButton(
                        onClick = onClick,
                        modifier = modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                ) { Text(text = text, color = Color.White.copy(alpha = 0.5f), fontSize = 16.sp) }
        }
}

@Composable
fun KavachIconBox(
        icon: ImageVector,
        modifier: Modifier = Modifier,
        contentDescription: String? = null,
        tint: Color = KavachPurple,
        containerColor: Color = KavachPurple.copy(alpha = 0.2f),
        iconSize: androidx.compose.ui.unit.Dp = 32.dp,
        boxSize: androidx.compose.ui.unit.Dp = 64.dp,
        shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp)
) {
        Box(
                modifier = modifier.size(boxSize).clip(shape).background(containerColor),
                contentAlignment = Alignment.Center
        ) {
                Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        tint = tint,
                        modifier = Modifier.size(iconSize)
                )
        }
}

@Composable
fun KavachOptionCard(
        title: String,
        description: String,
        icon: ImageVector,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        isSelected: Boolean = false,
        isPremium: Boolean = false
) {
        Surface(
                modifier =
                        modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onClick),
                color = if (isSelected) KavachPurple else Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(16.dp),
                border =
                        BorderStroke(
                                1.dp,
                                if (isSelected) KavachPurple else Color.White.copy(alpha = 0.1f)
                        )
        ) {
                Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                        KavachIconBox(
                                icon = icon,
                                tint = if (isSelected) Color.White else KavachPurple,
                                containerColor =
                                        if (isSelected) Color.White.copy(alpha = 0.2f)
                                        else KavachPurple.copy(alpha = 0.2f),
                                boxSize = 48.dp,
                                iconSize = 24.dp,
                                shape = CircleShape
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                                text = title,
                                                color =
                                                        if (isSelected) Color.White
                                                        else Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.SemiBold
                                        )
                                        if (isPremium) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                        imageVector =
                                                                Icons.Default.WorkspacePremium,
                                                        contentDescription = "Premium Feature",
                                                        tint = Color(0xFFFFD700), // Gold color
                                                        modifier = Modifier.size(16.dp)
                                                )
                                        }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                        text = description,
                                        color =
                                                if (isSelected) Color.White.copy(alpha = 0.8f)
                                                else Color.White.copy(alpha = 0.6f),
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                )
                        }

                        Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint =
                                        if (isSelected) Color.White.copy(alpha = 0.8f)
                                        else Color.White.copy(alpha = 0.3f),
                                modifier = Modifier.size(20.dp)
                        )
                }
        }
}

/** A glass-morphism styled info dialog for displaying rule information. */
@Composable
fun KavachGlassInfoDialog(info: RuleInfo, onDismiss: () -> Unit) {
        Dialog(
                onDismissRequest = onDismiss,
                properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
                Box(
                        modifier =
                                Modifier.fillMaxWidth(0.9f)
                                        .background(
                                                brush = KavachGlassGradient,
                                                shape = RoundedCornerShape(32.dp)
                                        )
                                        .border(
                                                width = 1.dp,
                                                brush =
                                                        Brush.verticalGradient(
                                                                colors =
                                                                        listOf(
                                                                                Color.White.copy(
                                                                                        alpha = 0.2f
                                                                                ),
                                                                                Color.White.copy(
                                                                                        alpha =
                                                                                                0.05f
                                                                                )
                                                                        )
                                                        ),
                                                shape = RoundedCornerShape(32.dp)
                                        )
                                        .clip(RoundedCornerShape(32.dp))
                ) {
                        Column(
                                modifier =
                                        Modifier.background(KavachBlueDark.copy(alpha = 0.95f))
                                                .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                // Header Icon
                                Box(
                                        modifier =
                                                Modifier.size(48.dp)
                                                        .background(
                                                                color =
                                                                        KavachPurple.copy(
                                                                                alpha = 0.1f
                                                                        ),
                                                                shape = CircleShape
                                                        )
                                                        .border(
                                                                width = 1.dp,
                                                                color =
                                                                        KavachPurple.copy(
                                                                                alpha = 0.3f
                                                                        ),
                                                                shape = CircleShape
                                                        ),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Icon(
                                                imageVector = Icons.Outlined.Info,
                                                contentDescription = null,
                                                tint = KavachPurple,
                                                modifier = Modifier.size(24.dp)
                                        )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Title
                                Text(
                                        text = info.title,
                                        style =
                                                MaterialTheme.typography.titleLarge.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 0.5.sp
                                                ),
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // Content
                                Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                        // 1. Unified Description
                                        if (!info.description.isNullOrBlank()) {
                                                Text(
                                                        text = info.description,
                                                        style =
                                                                MaterialTheme.typography.bodyMedium
                                                                        .copy(
                                                                                lineHeight = 24.sp,
                                                                                letterSpacing =
                                                                                        0.2.sp
                                                                        ),
                                                        color = Color.White.copy(alpha = 0.8f),
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth()
                                                )
                                        }

                                        // 2. Enabled/Disabled Breakdown
                                        if (!info.enabledText.isNullOrBlank() &&
                                                        !info.disabledText.isNullOrBlank()
                                        ) {
                                                // Enabled State
                                                Row(
                                                        verticalAlignment = Alignment.Top,
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .background(
                                                                                color =
                                                                                        KavachGreen
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.1f
                                                                                                ),
                                                                                shape =
                                                                                        RoundedCornerShape(
                                                                                                12.dp
                                                                                        )
                                                                        )
                                                                        .border(
                                                                                width = 1.dp,
                                                                                color =
                                                                                        KavachGreen
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.2f
                                                                                                ),
                                                                                shape =
                                                                                        RoundedCornerShape(
                                                                                                12.dp
                                                                                        )
                                                                        )
                                                                        .padding(12.dp)
                                                ) {
                                                        Icon(
                                                                imageVector =
                                                                        Icons.Outlined.CheckCircle,
                                                                contentDescription = "Enabled",
                                                                tint = KavachGreen,
                                                                modifier =
                                                                        Modifier.size(20.dp)
                                                                                .offset(y = 2.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(12.dp))
                                                        Column {
                                                                Text(
                                                                        text = "When Enabled",
                                                                        style =
                                                                                MaterialTheme
                                                                                        .typography
                                                                                        .labelMedium
                                                                                        .copy(
                                                                                                fontWeight =
                                                                                                        FontWeight
                                                                                                                .Bold
                                                                                        ),
                                                                        color = KavachGreen
                                                                )
                                                                Spacer(
                                                                        modifier =
                                                                                Modifier.height(
                                                                                        4.dp
                                                                                )
                                                                )
                                                                Text(
                                                                        text = info.enabledText,
                                                                        style =
                                                                                MaterialTheme
                                                                                        .typography
                                                                                        .bodySmall
                                                                                        .copy(
                                                                                                lineHeight =
                                                                                                        18.sp
                                                                                        ),
                                                                        color =
                                                                                Color.White.copy(
                                                                                        alpha = 0.9f
                                                                                )
                                                                )
                                                        }
                                                }

                                                // Disabled State
                                                Row(
                                                        verticalAlignment = Alignment.Top,
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .background(
                                                                                color =
                                                                                        KavachError
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.1f
                                                                                                ),
                                                                                shape =
                                                                                        RoundedCornerShape(
                                                                                                12.dp
                                                                                        )
                                                                        )
                                                                        .border(
                                                                                width = 1.dp,
                                                                                color =
                                                                                        KavachError
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.2f
                                                                                                ),
                                                                                shape =
                                                                                        RoundedCornerShape(
                                                                                                12.dp
                                                                                        )
                                                                        )
                                                                        .padding(12.dp)
                                                ) {
                                                        Icon(
                                                                imageVector =
                                                                        Icons.Outlined.DoNotDisturb,
                                                                contentDescription = "Disabled",
                                                                tint = KavachError,
                                                                modifier =
                                                                        Modifier.size(20.dp)
                                                                                .offset(y = 2.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(12.dp))
                                                        Column {
                                                                Text(
                                                                        text = "When Disabled",
                                                                        style =
                                                                                MaterialTheme
                                                                                        .typography
                                                                                        .labelMedium
                                                                                        .copy(
                                                                                                fontWeight =
                                                                                                        FontWeight
                                                                                                                .Bold
                                                                                        ),
                                                                        color = KavachError
                                                                )
                                                                Spacer(
                                                                        modifier =
                                                                                Modifier.height(
                                                                                        4.dp
                                                                                )
                                                                )
                                                                Text(
                                                                        text = info.disabledText,
                                                                        style =
                                                                                MaterialTheme
                                                                                        .typography
                                                                                        .bodySmall
                                                                                        .copy(
                                                                                                lineHeight =
                                                                                                        18.sp
                                                                                        ),
                                                                        color =
                                                                                Color.White.copy(
                                                                                        alpha = 0.9f
                                                                                )
                                                                )
                                                        }
                                                }
                                        }

                                        // 3. Details List (e.g. for Battery Levels)
                                        if (!info.details.isNullOrEmpty()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                info.details.forEach { (label, value) ->
                                                        Row(
                                                                verticalAlignment =
                                                                        Alignment.CenterVertically,
                                                                modifier =
                                                                        Modifier.fillMaxWidth()
                                                                                .padding(
                                                                                        vertical =
                                                                                                4.dp
                                                                                )
                                                        ) {
                                                                // Label Badge
                                                                Box(
                                                                        modifier =
                                                                                Modifier.background(
                                                                                                color =
                                                                                                        KavachPurple
                                                                                                                .copy(
                                                                                                                        alpha =
                                                                                                                                0.2f
                                                                                                                ),
                                                                                                shape =
                                                                                                        RoundedCornerShape(
                                                                                                                8.dp
                                                                                                        )
                                                                                        )
                                                                                        .border(
                                                                                                width =
                                                                                                        1.dp,
                                                                                                color =
                                                                                                        KavachPurple
                                                                                                                .copy(
                                                                                                                        alpha =
                                                                                                                                0.3f
                                                                                                                ),
                                                                                                shape =
                                                                                                        RoundedCornerShape(
                                                                                                                8.dp
                                                                                                        )
                                                                                        )
                                                                                        .padding(
                                                                                                horizontal =
                                                                                                        12.dp,
                                                                                                vertical =
                                                                                                        6.dp
                                                                                        )
                                                                ) {
                                                                        Text(
                                                                                text = label,
                                                                                style =
                                                                                        MaterialTheme
                                                                                                .typography
                                                                                                .labelMedium
                                                                                                .copy(
                                                                                                        fontWeight =
                                                                                                                FontWeight
                                                                                                                        .Bold
                                                                                                ),
                                                                                color =
                                                                                        KavachPurple
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.9f
                                                                                                )
                                                                        )
                                                                }

                                                                Spacer(
                                                                        modifier =
                                                                                Modifier.width(
                                                                                        12.dp
                                                                                )
                                                                )

                                                                // Value Text
                                                                Text(
                                                                        text = value,
                                                                        style =
                                                                                MaterialTheme
                                                                                        .typography
                                                                                        .bodyMedium
                                                                                        .copy(
                                                                                                lineHeight =
                                                                                                        20.sp
                                                                                        ),
                                                                        color =
                                                                                Color.White.copy(
                                                                                        alpha = 0.8f
                                                                                ),
                                                                        modifier =
                                                                                Modifier.weight(1f)
                                                                )
                                                        }
                                                }
                                        }
                                }

                                Spacer(modifier = Modifier.height(32.dp))

                                // Action Button
                                Button(
                                        onClick = onDismiss,
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = KavachPurple,
                                                        contentColor = Color.White
                                                ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth().height(50.dp),
                                        elevation =
                                                ButtonDefaults.buttonElevation(
                                                        defaultElevation = 0.dp,
                                                        pressedElevation = 0.dp
                                                )
                                ) {
                                        Text(
                                                text = "Got it",
                                                style =
                                                        MaterialTheme.typography.labelLarge.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 16.sp
                                                        )
                                        )
                                }
                        }
                }
        }
}
