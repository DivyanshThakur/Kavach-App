package com.example.kavach.ui.components.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachBlueMedium
import com.example.kavach.ui.theme.KavachPurple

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
        isSelected: Boolean = false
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
                                Text(
                                        text = title,
                                        color = if (isSelected) Color.White else Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                )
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
