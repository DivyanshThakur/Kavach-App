package com.kavach.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kavach.app.ui.theme.KavachError
import com.kavach.app.ui.theme.KavachPurple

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

/**
 * A compact rule item for the Rules screen.
 * - Single row: Title (left, single line) + Action (right)
 * - Long-press to show info dialog
 * - Minimal vertical padding
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KavachCompactRuleItem(
        title: String,
        checked: Boolean,
        enabled: Boolean = true,
        switchEnabled: Boolean = enabled,
        onCheckedChange: (Boolean) -> Unit,
        onLongPress: () -> Unit,
        onClick: () -> Unit = {},
        onDisabledClick: () -> Unit = {},
        switchModifier: Modifier = Modifier,
        isPremium: Boolean = false
) {
        val haptic = LocalHapticFeedback.current

        Row(
                modifier =
                        Modifier.fillMaxWidth()
                                .combinedClickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication =
                                                if (!enabled) LocalIndication.current else null,
                                        onClick = {
                                                if (enabled) {
                                                        onClick()
                                                } else {
                                                        onDisabledClick()
                                                }
                                        },
                                        onLongClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                onLongPress()
                                        }
                                )
                                .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
        ) {
                Row(
                        modifier = Modifier.weight(1f).padding(end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                        Text(
                                text = title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                        )

                        if (isPremium) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = "Premium Feature",
                                        tint = Color(0xFFFFD700), // Gold color
                                        modifier = Modifier.size(20.dp)
                                )
                        }
                }

                KavachSwitch(
                        checked = checked,
                        enabled = switchEnabled,
                        onCheckedChange = onCheckedChange,
                        modifier = switchModifier
                )
        }
}

/**
 * A compact configurable item (no toggle, just an action button).
 * - Single row: Title (left) + Action button (right)
 * - Long-press to show info dialog
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KavachCompactConfigItem(title: String, onActionClick: () -> Unit, onLongPress: () -> Unit) {
        val haptic = LocalHapticFeedback.current

        Row(
                modifier =
                        Modifier.fillMaxWidth()
                                .combinedClickable(
                                        onClick = onActionClick,
                                        onLongClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                onLongPress()
                                        }
                                )
                                .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
        ) {
                Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.weight(1f).padding(end = 16.dp)
                )

                Box(
                        modifier =
                                Modifier.size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(KavachPurple.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                ) {
                        Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configure",
                                tint = KavachPurple,
                                modifier = Modifier.size(18.dp)
                        )
                }
        }
}

@Composable
fun KavachSwitch(
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        enabled: Boolean = true,
        modifier: Modifier = Modifier
) {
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
                modifier = modifier.scale(0.9f) // Apply passed modifier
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
