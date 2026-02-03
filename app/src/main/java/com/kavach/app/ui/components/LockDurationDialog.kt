package com.kavach.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.kavach.app.ui.theme.KavachBlueDark
import com.kavach.app.ui.theme.KavachBlueMedium
import com.kavach.app.ui.theme.KavachPurple
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockDurationDialog(
        onDismiss: () -> Unit,
        onDurationSelected: (Long) -> Unit,
        isExtending: Boolean = false,
        currentLockEndTime: Long = 0L
) {
        val haptic = LocalHapticFeedback.current
        var selectedTab by remember { mutableIntStateOf(0) } // 0 = Slider, 1 = DatePicker
        val tabs = listOf("Duration", "Until Date")

        // Confirmation State
        var showConfirmation by remember { mutableStateOf(false) }
        var pendingDuration by remember { mutableLongStateOf(0L) }

        // Slider State
        var sliderPosition by remember { mutableFloatStateOf(0f) }

        val durationOptions = remember {
                listOf(
                        "15 Secs" to TimeUnit.SECONDS.toMillis(15),
                        "1 Min" to TimeUnit.MINUTES.toMillis(1),
                        "15 Mins" to TimeUnit.MINUTES.toMillis(15),
                        "30 Mins" to TimeUnit.MINUTES.toMillis(30),
                        "1 Hour" to TimeUnit.HOURS.toMillis(1),
                        "3 Hours" to TimeUnit.HOURS.toMillis(3),
                        "6 Hours" to TimeUnit.HOURS.toMillis(6),
                        "12 Hours" to TimeUnit.HOURS.toMillis(12),
                        "1 Day" to TimeUnit.DAYS.toMillis(1),
                        "3 Days" to TimeUnit.DAYS.toMillis(3),
                        "5 Days" to TimeUnit.DAYS.toMillis(5),
                        "7 Days" to TimeUnit.DAYS.toMillis(7),
                        "14 Days" to TimeUnit.DAYS.toMillis(14),
                        "30 Days" to TimeUnit.DAYS.toMillis(30),
                        "60 Days" to TimeUnit.DAYS.toMillis(60),
                        "90 Days" to TimeUnit.DAYS.toMillis(90),
                        "180 Days" to TimeUnit.DAYS.toMillis(180),
                        "365 Days" to TimeUnit.DAYS.toMillis(365)
                )
        }

        // Date Picker State
        val now = System.currentTimeMillis()
        // If extending, start valid dates from the lock end time, otherwise from now
        val minValidDate = if (isExtending && currentLockEndTime > now) currentLockEndTime else now
        val maxDate = now + TimeUnit.DAYS.toMillis(365 * 5)

        val datePickerState =
                rememberDatePickerState(
                        initialSelectedDateMillis = minValidDate + TimeUnit.DAYS.toMillis(1),
                        selectableDates =
                                object : SelectableDates {
                                        override fun isSelectableDate(
                                                utcTimeMillis: Long
                                        ): Boolean {
                                                return utcTimeMillis >=
                                                        (minValidDate -
                                                                TimeUnit.DAYS.toMillis(1)) &&
                                                        utcTimeMillis <= maxDate
                                        }
                                }
                )

        if (showConfirmation) {
                // Calculate human readable unlock time/duration
                val durationLabel =
                        if (selectedTab == 0) {
                                // Slider: find label from options logic
                                val sliderIndex =
                                        sliderPosition
                                                .roundToInt()
                                                .coerceIn(0, durationOptions.lastIndex)
                                durationOptions[sliderIndex].first
                        } else {
                                // Date picker: Show date
                                val unlockTime = System.currentTimeMillis() + pendingDuration
                                val formatter = DateTimeFormatter.ofPattern("EEE, MMM dd, HH:mm")
                                Instant.ofEpochMilli(unlockTime)
                                        .atZone(ZoneId.systemDefault())
                                        .format(formatter)
                        }

                val unlockCondition =
                        if (selectedTab == 0) {
                                "You will not be able to change settings for $durationLabel."
                        } else {
                                "You will not be able to change settings until $durationLabel."
                        }

                StrictLockConfirmationDialog(
                        lockType = "Timer Lock",
                        durationLabel = durationLabel,
                        unlockCondition = unlockCondition,
                        onConfirm = { onDurationSelected(pendingDuration) },
                        onDismiss = { showConfirmation = false }
                )
        }

        Dialog(onDismissRequest = onDismiss) {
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
                                        .padding(24.dp)
                                        .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        Text(
                                text = if (isExtending) "Extend Lock Time" else "Activate Kavach",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        TabRow(
                                selectedTabIndex = selectedTab,
                                containerColor = Color.Transparent,
                                contentColor = Color.White,
                                divider = {
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                                },
                                indicator = { tabPositions ->
                                        TabRowDefaults.SecondaryIndicator(
                                                Modifier.tabIndicatorOffset(
                                                        tabPositions[selectedTab]
                                                ),
                                                color = KavachPurple
                                        )
                                }
                        ) {
                                tabs.forEachIndexed { index, title ->
                                        Tab(
                                                selected = selectedTab == index,
                                                onClick = {
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.TextHandleMove
                                                        )
                                                        selectedTab = index
                                                },
                                                text = {
                                                        Text(
                                                                title,
                                                                fontWeight =
                                                                        if (selectedTab == index)
                                                                                FontWeight.Bold
                                                                        else FontWeight.Normal
                                                        )
                                                },
                                                selectedContentColor = Color.White,
                                                unselectedContentColor =
                                                        Color.White.copy(alpha = 0.5f)
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        if (selectedTab == 0) {
                                // Duration Slider
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        val index =
                                                sliderPosition
                                                        .roundToInt()
                                                        .coerceIn(0, durationOptions.lastIndex)
                                        val (label, duration) = durationOptions[index]

                                        Text(
                                                text = label,
                                                color = KavachPurple,
                                                fontSize = 36.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                                text = "Settings locked for this duration",
                                                color = Color.White.copy(alpha = 0.5f),
                                                fontSize = 13.sp
                                        )

                                        Spacer(modifier = Modifier.height(32.dp))

                                        KavachSlider(
                                                value = sliderPosition,
                                                onValueChange = {
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.TextHandleMove
                                                        )
                                                        sliderPosition = it
                                                },
                                                valueRange =
                                                        0f..durationOptions.lastIndex.toFloat(),
                                                steps = durationOptions.size - 2
                                        )

                                        Spacer(modifier = Modifier.height(32.dp))

                                        Button(
                                                onClick = {
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.LongPress
                                                        )
                                                        pendingDuration = duration
                                                        showConfirmation = true
                                                },
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor = KavachPurple,
                                                                contentColor = Color.White
                                                        ),
                                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                                shape = RoundedCornerShape(16.dp),
                                                elevation =
                                                        ButtonDefaults.buttonElevation(
                                                                defaultElevation = 8.dp,
                                                                pressedElevation = 2.dp
                                                        )
                                        ) {
                                                Text(
                                                        "Confirm Lock",
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.Bold
                                                )
                                        }
                                }
                        } else {
                                // Date Picker Tab
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        var showModalDatePicker by remember {
                                                mutableStateOf(false)
                                        }
                                        val selectedDateMillis = datePickerState.selectedDateMillis

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Selected Date Display
                                        if (selectedDateMillis != null) {
                                                val localDate =
                                                        Instant.ofEpochMilli(selectedDateMillis)
                                                                .atZone(ZoneId.systemDefault())
                                                                .toLocalDate()
                                                val formatter =
                                                        DateTimeFormatter.ofPattern(
                                                                "EEE, MMM dd, yyyy"
                                                        )

                                                Text(
                                                        text = localDate.format(formatter),
                                                        color = KavachPurple,
                                                        fontSize = 26.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center
                                                )
                                        } else {
                                                Text(
                                                        text = "No Date Selected",
                                                        color = Color.White.copy(alpha = 0.5f),
                                                        fontSize = 26.sp,
                                                        fontWeight = FontWeight.Bold
                                                )
                                        }

                                        Spacer(modifier = Modifier.height(32.dp))

                                        // Choose Date Button
                                        OutlinedButton(
                                                onClick = {
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.TextHandleMove
                                                        )
                                                        showModalDatePicker = true
                                                },
                                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                colors =
                                                        ButtonDefaults.outlinedButtonColors(
                                                                contentColor = Color.White
                                                        ),
                                                border =
                                                        BorderStroke(
                                                                1.dp,
                                                                KavachPurple.copy(alpha = 0.5f)
                                                        )
                                        ) {
                                                Icon(
                                                        Icons.Default.CalendarMonth,
                                                        contentDescription = null,
                                                        tint = KavachPurple
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text("Choose Date", fontSize = 16.sp)
                                        }

                                        Spacer(modifier = Modifier.height(24.dp))

                                        // Confirm Button
                                        Button(
                                                onClick = {
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.LongPress
                                                        )
                                                        val selected =
                                                                datePickerState.selectedDateMillis
                                                                        ?: return@Button
                                                        val now = System.currentTimeMillis()

                                                        val duration =
                                                                if (isExtending &&
                                                                                currentLockEndTime >
                                                                                        now
                                                                ) {
                                                                        selected -
                                                                                currentLockEndTime
                                                                } else {
                                                                        selected - now
                                                                }

                                                        if (duration > 0) {
                                                                pendingDuration = duration
                                                                showConfirmation = true
                                                        }
                                                },
                                                enabled = (datePickerState.selectedDateMillis
                                                                ?: 0L) > System.currentTimeMillis(),
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor = KavachPurple,
                                                                disabledContainerColor =
                                                                        KavachPurple.copy(
                                                                                alpha = 0.3f
                                                                        ),
                                                                contentColor = Color.White,
                                                                disabledContentColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.5f
                                                                        )
                                                        ),
                                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                                shape = RoundedCornerShape(16.dp),
                                                elevation =
                                                        ButtonDefaults.buttonElevation(
                                                                defaultElevation = 8.dp,
                                                                pressedElevation = 2.dp
                                                        )
                                        ) {
                                                Text(
                                                        "Confirm Date",
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.Bold
                                                )
                                        }

                                        // Modal DatePickerDialog
                                        if (showModalDatePicker) {
                                                DatePickerDialog(
                                                        onDismissRequest = {
                                                                showModalDatePicker = false
                                                        },
                                                        confirmButton = {
                                                                TextButton(
                                                                        onClick = {
                                                                                showModalDatePicker =
                                                                                        false
                                                                        }
                                                                ) {
                                                                        Text(
                                                                                "OK",
                                                                                color = KavachPurple
                                                                        )
                                                                }
                                                        },
                                                        dismissButton = {
                                                                TextButton(
                                                                        onClick = {
                                                                                showModalDatePicker =
                                                                                        false
                                                                        }
                                                                ) {
                                                                        Text(
                                                                                "Cancel",
                                                                                color = Color.White
                                                                        )
                                                                }
                                                        },
                                                        colors =
                                                                DatePickerDefaults.colors(
                                                                        containerColor =
                                                                                KavachBlueMedium,
                                                                        titleContentColor =
                                                                                Color.White,
                                                                        headlineContentColor =
                                                                                Color.White,
                                                                        weekdayContentColor =
                                                                                Color.White.copy(
                                                                                        alpha = 0.7f
                                                                                ),
                                                                        subheadContentColor =
                                                                                Color.White,
                                                                        navigationContentColor =
                                                                                Color.White,
                                                                        yearContentColor =
                                                                                Color.White,
                                                                        currentYearContentColor =
                                                                                Color.White,
                                                                        selectedYearContentColor =
                                                                                Color.White,
                                                                        selectedDayContainerColor =
                                                                                KavachPurple,
                                                                        selectedDayContentColor =
                                                                                Color.White,
                                                                        dayContentColor =
                                                                                Color.White,
                                                                        todayContentColor =
                                                                                KavachPurple,
                                                                        todayDateBorderColor =
                                                                                KavachPurple,
                                                                        disabledDayContentColor =
                                                                                Color.White.copy(
                                                                                        alpha =
                                                                                                0.38f
                                                                                ),
                                                                        disabledSelectedDayContentColor =
                                                                                Color.White.copy(
                                                                                        alpha =
                                                                                                0.38f
                                                                                )
                                                                )
                                                ) {
                                                        DatePicker(
                                                                state = datePickerState,
                                                                colors =
                                                                        DatePickerDefaults.colors(
                                                                                containerColor =
                                                                                        KavachBlueMedium,
                                                                                titleContentColor =
                                                                                        Color.White,
                                                                                headlineContentColor =
                                                                                        Color.White,
                                                                                weekdayContentColor =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.7f
                                                                                                ),
                                                                                subheadContentColor =
                                                                                        Color.White,
                                                                                navigationContentColor =
                                                                                        Color.White,
                                                                                yearContentColor =
                                                                                        Color.White,
                                                                                currentYearContentColor =
                                                                                        Color.White,
                                                                                selectedYearContentColor =
                                                                                        Color.White,
                                                                                selectedDayContainerColor =
                                                                                        KavachPurple,
                                                                                selectedDayContentColor =
                                                                                        Color.White,
                                                                                dayContentColor =
                                                                                        Color.White,
                                                                                todayContentColor =
                                                                                        KavachPurple,
                                                                                todayDateBorderColor =
                                                                                        KavachPurple,
                                                                                disabledDayContentColor =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.38f
                                                                                                ),
                                                                                disabledSelectedDayContentColor =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.38f
                                                                                                )
                                                                        )
                                                        )
                                                }
                                        }
                                }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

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
