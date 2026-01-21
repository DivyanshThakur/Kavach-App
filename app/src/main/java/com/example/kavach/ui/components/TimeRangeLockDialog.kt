package com.example.kavach.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.ui.components.shared.KavachDialog
import com.example.kavach.ui.components.shared.KavachPrimaryButton
import com.example.kavach.ui.components.shared.KavachSecondaryButton
import com.example.kavach.ui.theme.KavachPurple
import com.example.kavach.util.KavachPreferences.TimeRangeConfig
import java.util.Calendar

private val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
private val dayValues =
        listOf(
                Calendar.SUNDAY,
                Calendar.MONDAY,
                Calendar.TUESDAY,
                Calendar.WEDNESDAY,
                Calendar.THURSDAY,
                Calendar.FRIDAY,
                Calendar.SATURDAY
        )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeRangeLockDialog(
        onDismiss: () -> Unit,
        onConfirm: (TimeRangeConfig) -> Unit,
        initialConfig: TimeRangeConfig? = null
) {
        val haptic = LocalHapticFeedback.current

        // State
        var startHour by remember { mutableIntStateOf(initialConfig?.startHour ?: 9) }
        var startMinute by remember { mutableIntStateOf(initialConfig?.startMinute ?: 0) }
        var endHour by remember { mutableIntStateOf(initialConfig?.endHour ?: 17) }
        var endMinute by remember { mutableIntStateOf(initialConfig?.endMinute ?: 0) }
        var activeDays by remember {
                mutableStateOf(
                        initialConfig?.activeDays
                                ?: setOf(
                                        Calendar.MONDAY,
                                        Calendar.TUESDAY,
                                        Calendar.WEDNESDAY,
                                        Calendar.THURSDAY,
                                        Calendar.FRIDAY
                                )
                )
        }

        var showStartTimePicker by remember { mutableStateOf(false) }
        var showEndTimePicker by remember { mutableStateOf(false) }

        val startTimePickerState =
                rememberTimePickerState(
                        initialHour = startHour,
                        initialMinute = startMinute,
                        is24Hour = false
                )

        val endTimePickerState =
                rememberTimePickerState(
                        initialHour = endHour,
                        initialMinute = endMinute,
                        is24Hour = false
                )

        KavachDialog(onDismissRequest = onDismiss) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                                text = "Time Range Lock",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                                text = "Blocker will be active during this time window",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Time Selection
                        Text(
                                text = "Active Hours",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                // Start Time
                                TimeChip(
                                        label = "From",
                                        hour = startHour,
                                        minute = startMinute,
                                        onClick = { showStartTimePicker = true }
                                )

                                Text(
                                        text = "→",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 20.sp
                                )

                                // End Time
                                TimeChip(
                                        label = "To",
                                        hour = endHour,
                                        minute = endMinute,
                                        onClick = { showEndTimePicker = true }
                                )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Day Selection
                        Text(
                                text = "Active Days",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                                dayNames.forEachIndexed { index, name ->
                                        val dayValue = dayValues[index]
                                        val isSelected = dayValue in activeDays

                                        DayChip(
                                                name = name,
                                                isSelected = isSelected,
                                                onClick = {
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.TextHandleMove
                                                        )
                                                        activeDays =
                                                                if (isSelected) {
                                                                        activeDays - dayValue
                                                                } else {
                                                                        activeDays + dayValue
                                                                }
                                                }
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Summary
                        val summaryText =
                                buildScheduleSummary(
                                        startHour,
                                        startMinute,
                                        endHour,
                                        endMinute,
                                        activeDays
                                )
                        Surface(
                                color = Color.White.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(12.dp)
                        ) {
                                Text(
                                        text = summaryText,
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                                )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Confirm Button
                        KavachPrimaryButton(
                                text = "Activate Lock",
                                onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onConfirm(
                                                TimeRangeConfig(
                                                        startHour = startHour,
                                                        startMinute = startMinute,
                                                        endHour = endHour,
                                                        endMinute = endMinute,
                                                        activeDays = activeDays
                                                )
                                        )
                                },
                                enabled = activeDays.isNotEmpty()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        KavachSecondaryButton(text = "Cancel", onClick = onDismiss)
                }

                // Start Time Picker Dialog
                if (showStartTimePicker) {
                        TimePickerDialog(
                                onDismiss = { showStartTimePicker = false },
                                onConfirm = {
                                        startHour = startTimePickerState.hour
                                        startMinute = startTimePickerState.minute
                                        showStartTimePicker = false
                                },
                                state = startTimePickerState
                        )
                }

                // End Time Picker Dialog
                if (showEndTimePicker) {
                        TimePickerDialog(
                                onDismiss = { showEndTimePicker = false },
                                onConfirm = {
                                        endHour = endTimePickerState.hour
                                        endMinute = endTimePickerState.minute
                                        showEndTimePicker = false
                                },
                                state = endTimePickerState
                        )
                }
        }
}

@Composable
private fun TimeChip(label: String, hour: Int, minute: Int, onClick: () -> Unit) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = label, fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                        modifier =
                                Modifier.clip(RoundedCornerShape(12.dp))
                                        .clickable(onClick = onClick),
                        color = KavachPurple.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, KavachPurple.copy(alpha = 0.3f))
                ) {
                        Text(
                                text = formatTime(hour, minute),
                                color = KavachPurple,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                        )
                }
        }
}

@Composable
private fun DayChip(name: String, isSelected: Boolean, onClick: () -> Unit) {
        Surface(
                modifier =
                        Modifier.size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onClick),
                color = if (isSelected) KavachPurple else Color.Transparent,
                shape = RoundedCornerShape(8.dp),
                border =
                        BorderStroke(
                                1.dp,
                                if (isSelected) KavachPurple else Color.White.copy(alpha = 0.3f)
                        )
        ) {
                Box(contentAlignment = Alignment.Center) {
                        Text(
                                text = name.take(1),
                                color =
                                        if (isSelected) Color.White
                                        else Color.White.copy(alpha = 0.5f),
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(onDismiss: () -> Unit, onConfirm: () -> Unit, state: TimePickerState) {
        AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = Color(0xFF16213e),
                title = { Text("Select Time", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                        TimePicker(
                                state = state,
                                colors =
                                        TimePickerDefaults.colors(
                                                clockDialColor = Color.White.copy(alpha = 0.1f),
                                                clockDialSelectedContentColor = Color.White,
                                                clockDialUnselectedContentColor =
                                                        Color.White.copy(alpha = 0.7f),
                                                selectorColor = KavachPurple,
                                                containerColor = Color.Transparent,
                                                periodSelectorBorderColor =
                                                        KavachPurple.copy(alpha = 0.5f),
                                                periodSelectorSelectedContainerColor = KavachPurple,
                                                periodSelectorUnselectedContainerColor =
                                                        Color.Transparent,
                                                periodSelectorSelectedContentColor = Color.White,
                                                periodSelectorUnselectedContentColor =
                                                        Color.White.copy(alpha = 0.7f),
                                                timeSelectorSelectedContainerColor = KavachPurple,
                                                timeSelectorUnselectedContainerColor =
                                                        Color.White.copy(alpha = 0.1f),
                                                timeSelectorSelectedContentColor = Color.White,
                                                timeSelectorUnselectedContentColor =
                                                        Color.White.copy(alpha = 0.7f)
                                        )
                        )
                },
                confirmButton = {
                        TextButton(onClick = onConfirm) { Text("OK", color = KavachPurple) }
                },
                dismissButton = {
                        TextButton(onClick = onDismiss) {
                                Text("Cancel", color = Color.White.copy(alpha = 0.7f))
                        }
                }
        )
}

private fun formatTime(hour: Int, minute: Int): String {
        val period = if (hour < 12) "AM" else "PM"
        val displayHour =
                when {
                        hour == 0 -> 12
                        hour > 12 -> hour - 12
                        else -> hour
                }
        return String.format("%d:%02d %s", displayHour, minute, period)
}

private fun buildScheduleSummary(
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        activeDays: Set<Int>
): String {
        if (activeDays.isEmpty()) {
                return "Select at least one day"
        }

        val daysText =
                when {
                        activeDays.size == 7 -> "Every day"
                        activeDays == setOf(Calendar.SATURDAY, Calendar.SUNDAY) -> "Weekends"
                        activeDays ==
                                setOf(
                                        Calendar.MONDAY,
                                        Calendar.TUESDAY,
                                        Calendar.WEDNESDAY,
                                        Calendar.THURSDAY,
                                        Calendar.FRIDAY
                                ) -> "Weekdays"
                        else -> {
                                val sortedDays = activeDays.sorted()
                                sortedDays.joinToString(", ") { day ->
                                        dayNames[dayValues.indexOf(day)]
                                }
                        }
                }

        val startTime = formatTime(startHour, startMinute)
        val endTime = formatTime(endHour, endMinute)

        return "Blocker active from $startTime to $endTime on $daysText"
}
