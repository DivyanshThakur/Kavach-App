package com.kavach.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kavach.app.data.entities.RuleConfig
import com.kavach.app.ui.components.shared.KavachDialog
import com.kavach.app.ui.theme.KavachError
import com.kavach.app.ui.theme.KavachPurple

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AccessTimeDialog(
        ruleId: String, // e.g., "Instagram" (Capitalized for display)
        initialConfig: RuleConfig?,
        onSave: (RuleConfig) -> Unit,
        onBlockForToday: () -> Unit,
        onDismiss: () -> Unit,
        canEdit: Boolean = true
) {
        var mode by remember {
                mutableStateOf(
                        if (initialConfig == null && canEdit) AccessTimeMode.EDIT
                        else AccessTimeMode.VIEW
                )
        }

        // Edit State
        var selectedDays by remember {
                mutableStateOf(
                        if (initialConfig != null) {
                                initialConfig
                                        .selectedDays
                                        .mapIndexed { index, c -> if (c == '1') index else -1 }
                                        .filter { it != -1 }
                                        .toSet()
                        } else {
                                setOf(0, 1, 2, 3, 4, 5, 6) // All days default
                        }
                )
        }

        val initialMinutes = initialConfig?.timeLimitMinutes ?: 60
        var hours by remember { mutableIntStateOf(initialMinutes / 60) }
        var minutes by remember { mutableIntStateOf(initialMinutes % 60) }

        KavachDialog(onDismissRequest = onDismiss) {
                if (mode == AccessTimeMode.VIEW && initialConfig != null) {
                        ViewAccessTimeContent(
                                ruleName = ruleId,
                                config = initialConfig,
                                onEdit = { mode = AccessTimeMode.EDIT },
                                onBlockForToday = onBlockForToday,
                                onClose = onDismiss,
                                canEdit = canEdit
                        )
                } else {
                        EditAccessTimeContent(
                                ruleName = ruleId,
                                initialHours = hours,
                                initialMinutes = minutes,
                                selectedDays = selectedDays,
                                onDaysChanged = { selectedDays = it },
                                onTimeChanged = { h, m ->
                                        hours = h
                                        minutes = m
                                },
                                onCancel = {
                                        if (initialConfig != null) mode = AccessTimeMode.VIEW
                                        else onDismiss()
                                },
                                onDone = {
                                        val daysStr =
                                                (0..6).joinToString("") {
                                                        if (selectedDays.contains(it)) "1" else "0"
                                                }
                                        val totalMinutes = (hours * 60) + minutes
                                        onSave(
                                                RuleConfig(
                                                        ruleId = initialConfig?.ruleId
                                                                        ?: ruleId.lowercase(), // Ensure ID is passed
                                                        // correctly by caller or
                                                        // fixed
                                                        timeLimitMinutes = totalMinutes,
                                                        selectedDays = daysStr,
                                                        usedTimeMinutes =
                                                                initialConfig?.usedTimeMinutes ?: 0,
                                                        lastUsedDate = initialConfig?.lastUsedDate
                                                                        ?: System.currentTimeMillis(),
                                                        isBlockedForToday =
                                                                false // Reset block if re-saving
                                                )
                                        )
                                }
                        )
                }
        }
}

enum class AccessTimeMode {
        VIEW,
        EDIT
}

@Composable
fun ViewAccessTimeContent(
        ruleName: String,
        config: RuleConfig,
        onEdit: () -> Unit,
        onBlockForToday: () -> Unit,
        onClose: () -> Unit,
        canEdit: Boolean
) {
        // Calculate effective usage (reset if new day)
        val now = System.currentTimeMillis()
        val lastUsedCalendar =
                java.util.Calendar.getInstance().apply { timeInMillis = config.lastUsedDate }
        val currentCalendar = java.util.Calendar.getInstance().apply { timeInMillis = now }

        val isSameDay =
                lastUsedCalendar.get(java.util.Calendar.YEAR) ==
                        currentCalendar.get(java.util.Calendar.YEAR) &&
                        lastUsedCalendar.get(java.util.Calendar.DAY_OF_YEAR) ==
                                currentCalendar.get(java.util.Calendar.DAY_OF_YEAR)

        val effectiveUsedMinutes = if (isSameDay) config.usedTimeMinutes else 0

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                        text = "Access Time for $ruleName",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Timer Progress Circle or Summary
                Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                                progress = {
                                        if (config.timeLimitMinutes > 0)
                                                effectiveUsedMinutes.toFloat() /
                                                        config.timeLimitMinutes.toFloat()
                                        else 0f
                                },
                                modifier = Modifier.size(120.dp),
                                color = KavachPurple,
                                trackColor = Color.White.copy(alpha = 0.1f),
                                strokeWidth = 8.dp,
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                        text = "${effectiveUsedMinutes}m",
                                        style =
                                                MaterialTheme.typography.headlineMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                ),
                                        color = Color.White
                                )
                                Text(
                                        text = "of ${config.timeLimitMinutes}m used",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.6f)
                                )
                        }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Days Row
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                        val days = listOf("S", "M", "T", "W", "T", "F", "S")
                        days.forEachIndexed { index, day ->
                                val isSelected = config.selectedDays.getOrElse(index) { '0' } == '1'
                                DayCircle(day = day, isSelected = isSelected, onClick = {})
                        }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(
                                onClick = onBlockForToday,
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = KavachError.copy(alpha = 0.2f),
                                                contentColor = KavachError
                                        ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).height(50.dp)
                        ) { Text("Block Today", maxLines = 1) }

                        if (canEdit) {
                                Button(
                                        onClick = onEdit,
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = KavachPurple,
                                                        contentColor = Color.White
                                                ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.weight(1f).height(50.dp)
                                ) { Text("Edit") }
                        }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onClose) {
                        Text("Close", color = Color.White.copy(alpha = 0.5f))
                }
        }
}

@Composable
fun EditAccessTimeContent(
        ruleName: String,
        initialHours: Int,
        initialMinutes: Int,
        selectedDays: Set<Int>,
        onDaysChanged: (Set<Int>) -> Unit,
        onTimeChanged: (Int, Int) -> Unit,
        onCancel: () -> Unit,
        onDone: () -> Unit
) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                        text = "Set timer for",
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                )
                Text(
                        text = ruleName,
                        style =
                                MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Days Selection
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                        val days = listOf("S", "M", "T", "W", "T", "F", "S")
                        days.forEachIndexed { index, day ->
                                val isSelected = selectedDays.contains(index)
                                DayCircle(
                                        day = day,
                                        isSelected = isSelected,
                                        onClick = {
                                                val newSelection =
                                                        if (isSelected) selectedDays - index
                                                        else selectedDays + index
                                                onDaysChanged(newSelection)
                                        }
                                )
                        }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))

                // Time Picker (Custom Wheel-ish)
                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth().height(150.dp)
                ) {
                        WheelPicker(
                                range = 0..23,
                                initialValue = initialHours,
                                onValueChange = { onTimeChanged(it, initialMinutes) }
                        )
                        Text(
                                ":",
                                style =
                                        MaterialTheme.typography.headlineLarge.copy(
                                                color = Color.White
                                        ),
                                modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        WheelPicker(
                                range = 0..59,
                                initialValue = initialMinutes,
                                onValueChange = { onTimeChanged(initialHours, it) }
                        )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(
                                onClick = onCancel,
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = Color.Transparent,
                                                contentColor = Color.White.copy(alpha = 0.6f)
                                        ),
                                modifier = Modifier.weight(1f)
                        ) { Text("Cancel") }

                        Button(
                                onClick = onDone,
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = KavachPurple,
                                                contentColor = Color.White
                                        ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).height(50.dp)
                        ) { Text("Done", fontWeight = FontWeight.Bold) }
                }
        }
}

@Composable
fun DayCircle(day: String, isSelected: Boolean, onClick: () -> Unit) {
        val backgroundColor = if (isSelected) KavachPurple else Color.Transparent
        val borderColor = if (isSelected) KavachPurple else Color.White.copy(alpha = 0.3f)
        val textColor = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f)

        Box(
                modifier =
                        Modifier.size(36.dp)
                                .clip(CircleShape)
                                .background(backgroundColor)
                                .border(1.dp, borderColor, CircleShape)
                                .clickable { onClick() },
                contentAlignment = Alignment.Center
        ) {
                Text(
                        text = day,
                        style =
                                MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold
                                ),
                        color = textColor
                )
        }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(range: IntRange, initialValue: Int, onValueChange: (Int) -> Unit) {
        val listState =
                rememberLazyListState(
                        initialFirstVisibleItemIndex =
                                Int.MAX_VALUE / 2 - (Int.MAX_VALUE / 2 % range.count()) +
                                        range.indexOf(initialValue) - 1
                )
        val haptic = LocalHapticFeedback.current
        val itemHeight = 40.dp

        // Calculate snapped item
        LaunchedEffect(listState.isScrollInProgress) {
                if (!listState.isScrollInProgress) {
                        val layoutInfo = listState.layoutInfo
                        val centerOffset = layoutInfo.viewportEndOffset / 2
                        val centerItem =
                                layoutInfo.visibleItemsInfo.minByOrNull {
                                        kotlin.math.abs((it.offset + it.size / 2) - centerOffset)
                                }

                        if (centerItem != null) {
                                val index = centerItem.index % range.count()
                                val value = range.elementAt(index)
                                onValueChange(value)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                }
        }

        Box(modifier = Modifier.height(120.dp).width(60.dp), contentAlignment = Alignment.Center) {
                LazyColumn(
                        state = listState,
                        flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                ) {
                        items(Int.MAX_VALUE) { index ->
                                val itemValue = range.elementAt(index % range.count())
                                val isSelected =
                                        itemValue ==
                                                initialValue // Approximation, improved with derived
                                // state usually

                                val alpha = if (isSelected) 1f else 0.3f
                                Text(
                                        text = itemValue.toString().padStart(2, '0'),
                                        style =
                                                MaterialTheme.typography.headlineMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White.copy(alpha = alpha)
                                                ),
                                        modifier =
                                                Modifier.height(itemHeight).padding(vertical = 2.dp)
                                )
                        }
                }

                // Selection Overlay
                // Box(modifier =
                // Modifier.fillMaxWidth().height(itemHeight).background(Color.White.copy(alpha =
                // 0.1f)))
        }
}
