package com.example.kavach.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachBlueMedium
import com.example.kavach.ui.theme.KavachPurple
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

  // Slider State
  var sliderPosition by remember { mutableFloatStateOf(0f) }

  val durationOptions = remember {
    listOf(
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
            "30 Days" to TimeUnit.DAYS.toMillis(30)
    )
  }

  // Date Picker State
  val now = System.currentTimeMillis()
  // If extending, start valid dates from the lock end time, otherwise from now
  val minValidDate = if (isExtending && currentLockEndTime > now) currentLockEndTime else now
  val maxDate = now + TimeUnit.DAYS.toMillis(100)

  val datePickerState =
          rememberDatePickerState(
                  initialSelectedDateMillis = minValidDate + TimeUnit.DAYS.toMillis(1),
                  selectableDates =
                          object : SelectableDates {
                            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                              // Allow selecting the day if it's after the minimum valid date (minus
                              // one day for timezone/midnight buffer)
                              return utcTimeMillis >= (minValidDate - TimeUnit.DAYS.toMillis(1)) &&
                                      utcTimeMillis <= maxDate
                            }
                          }
          )

  AlertDialog(
          onDismissRequest = onDismiss,
          containerColor = KavachBlueMedium,
          title = {
            Text(if (isExtending) "Extend Lock Time" else "Activate Kavach", color = Color.White)
          },
          text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
              TabRow(
                      selectedTabIndex = selectedTab,
                      containerColor = Color.Transparent,
                      contentColor = Color.White,
                      divider = { HorizontalDivider(color = Color.White.copy(alpha = 0.1f)) }
              ) {
                tabs.forEachIndexed { index, title ->
                  Tab(
                          selected = selectedTab == index,
                          onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTab = index
                          },
                          text = { Text(title) }
                  )
                }
              }

              Spacer(modifier = Modifier.height(24.dp))

              if (selectedTab == 0) {
                // Duration Slider
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  val index = sliderPosition.roundToInt().coerceIn(0, durationOptions.lastIndex)
                  val (label, duration) = durationOptions[index]

                  Text(
                          text = label,
                          color = KavachPurple,
                          fontSize = 32.sp,
                          fontWeight = FontWeight.Bold
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(
                          text = "Settings locked for this duration",
                          color = Color.White.copy(alpha = 0.5f),
                          fontSize = 12.sp
                  )

                  Spacer(modifier = Modifier.height(24.dp))

                  Slider(
                          value = sliderPosition,
                          onValueChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            sliderPosition = it
                          },
                          valueRange = 0f..durationOptions.lastIndex.toFloat(),
                          steps = durationOptions.size - 2,
                          colors =
                                  SliderDefaults.colors(
                                          thumbColor = Color.White,
                                          activeTrackColor = KavachPurple,
                                          inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                  )
                  )

                  Spacer(modifier = Modifier.height(16.dp))

                  Button(
                          onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDurationSelected(duration)
                          },
                          colors = ButtonDefaults.buttonColors(containerColor = KavachPurple),
                          modifier = Modifier.fillMaxWidth().height(50.dp),
                          shape = RoundedCornerShape(12.dp)
                  ) {
                    Text(
                            "Confirm Lock",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                    )
                  }
                }
              } else {
                // Date Picker Tab
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  var showModalDatePicker by remember { mutableStateOf(false) }
                  val selectedDateMillis = datePickerState.selectedDateMillis

                  Spacer(modifier = Modifier.height(16.dp))

                  // Selected Date Display
                  if (selectedDateMillis != null) {
                    val localDate =
                            Instant.ofEpochMilli(selectedDateMillis)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate()
                    val formatter = DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy")

                    Text(
                            text = localDate.format(formatter),
                            color = KavachPurple,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                    )
                  } else {
                    Text(
                            text = "No Date Selected",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                    )
                  }

                  Spacer(modifier = Modifier.height(24.dp))

                  // Choose Date Button
                  OutlinedButton(
                          onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showModalDatePicker = true
                          },
                          modifier = Modifier.fillMaxWidth(),
                          colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                          border = androidx.compose.foundation.BorderStroke(1.dp, KavachPurple)
                  ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Choose Date")
                  }

                  Spacer(modifier = Modifier.height(16.dp))

                  // Confirm Button
                  Button(
                          onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val selected = datePickerState.selectedDateMillis ?: return@Button
                            val now = System.currentTimeMillis()

                            val duration =
                                    if (isExtending && currentLockEndTime > now) {
                                      // Calculate duration needed to reach 'selected' from
                                      // 'currentLockEndTime'
                                      selected - currentLockEndTime
                                    } else {
                                      selected - now
                                    }

                            if (duration > 0) {
                              onDurationSelected(duration)
                            }
                          },
                          enabled = (datePickerState.selectedDateMillis
                                          ?: 0L) > System.currentTimeMillis(),
                          colors = ButtonDefaults.buttonColors(containerColor = KavachPurple),
                          modifier = Modifier.fillMaxWidth().height(50.dp),
                          shape = RoundedCornerShape(12.dp)
                  ) {
                    Text(
                            "Confirm Date",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                    )
                  }

                  // Modal DatePickerDialog
                  if (showModalDatePicker) {
                    DatePickerDialog(
                            onDismissRequest = { showModalDatePicker = false },
                            confirmButton = {
                              TextButton(onClick = { showModalDatePicker = false }) {
                                Text("OK", color = KavachPurple)
                              }
                            },
                            dismissButton = {
                              TextButton(onClick = { showModalDatePicker = false }) {
                                Text("Cancel", color = Color.White)
                              }
                            },
                            colors =
                                    DatePickerDefaults.colors(
                                            containerColor = KavachBlueDark,
                                            titleContentColor = Color.White,
                                            headlineContentColor = Color.White,
                                            weekdayContentColor = Color.White.copy(alpha = 0.7f),
                                            subheadContentColor = Color.White,
                                            navigationContentColor = Color.White,
                                            yearContentColor = Color.White,
                                            currentYearContentColor = Color.White,
                                            selectedYearContentColor = Color.White,
                                            selectedDayContainerColor = KavachPurple,
                                            selectedDayContentColor = Color.White,
                                            dayContentColor = Color.White,
                                            todayContentColor = KavachPurple,
                                            todayDateBorderColor = KavachPurple
                                    )
                    ) {
                      DatePicker(
                              state = datePickerState,
                              colors =
                                      DatePickerDefaults.colors(
                                              titleContentColor = Color.White,
                                              headlineContentColor = Color.White,
                                              weekdayContentColor = Color.White.copy(alpha = 0.7f),
                                              subheadContentColor = Color.White,
                                              navigationContentColor = Color.White,
                                              yearContentColor = Color.White,
                                              currentYearContentColor = Color.White,
                                              selectedYearContentColor = Color.White,
                                              selectedDayContainerColor = KavachPurple,
                                              selectedDayContentColor = Color.White,
                                              dayContentColor = Color.White,
                                              todayContentColor = KavachPurple,
                                              todayDateBorderColor = KavachPurple
                                      )
                      )
                    }
                  }
                }
              }
            }
          },
          confirmButton = {}
  )
}
