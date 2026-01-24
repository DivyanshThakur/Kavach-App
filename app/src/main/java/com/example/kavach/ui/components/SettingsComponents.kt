package com.example.kavach.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.ui.theme.KavachError
import com.example.kavach.ui.theme.KavachPurple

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
fun KavachInfoDialog(title: String, description: String, onDismiss: () -> Unit) {
        AlertDialog(
                onDismissRequest = onDismiss,
                title = {
                        Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                color = KavachPurple,
                                fontWeight = FontWeight.Bold
                        )
                },
                text = {
                        Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f),
                                lineHeight = 24.sp
                        )
                },
                confirmButton = {
                        TextButton(onClick = onDismiss) {
                                Text(
                                        text = "Got it",
                                        color = KavachPurple,
                                        fontWeight = FontWeight.SemiBold
                                )
                        }
                },
                containerColor = Color(0xFF1E1E1E),
                textContentColor = Color.White,
                titleContentColor = KavachPurple,
                shape = RoundedCornerShape(24.dp),
                modifier =
                        Modifier.border(
                                1.dp,
                                Color.White.copy(alpha = 0.1f),
                                RoundedCornerShape(24.dp)
                        )
        )
}
