package com.example.kavach.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DoNotDisturb
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachError
import com.example.kavach.ui.theme.KavachGlassGradient
import com.example.kavach.ui.theme.KavachGreen
import com.example.kavach.ui.theme.KavachPurple

data class RuleInfo(
        val title: String,
        val description: String? = null,
        val enabledText: String? = null,
        val disabledText: String? = null
)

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
fun KavachSettingsItem(
        icon: ImageVector? = null,
        title: String,
        subtitle: String? = null,
        onClick: (() -> Unit)? = null,
        onInfoClick: (() -> Unit)? = null,
        action: @Composable (() -> Unit)? = null,
        isDestructive: Boolean = false
) {
        Row(
                modifier =
                        Modifier.fillMaxWidth()
                                .then(
                                        if (onClick != null) Modifier.clickable(onClick = onClick)
                                        else Modifier
                                )
                                .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
        ) {
                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                ) {
                        // Icon Box
                        if (icon != null) {
                                Box(
                                        modifier =
                                                Modifier.size(48.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(
                                                                if (isDestructive)
                                                                        KavachError.copy(
                                                                                alpha = 0.15f
                                                                        )
                                                                else Color.White.copy(alpha = 0.08f)
                                                        ),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint =
                                                        if (isDestructive) KavachError
                                                        else Color.White,
                                                modifier = Modifier.size(24.dp)
                                        )
                                }

                                Spacer(modifier = Modifier.width(16.dp))
                        }

                        // Texts
                        Column {
                                Text(
                                        text = title,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDestructive) KavachError else Color.White
                                )
                                if (subtitle != null) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                                text = subtitle,
                                                fontSize = 13.sp,
                                                color = Color.White.copy(alpha = 0.5f),
                                                lineHeight = 18.sp
                                        )
                                }
                        }
                }

                if (onInfoClick != null) {
                        IconButton(onClick = onInfoClick) {
                                Icon(
                                        imageVector =
                                                androidx.compose.material.icons.Icons.Default.Info,
                                        contentDescription = "Info",
                                        tint = Color.White.copy(alpha = 0.3f),
                                        modifier = Modifier.size(20.dp)
                                )
                        }
                }

                if (action != null) {
                        Box(modifier = Modifier.padding(start = 16.dp)) { action() }
                }
        }
}

@Composable
fun KavachSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean = true) {
        val haptic = LocalHapticFeedback.current

        Switch(
                checked = checked,
                onCheckedChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCheckedChange(it)
                },
                enabled = enabled,
                colors =
                        SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = KavachPurple,
                                checkedBorderColor = Color.Transparent,
                                uncheckedThumbColor = Color.White.copy(alpha = 0.6f),
                                uncheckedTrackColor = Color.Black.copy(alpha = 0.3f),
                                uncheckedBorderColor = Color.White.copy(alpha = 0.2f),
                                // Disabled colors
                                disabledCheckedThumbColor = Color.White.copy(alpha = 0.6f),
                                disabledCheckedTrackColor = KavachPurple.copy(alpha = 0.5f),
                                disabledUncheckedThumbColor = Color.White.copy(alpha = 0.4f),
                                disabledUncheckedTrackColor = Color.Black.copy(alpha = 0.2f)
                        ),
                modifier = Modifier.scale(0.9f)
        )
}

@Composable
fun KavachSlider(
        value: Float,
        onValueChange: (Float) -> Unit,
        valueRange: ClosedFloatingPointRange<Float>,
        steps: Int = 0,
        enabled: Boolean = true,
        onValueChangeFinished: (() -> Unit)? = null
) {
        val interactionSource = remember { MutableInteractionSource() }

        Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps,
                enabled = enabled,
                onValueChangeFinished = onValueChangeFinished,
                interactionSource = interactionSource,
                colors =
                        SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = KavachPurple,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                                activeTickColor = Color.Transparent,
                                inactiveTickColor = Color.White.copy(alpha = 0.2f)
                        ),
                modifier = Modifier.height(20.dp)
        )
}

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
