package com.example.kavach.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.kavach.ui.theme.KavachPurple

enum class LockTypeOption(
        val title: String,
        val description: String,
        val icon: ImageVector,
        val typeKey: String
) {
        NONE(
                title = "No Lock",
                description = "Turn off blocker anytime",
                icon = Icons.Default.LockOpen,
                typeKey = "NONE"
        ),
        TIMER(
                title = "Timer",
                description = "Lock until a specific time or duration",
                icon = Icons.Default.Timer,
                typeKey = "TIMER"
        ),
        DELAY(
                title = "Delay Unlock",
                description = "Wait before you can turn off",
                icon = Icons.Default.HourglassEmpty,
                typeKey = "DELAY"
        ),
        RANDOM_TEXT(
                title = "Random Text",
                description = "Type a random text to unlock",
                icon = Icons.Default.Keyboard,
                typeKey = "RANDOM_TEXT"
        )
}

@Composable
fun LockTypeSelectionDialog(
        onDismiss: () -> Unit,
        onLockTypeSelected: (LockTypeOption) -> Unit,
        showNoLockOption: Boolean = true
) {
        val haptic = LocalHapticFeedback.current

        Dialog(onDismissRequest = onDismiss) {
                Column(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                                Brush.verticalGradient(
                                                        colors =
                                                                listOf(
                                                                        Color(0xFF1a1a2e),
                                                                        Color(0xFF16213e)
                                                                )
                                                )
                                        )
                                        .border(
                                                BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                                                RoundedCornerShape(24.dp)
                                        )
                                        .padding(24.dp)
                                        .verticalScroll(rememberScrollState())
                ) {
                        Text(
                                text = "Choose Lock Type",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                                text = "Select how you want to protect the blocker",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        val options =
                                if (showNoLockOption) LockTypeOption.entries
                                else LockTypeOption.entries.filter { it != LockTypeOption.NONE }

                        options.forEach { option ->
                                LockTypeCard(
                                        option = option,
                                        onClick = {
                                                haptic.performHapticFeedback(
                                                        HapticFeedbackType.LongPress
                                                )
                                                onLockTypeSelected(option)
                                        }
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(
                                onClick = onDismiss,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                        ) {
                                Text(
                                        "Cancel",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 16.sp
                                )
                        }
                }
        }
}

@Composable
private fun LockTypeCard(option: LockTypeOption, onClick: () -> Unit) {
        Surface(
                modifier =
                        Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onClick),
                color = Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
                Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                        // Icon
                        Box(
                                modifier =
                                        Modifier.size(48.dp)
                                                .clip(CircleShape)
                                                .background(KavachPurple.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                        ) {
                                Icon(
                                        imageVector = option.icon,
                                        contentDescription = null,
                                        tint = KavachPurple,
                                        modifier = Modifier.size(24.dp)
                                )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Text
                        Column(modifier = Modifier.weight(1f)) {
                                Text(
                                        text = option.title,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                        text = option.description,
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                )
                        }

                        // Arrow indicator
                        Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.3f),
                                modifier = Modifier.size(20.dp)
                        )
                }
        }
}
