package com.example.kavach.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.util.KavachPreferences
import com.example.kavach.util.PermissionUtils
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun HomeScreen() {
        val context = LocalContext.current
        val haptic = LocalHapticFeedback.current
        val currentTime by
                produceState(initialValue = System.currentTimeMillis()) {
                        while (true) {
                                delay(1000)
                                value = System.currentTimeMillis()

                                // Permission Sync: Reset lock if permissions are lost
                                if (KavachPreferences.isLocked(context)) {
                                        val hasAccessibility =
                                                PermissionUtils.isAccessibilityServiceEnabled(
                                                        context
                                                )
                                        val hasAdmin = PermissionUtils.isDeviceAdminActive(context)

                                        if (!hasAccessibility || !hasAdmin) {
                                                KavachPreferences.setLockEndTime(context, 0)
                                        }
                                }
                        }
                }

        // State
        val isLocked = KavachPreferences.isLocked(context)
        val lockEndTime = KavachPreferences.getLockEndTime(context)
        val streakStartTime = KavachPreferences.getStreakStartTime(context)

        // Dialogs
        var showLockDialog by remember { mutableStateOf(false) }
        var showStatusOverlay by remember { mutableStateOf(false) }

        var showPermissionDialog by remember { mutableStateOf(false) }
        var showBlockingRequirementDialog by remember { mutableStateOf(false) }

        // Check permissions
        fun checkPermissionsAndShowDialog() {
                val hasAccessibility = PermissionUtils.isAccessibilityServiceEnabled(context)
                val hasAdmin = PermissionUtils.isDeviceAdminActive(context)

                if (hasAccessibility && hasAdmin) {
                        showLockDialog = true
                } else {
                        showPermissionDialog = true
                }
        }

        Box(
                modifier =
                        Modifier.fillMaxSize()
                                .background(
                                        brush =
                                                Brush.verticalGradient(
                                                        colors =
                                                                listOf(
                                                                        Color(0xFF1a1a2e),
                                                                        Color(0xFF16213e)
                                                                )
                                                )
                                )
        ) {
                val configuration = LocalConfiguration.current
                val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

                // Button Logic
                val onButtonClick: () -> Unit = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (isLocked) {
                                showStatusOverlay = true
                        } else {
                                if (KavachPreferences.isBlockingEnabled(context)) {
                                        checkPermissionsAndShowDialog()
                                } else {
                                        showBlockingRequirementDialog = true
                                }
                        }
                }

                if (isLandscape) {
                        // Landscape Layout
                        Row(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                verticalAlignment = Alignment.CenterVertically, // Center vertically
                                horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                                // Left Side: Status Info
                                Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.weight(1f)
                                ) {
                                        if (!isLocked) {
                                                Text(
                                                        text = "Kavach is Ready",
                                                        color = Color.White.copy(alpha = 0.6f),
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(16.dp))
                                        }

                                        if (isLocked) {
                                                Text(
                                                        text = "Kavach Activated",
                                                        color = Color(0xFF4ade80),
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                        text =
                                                                "Settings are locked until timer ends",
                                                        color = Color.White.copy(alpha = 0.5f),
                                                        fontSize = 14.sp,
                                                        textAlign = TextAlign.Center
                                                )
                                        } else {
                                                Text(
                                                        text = "Tap to Activate Kavach",
                                                        color = Color.White.copy(alpha = 0.5f),
                                                        fontSize = 14.sp
                                                )
                                        }
                                }

                                // Right Side: Button
                                Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center
                                ) {
                                        BigPowerButton(
                                                isLocked = isLocked,
                                                streakStartTime = streakStartTime,
                                                currentTime = currentTime,
                                                onClick = onButtonClick
                                        )
                                }
                        }
                } else {
                        // Portrait Layout
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxSize().padding(24.dp)
                        ) {
                                Spacer(modifier = Modifier.height(32.dp))

                                if (!isLocked) {
                                        Text(
                                                text = "Kavach is Ready",
                                                color = Color.White.copy(alpha = 0.6f),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium
                                        )
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                BigPowerButton(
                                        isLocked = isLocked,
                                        streakStartTime = streakStartTime,
                                        currentTime = currentTime,
                                        onClick = onButtonClick
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                if (isLocked) {
                                        Text(
                                                text = "Kavach Activated",
                                                color = Color(0xFF4ade80),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                                text = "Settings are locked until timer ends",
                                                color = Color.White.copy(alpha = 0.5f),
                                                fontSize = 14.sp
                                        )
                                } else {
                                        Text(
                                                text = "Tap to Activate Kavach",
                                                color = Color.White.copy(alpha = 0.5f),
                                                fontSize = 14.sp
                                        )
                                }

                                Spacer(modifier = Modifier.height(32.dp))
                        }
                }

                // Overlays
                if (showPermissionDialog) {
                        PermissionRequirementDialog(onDismiss = { showPermissionDialog = false })
                }

                if (showBlockingRequirementDialog) {
                        BlockingRequirementDialog(
                                onDismiss = { showBlockingRequirementDialog = false },
                                onGoToSettings = {
                                        // User needs to go to settings tab to enable it
                                        // Since we are on Home Screen, we just dismiss and maybe
                                        // show a toast
                                        // or ideally, we could navigate if we had the controller
                                        // here.
                                        // For now, simple dismissal and toast or just simple
                                        // dismissal.
                                        showBlockingRequirementDialog = false
                                }
                        )
                }

                if (showLockDialog) {
                        LockDurationDialog(
                                onDismiss = { showLockDialog = false },
                                onDurationSelected = { durationMs ->
                                        val now = System.currentTimeMillis()
                                        // If extending, add to existing end time, else add to now
                                        val newEndTime =
                                                if (isLocked) lockEndTime + durationMs
                                                else now + durationMs

                                        KavachPreferences.setLockEndTime(context, newEndTime)
                                        // Reset streak only if starting fresh
                                        if (!isLocked) {
                                                KavachPreferences.setStreakStartTime(context, now)
                                        }
                                        showLockDialog = false
                                },
                                isExtending = isLocked
                        )
                }

                if (showStatusOverlay) {
                        LockStatusOverlay(
                                lockEndTime = lockEndTime,
                                currentTime = currentTime,
                                onDismiss = { showStatusOverlay = false },
                                onExtend = {
                                        showStatusOverlay = false
                                        showLockDialog = true
                                }
                        )
                }
        }
}

@Composable
fun BigPowerButton(
        isLocked: Boolean,
        onClick: () -> Unit,
        streakStartTime: Long = 0L,
        currentTime: Long = 0L
) {
        Box(
                contentAlignment = Alignment.Center,
                modifier =
                        Modifier.size(240.dp)
                                .shadow(
                                        elevation = if (isLocked) 32.dp else 16.dp,
                                        shape = CircleShape,
                                        spotColor = if (isLocked) Color(0xFF8e2de2) else Color.Black
                                )
                                .clip(CircleShape)
                                .background(
                                        brush =
                                                Brush.radialGradient(
                                                        colors =
                                                                if (isLocked)
                                                                        listOf(
                                                                                Color(0xFF8e2de2)
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.2f
                                                                                        ),
                                                                                Color(0xFF1a1a2e)
                                                                        )
                                                                else
                                                                        listOf(
                                                                                Color(0xFF2a2a40),
                                                                                Color(0xFF1a1a2e)
                                                                        )
                                                )
                                )
                                .clickable(onClick = onClick)
        ) {
                // Inner Ring
                Box(
                        modifier =
                                Modifier.size(200.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.05f))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (isLocked) {
                                // Timer Logic inside the button
                                val durationMs = currentTime - streakStartTime
                                val days = TimeUnit.MILLISECONDS.toDays(durationMs)
                                val hours = TimeUnit.MILLISECONDS.toHours(durationMs) % 24
                                val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60
                                val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60

                                Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFF4ade80),
                                        modifier = Modifier.size(32.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                        text = "PROTECTED",
                                        color = Color(0xFF4ade80),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.Bottom) {
                                        if (days > 0) {
                                                Text(
                                                        text = "$days",
                                                        fontSize = 24.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                )
                                                Text(
                                                        text = "d ",
                                                        fontSize = 14.sp,
                                                        color = Color.White.copy(alpha = 0.7f),
                                                        modifier = Modifier.padding(bottom = 3.dp)
                                                )
                                        }
                                        Text(
                                                text = "$hours",
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                        )
                                        Text(
                                                text = "h ",
                                                fontSize = 14.sp,
                                                color = Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.padding(bottom = 3.dp)
                                        )

                                        Text(
                                                text = "$minutes",
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                        )
                                        Text(
                                                text = "m ",
                                                fontSize = 14.sp,
                                                color = Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.padding(bottom = 3.dp)
                                        )

                                        Text(
                                                text = "$seconds",
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                        )
                                        Text(
                                                text = "s",
                                                fontSize = 14.sp,
                                                color = Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.padding(bottom = 3.dp)
                                        )
                                }
                        } else {
                                Icon(
                                        imageVector = Icons.Default.PowerSettingsNew,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                        text = "START",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                )
                        }
                }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockDurationDialog(
        onDismiss: () -> Unit,
        onDurationSelected: (Long) -> Unit,
        isExtending: Boolean = false
) {
        val haptic = LocalHapticFeedback.current
        var selectedTab by remember { mutableIntStateOf(0) } // 0 = Slider, 1 = DatePicker
        val tabs = listOf("Duration", "Until Date")

        // Slider State
        var sliderPosition by remember { mutableFloatStateOf(0f) }
        // Steps: 1m, 15m, 30m, 1h, 3h, 6h, 12h, 1d, 3d, 5d, 7d, 14d, 30d
        // Indices: 0 to 12. Size = 13. Steps = 11?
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
        val datePickerState =
                rememberDatePickerState(
                        initialSelectedDateMillis =
                                System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1)
                )

        AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = Color(0xFF16213e),
                title = {
                        Text(
                                if (isExtending) "Extend Lock Time" else "Activate Kavach",
                                color = Color.White
                        )
                },
                text = {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                TabRow(
                                        selectedTabIndex = selectedTab,
                                        containerColor = Color.Transparent,
                                        contentColor = Color.White,
                                        divider = {
                                                HorizontalDivider(
                                                        color = Color.White.copy(alpha = 0.1f)
                                                )
                                        }
                                ) {
                                        tabs.forEachIndexed { index, title ->
                                                Tab(
                                                        selected = selectedTab == index,
                                                        onClick = {
                                                                haptic.performHapticFeedback(
                                                                        HapticFeedbackType
                                                                                .TextHandleMove
                                                                )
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
                                                val index =
                                                        sliderPosition
                                                                .roundToInt()
                                                                .coerceIn(
                                                                        0,
                                                                        durationOptions.lastIndex
                                                                )
                                                val (label, duration) = durationOptions[index]

                                                Text(
                                                        text = label,
                                                        color = Color(0xFF8e2de2),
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
                                                                haptic.performHapticFeedback(
                                                                        HapticFeedbackType
                                                                                .TextHandleMove
                                                                )
                                                                sliderPosition = it
                                                        },
                                                        valueRange =
                                                                0f..durationOptions.lastIndex
                                                                                .toFloat(),
                                                        steps =
                                                                durationOptions.size -
                                                                        2, // Steps between 0 and
                                                        // max (exclusive)
                                                        colors =
                                                                SliderDefaults.colors(
                                                                        thumbColor = Color.White,
                                                                        activeTrackColor =
                                                                                Color(0xFF8e2de2),
                                                                        inactiveTrackColor =
                                                                                Color.White.copy(
                                                                                        alpha = 0.2f
                                                                                )
                                                                )
                                                )

                                                Spacer(modifier = Modifier.height(16.dp))

                                                Button(
                                                        onClick = {
                                                                haptic.performHapticFeedback(
                                                                        HapticFeedbackType.LongPress
                                                                )
                                                                onDurationSelected(duration)
                                                        },
                                                        colors =
                                                                ButtonDefaults.buttonColors(
                                                                        containerColor =
                                                                                Color(0xFF8e2de2)
                                                                ),
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .height(50.dp),
                                                        shape = RoundedCornerShape(12.dp)
                                                ) {
                                                        Text(
                                                                "Confirm Lock",
                                                                fontSize = 16.sp,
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
                                                val selectedDateMillis =
                                                        datePickerState.selectedDateMillis

                                                Spacer(modifier = Modifier.height(16.dp))

                                                // Selected Date Display
                                                if (selectedDateMillis != null) {
                                                        val localDate =
                                                                Instant.ofEpochMilli(
                                                                                selectedDateMillis
                                                                        )
                                                                        .atZone(
                                                                                ZoneId.systemDefault()
                                                                        )
                                                                        .toLocalDate()
                                                        val formatter =
                                                                DateTimeFormatter.ofPattern(
                                                                        "EEE, MMM dd, yyyy"
                                                                )

                                                        Text(
                                                                text = localDate.format(formatter),
                                                                color = Color(0xFF8e2de2),
                                                                fontSize = 24.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                textAlign = TextAlign.Center
                                                        )
                                                } else {
                                                        Text(
                                                                text = "No Date Selected",
                                                                color =
                                                                        Color.White.copy(
                                                                                alpha = 0.5f
                                                                        ),
                                                                fontSize = 24.sp,
                                                                fontWeight = FontWeight.Bold
                                                        )
                                                }

                                                Spacer(modifier = Modifier.height(24.dp))

                                                // Choose Date Button
                                                OutlinedButton(
                                                        onClick = {
                                                                haptic.performHapticFeedback(
                                                                        HapticFeedbackType
                                                                                .TextHandleMove
                                                                )
                                                                showModalDatePicker = true
                                                        },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors =
                                                                ButtonDefaults.outlinedButtonColors(
                                                                        contentColor = Color.White
                                                                ),
                                                        border =
                                                                androidx.compose.foundation
                                                                        .BorderStroke(
                                                                                1.dp,
                                                                                Color(0xFF8e2de2)
                                                                        )
                                                ) {
                                                        Icon(
                                                                Icons.Default.CalendarMonth,
                                                                contentDescription = null
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("Choose Date")
                                                }

                                                Spacer(modifier = Modifier.height(16.dp))

                                                // Confirm Button
                                                Button(
                                                        onClick = {
                                                                haptic.performHapticFeedback(
                                                                        HapticFeedbackType.LongPress
                                                                )
                                                                val selected =
                                                                        datePickerState
                                                                                .selectedDateMillis
                                                                                ?: return@Button
                                                                val now = System.currentTimeMillis()
                                                                if (selected > now) {
                                                                        onDurationSelected(
                                                                                selected - now
                                                                        )
                                                                }
                                                        },
                                                        enabled =
                                                                (datePickerState.selectedDateMillis
                                                                        ?: 0L) >
                                                                        System.currentTimeMillis(),
                                                        colors =
                                                                ButtonDefaults.buttonColors(
                                                                        containerColor =
                                                                                Color(0xFF8e2de2)
                                                                ),
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .height(50.dp),
                                                        shape = RoundedCornerShape(12.dp)
                                                ) {
                                                        Text(
                                                                "Confirm Date",
                                                                fontSize = 16.sp,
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
                                                                                        color =
                                                                                                Color(
                                                                                                        0xFF8e2de2
                                                                                                )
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
                                                                                        color =
                                                                                                Color.White
                                                                                )
                                                                        }
                                                                },
                                                                colors =
                                                                        DatePickerDefaults.colors(
                                                                                containerColor =
                                                                                        Color(
                                                                                                0xFF1a1a2e
                                                                                        ),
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
                                                                                        Color(
                                                                                                0xFF8e2de2
                                                                                        ),
                                                                                selectedDayContentColor =
                                                                                        Color.White,
                                                                                dayContentColor =
                                                                                        Color.White,
                                                                                todayContentColor =
                                                                                        Color(
                                                                                                0xFF8e2de2
                                                                                        ),
                                                                                todayDateBorderColor =
                                                                                        Color(
                                                                                                0xFF8e2de2
                                                                                        )
                                                                        )
                                                        ) {
                                                                DatePicker(
                                                                        state = datePickerState,
                                                                        colors =
                                                                                DatePickerDefaults
                                                                                        .colors(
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
                                                                                                        Color(
                                                                                                                0xFF8e2de2
                                                                                                        ),
                                                                                                selectedDayContentColor =
                                                                                                        Color.White,
                                                                                                dayContentColor =
                                                                                                        Color.White,
                                                                                                todayContentColor =
                                                                                                        Color(
                                                                                                                0xFF8e2de2
                                                                                                        ),
                                                                                                todayDateBorderColor =
                                                                                                        Color(
                                                                                                                0xFF8e2de2
                                                                                                        )
                                                                                        )
                                                                )
                                                        }
                                                }
                                        }
                                }
                        }
                },
                confirmButton = {} // Handled inside
        )
}

@Composable
fun LockStatusOverlay(
        lockEndTime: Long,
        currentTime: Long,
        onDismiss: () -> Unit,
        onExtend: () -> Unit
) {
        // Only show countdown if time is valid
        val timeLeft = (lockEndTime - currentTime).coerceAtLeast(0)
        val days = TimeUnit.MILLISECONDS.toDays(timeLeft)
        val hours = TimeUnit.MILLISECONDS.toHours(timeLeft) % 24
        val minutes = TimeUnit.MILLISECONDS.toMinutes(timeLeft) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(timeLeft) % 60

        AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = Color(0xFF16213e),
                icon = {
                        Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color(0xFFef4444),
                                modifier = Modifier.size(48.dp)
                        )
                },
                title = {
                        Text("Kavach Activated", color = Color.White, textAlign = TextAlign.Center)
                },
                text = {
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                        ) {
                                Text(
                                        text = "You cannot change settings until the timer ends.",
                                        color = Color.White.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center,
                                        fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                // Countdown
                                Text(
                                        text =
                                                "${if (days > 0) "$days d " else ""} $hours h $minutes m $seconds s",
                                        color = Color(0xFFef4444),
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                )
                        }
                },
                confirmButton = {
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                                TextButton(
                                        onClick = onExtend,
                                        colors =
                                                ButtonDefaults.textButtonColors(
                                                        contentColor = Color(0xFF8e2de2)
                                                )
                                ) { Text("Extend Time") }

                                TextButton(
                                        onClick = onDismiss,
                                        colors =
                                                ButtonDefaults.textButtonColors(
                                                        contentColor = Color.White
                                                )
                                ) { Text("Close") }
                        }
                }
        )
}

@Composable
fun PermissionRequirementDialog(onDismiss: () -> Unit) {
        val context = LocalContext.current
        // Determine which permissions are missing
        val isAccessibilityEnabled = PermissionUtils.isAccessibilityServiceEnabled(context)
        val isDeviceAdminEnabled = PermissionUtils.isDeviceAdminActive(context)
        val isBatteryOptimizationDisabled = PermissionUtils.isBatteryOptimizationIgnored(context)

        // Strict Order: Device Admin & Battery Optimization -> Accessibility Service
        val arePrerequisitesMet = isDeviceAdminEnabled && isBatteryOptimizationDisabled

        AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = Color(0xFF16213e),
                icon = { Icon(Icons.Default.Warning, null, tint = Color(0xFFf59e0b)) },
                title = { Text("Permissions Required", color = Color.White) },
                text = {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                Text(
                                        "To use Kavach, please grant the following permissions:",
                                        color = Color.White.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                if (!arePrerequisitesMet) {
                                        // Step 1: Initial Setup
                                        if (!isDeviceAdminEnabled) {
                                                Text(
                                                        "• Device Admin (Prevent Uninstall)",
                                                        color = Color(0xFFef4444)
                                                )
                                        }
                                        if (!isBatteryOptimizationDisabled) {
                                                Text(
                                                        "• Ignore Battery Optimization (Keep Running)",
                                                        color = Color(0xFFef4444)
                                                )
                                        }
                                } else if (!isAccessibilityEnabled) {
                                        // Step 2: Final Activation
                                        Text(
                                                "• Accessibility Service (Detect Power Menu)",
                                                color = Color(0xFFef4444)
                                        )
                                }
                        }
                },
                confirmButton = {
                        Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                // Specific Buttons based on flow
                                if (!arePrerequisitesMet) {
                                        if (!isDeviceAdminEnabled) {
                                                Button(
                                                        onClick = {
                                                                val componentName =
                                                                        android.content
                                                                                .ComponentName(
                                                                                        context,
                                                                                        com.example
                                                                                                        .kavach
                                                                                                        .admin
                                                                                                        .KavachDeviceAdminReceiver::class
                                                                                                .java
                                                                                )
                                                                val intent =
                                                                        android.content.Intent(
                                                                                        android.app
                                                                                                .admin
                                                                                                .DevicePolicyManager
                                                                                                .ACTION_ADD_DEVICE_ADMIN
                                                                                )
                                                                                .apply {
                                                                                        putExtra(
                                                                                                android.app
                                                                                                        .admin
                                                                                                        .DevicePolicyManager
                                                                                                        .EXTRA_DEVICE_ADMIN,
                                                                                                componentName
                                                                                        )
                                                                                        putExtra(
                                                                                                android.app
                                                                                                        .admin
                                                                                                        .DevicePolicyManager
                                                                                                        .EXTRA_ADD_EXPLANATION,
                                                                                                "Kavach needs device admin access to protect your device."
                                                                                        )
                                                                                }
                                                                context.startActivity(intent)
                                                                onDismiss()
                                                        },
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .padding(bottom = 8.dp),
                                                        colors =
                                                                ButtonDefaults.buttonColors(
                                                                        containerColor =
                                                                                Color(0xFF8e2de2)
                                                                )
                                                ) {
                                                        Text(
                                                                "Enable Device Admin",
                                                                color = Color.White
                                                        )
                                                }
                                        }

                                        if (!isBatteryOptimizationDisabled) {
                                                Button(
                                                        onClick = {
                                                                val intent =
                                                                        android.content.Intent(
                                                                                        android.provider
                                                                                                .Settings
                                                                                                .ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                                                                                )
                                                                                .apply {
                                                                                        data =
                                                                                                android.net
                                                                                                        .Uri
                                                                                                        .parse(
                                                                                                                "package:${context.packageName}"
                                                                                                        )
                                                                                }
                                                                context.startActivity(intent)
                                                                onDismiss()
                                                        },
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .padding(bottom = 8.dp),
                                                        colors =
                                                                ButtonDefaults.buttonColors(
                                                                        containerColor =
                                                                                Color(0xFF8e2de2)
                                                                )
                                                ) {
                                                        Text(
                                                                "Ignore Battery Optimization",
                                                                color = Color.White
                                                        )
                                                }
                                        }
                                } else if (!isAccessibilityEnabled) {
                                        Button(
                                                onClick = {
                                                        val intent =
                                                                android.content.Intent(
                                                                        android.provider.Settings
                                                                                .ACTION_ACCESSIBILITY_SETTINGS
                                                                )
                                                        context.startActivity(intent)
                                                        onDismiss()
                                                },
                                                modifier =
                                                        Modifier.fillMaxWidth()
                                                                .padding(bottom = 8.dp),
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor = Color(0xFF8e2de2)
                                                        )
                                        ) { Text("Enable Accessibility", color = Color.White) }
                                }

                                TextButton(
                                        onClick = onDismiss,
                                        modifier = Modifier.fillMaxWidth()
                                ) { Text("Close", color = Color.White.copy(alpha = 0.6f)) }
                        }
                }
        )
}

@Composable
fun BlockingRequirementDialog(onDismiss: () -> Unit, onGoToSettings: () -> Unit) {
        val haptic = LocalHapticFeedback.current
        AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = Color(0xFF16213e),
                icon = {
                        Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFfbbf24),
                                modifier = Modifier.size(48.dp)
                        )
                },
                title = {
                        Text(
                                "Protection Required",
                                color = Color.White,
                                textAlign = TextAlign.Center
                        )
                },
                text = {
                        Text(
                                "You must enable 'Block Phone Reboot' in Settings before activating Kavach.",
                                color = Color.White.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                        )
                },
                confirmButton = {
                        Button(
                                onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onDismiss()
                                },
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF8e2de2)
                                        ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                        ) { Text("I Understand", color = Color.White) }
                }
        )
}
