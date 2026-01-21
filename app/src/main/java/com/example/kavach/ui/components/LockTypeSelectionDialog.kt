package com.example.kavach.ui.components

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
import com.example.kavach.ui.components.shared.KavachDialog
import com.example.kavach.ui.components.shared.KavachOptionCard
import com.example.kavach.ui.components.shared.KavachSecondaryButton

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

        KavachDialog(onDismissRequest = onDismiss) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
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
                                KavachOptionCard(
                                        title = option.title,
                                        description = option.description,
                                        icon = option.icon,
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

                        KavachSecondaryButton(text = "Cancel", onClick = onDismiss)
                }
        }
}
