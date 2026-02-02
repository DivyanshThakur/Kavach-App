package com.kavach.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kavach.app.ui.components.shared.KavachDialog
import com.kavach.app.ui.components.shared.KavachOptionCard

enum class LockTypeOption(
        val title: String,
        val description: String,
        val icon: ImageVector,
        val typeKey: String,
        val isPremium: Boolean = false
) {
        NONE(
                title = "No Lock",
                description = "Can be disabled instantly (weakest)",
                icon = Icons.Default.LockOpen,
                typeKey = "NONE"
        ),
        TIMER(
                title = "Timer",
                description = "Cannot be bypassed until timer ends",
                icon = Icons.Default.Timer,
                typeKey = "TIMER"
        ),
        DELAY(
                title = "Delay Unlock",
                description = "Forces a wait. Canceling resets the delay.",
                icon = Icons.Default.HourglassEmpty,
                typeKey = "DELAY"
        ),
        RANDOM_TEXT(
                title = "Random Text",
                description = "Requires effort. Easy to fail when distracted.",
                icon = Icons.Default.Keyboard,
                typeKey = "RANDOM_TEXT",
                isPremium = true
        )
}

@Composable
fun LockTypeSelectionDialog(
        onDismiss: () -> Unit,
        onLockTypeSelected: (LockTypeOption) -> Unit,
        showNoLockOption: Boolean = true
) {
        val haptic = LocalHapticFeedback.current

        KavachDialog(onDismissRequest = onDismiss) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                                text = "Protect This Session",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                                text = "Stronger locks keep you focused when motivation drops",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Reordered: Timer -> Delay -> Random Text -> None
                        val allOptions =
                                listOf(
                                        LockTypeOption.TIMER,
                                        LockTypeOption.DELAY,
                                        LockTypeOption.RANDOM_TEXT,
                                        LockTypeOption.NONE
                                )

                        val options =
                                if (showNoLockOption) allOptions
                                else allOptions.filter { it != LockTypeOption.NONE }

                        options.forEach { option ->
                                KavachOptionCard(
                                        title = option.title,
                                        description = option.description,
                                        icon = option.icon,
                                        isPremium = option.isPremium,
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

                        TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                        text = "Skip Lock (Not Recommended)",
                                        color = Color.White.copy(alpha = 0.4f),
                                        fontSize = 14.sp
                                )
                        }
                }
        }
}
