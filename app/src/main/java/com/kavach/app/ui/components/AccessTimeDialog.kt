package com.kavach.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale // Added
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp // Added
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
                                emptySet() // Default: no days selected
                        }
                )
        }

        val initialMinutes = initialConfig?.timeLimitMinutes ?: 0
        var hours by remember { mutableIntStateOf(initialMinutes / 60) }
        var minutes by remember { mutableIntStateOf(initialMinutes % 60) }

        // Fix: If config loads asynchronously (initially null), switch to VIEW mode once available.
        // Also ensure edit state variables are synced with the loaded config.
        LaunchedEffect(initialConfig) {
                if (initialConfig != null) {
                        mode = AccessTimeMode.VIEW

                        // Sync Edit State
                        selectedDays =
                                initialConfig
                                        .selectedDays
                                        .mapIndexed { index, c -> if (c == '1') index else -1 }
                                        .filter { it != -1 }
                                        .toSet()

                        val totalMins = initialConfig.timeLimitMinutes
                        hours = totalMins / 60
                        minutes = totalMins % 60
                }
        }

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
                } else if (mode == AccessTimeMode.VIEW && initialConfig == null && !canEdit) {
                        // Blocker is ON, but no rule exists. Show "Cannot add" message.
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = KavachPurple,
                                        modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                        text = "Blocker Active",
                                        style =
                                                MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                ),
                                        color = Color.White
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                        text =
                                                "You cannot add new access time rules while the global blocker is active.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.7f),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                        onClick = onDismiss,
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor =
                                                                Color.White.copy(alpha = 0.1f),
                                                        contentColor = Color.White
                                                ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) { Text("Close") }
                        }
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
                                                                        ?: ruleId.lowercase(),
                                                        timeLimitMinutes = totalMinutes,
                                                        selectedDays = daysStr,
                                                        usedTimeMinutes =
                                                                initialConfig?.usedTimeMinutes ?: 0,
                                                        lastUsedDate = initialConfig?.lastUsedDate
                                                                        ?: System.currentTimeMillis(),
                                                        isBlockedForToday = false
                                                )
                                        )
                                        // Mode switch handled by LaunchedEffect(initialConfig)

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

        val dayOfWeekIndex = currentCalendar.get(java.util.Calendar.DAY_OF_WEEK) - 1 // 0=Sun
        val isDayAllowed = config.selectedDays.getOrElse(dayOfWeekIndex) { '0' } == '1'

        val effectiveUsedMinutes = if (isSameDay) config.usedTimeMinutes else 0

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                        text = "Access Time for $ruleName",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (isDayAllowed) {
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
                                                text = formatDuration(effectiveUsedMinutes),
                                                style =
                                                        MaterialTheme.typography.headlineMedium
                                                                .copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                        )
                                        Text(
                                                text =
                                                        "of ${formatDuration(config.timeLimitMinutes)} used",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.6f)
                                        )
                                }
                        }
                } else {
                        // "Blocked on this day" UI
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                                imageVector =
                                                        androidx.compose.material.icons.Icons
                                                                .Default.Lock,
                                                contentDescription = "Blocked",
                                                tint = KavachError,
                                                modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                                text = "Locked",
                                                style =
                                                        MaterialTheme.typography.headlineSmall.copy(
                                                                fontWeight = FontWeight.Bold
                                                        ),
                                                color = Color.White
                                        )
                                        Text(
                                                text = "No access today",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.6f)
                                        )
                                }
                        }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Days Row
                PaddingValues(horizontal = 16.dp).let {
                        SegmentedDayPicker(
                                selectedDays =
                                        config.selectedDays
                                                .mapIndexed { i, c -> if (c == '1') i else -1 }
                                                .filter { it != -1 }
                                                .toSet(),
                                onDaysChanged = {}, // Read-only in View mode
                                enabled = false
                        )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (isDayAllowed) {
                                Button(
                                        onClick = onBlockForToday,
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor =
                                                                KavachError.copy(alpha = 0.2f),
                                                        contentColor = KavachError
                                                ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.weight(1f).height(50.dp)
                                ) { Text("Block Today", maxLines = 1) }
                        } else {
                                // Placeholder spacer if we want to keep layout or just have Edit
                                // button take full width?
                                // User said "complete block... new UI... block today irrelevant".
                                // If block today is gone, Edit button should still be there.
                                // If we hide BlockToday, Edit button will stretch if we don't
                                // handle weight.
                                // Or we could center the Edit button.
                                // Let's leave Edit button as weight(1f) but it needs a companion or
                                // fill width?
                                // If isDayAllowed is false, we only show Edit button.
                                // So we can't use `weight(1f)` without a Row context or we make it
                                // fillMaxWidth.
                                // Changes below handle it.
                        }

                        if (canEdit) {
                                Button(
                                        onClick = onEdit,
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = KavachPurple,
                                                        contentColor = Color.White
                                                ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier =
                                                if (isDayAllowed) Modifier.weight(1f).height(50.dp)
                                                else Modifier.fillMaxWidth().height(50.dp)
                                ) { Text("Edit") }
                        }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                        onClick = onClose,
                        colors =
                                ButtonDefaults.buttonColors(
                                        containerColor = Color.White.copy(alpha = 0.1f),
                                        contentColor = Color.White
                                ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Close") }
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
                PaddingValues(horizontal = 16.dp).let {
                        SegmentedDayPicker(
                                selectedDays = selectedDays,
                                onDaysChanged = onDaysChanged
                        )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))

                // Time Picker (Custom Wheel-ish)
                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier =
                                Modifier.fillMaxWidth()
                                        .height(180.dp) // Increased height for labels
                ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                        text = "Hr",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(bottom = 8.dp)
                                )
                                WheelPicker(
                                        range = 0..23,
                                        initialValue = initialHours,
                                        onValueChange = { onTimeChanged(it, initialMinutes) }
                                )
                        }

                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 20.dp) // Align colon
                        ) {
                                Text(
                                        ":",
                                        style =
                                                MaterialTheme.typography.headlineLarge.copy(
                                                        color = Color.White
                                                ),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                        text = "Min",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(bottom = 8.dp)
                                )
                                WheelPicker(
                                        range = 0..59,
                                        initialValue = initialMinutes,
                                        onValueChange = { onTimeChanged(initialHours, it) }
                                )
                        }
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
fun SegmentedDayPicker(
        selectedDays: Set<Int>,
        onDaysChanged: (Set<Int>) -> Unit,
        enabled: Boolean = true
) {
        val days = listOf("S", "M", "T", "W", "T", "F", "S")

        Row(
                modifier =
                        Modifier.fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.1f),
                                        RoundedCornerShape(12.dp)
                                ),
                verticalAlignment = Alignment.CenterVertically
        ) {
                days.forEachIndexed { index, day ->
                        val isSelected = selectedDays.contains(index)

                        Box(
                                modifier =
                                        Modifier.weight(1f)
                                                .fillMaxHeight()
                                                .background(
                                                        if (isSelected) KavachPurple
                                                        else Color.Transparent
                                                )
                                                .clickable(enabled = enabled) {
                                                        val newSelection =
                                                                if (isSelected) selectedDays - index
                                                                else selectedDays + index
                                                        onDaysChanged(newSelection)
                                                },
                                contentAlignment = Alignment.Center
                        ) {
                                Text(
                                        text = day,
                                        style =
                                                MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight =
                                                                if (isSelected) FontWeight.Bold
                                                                else FontWeight.Normal
                                                ),
                                        color =
                                                if (isSelected) Color.White
                                                else Color.White.copy(alpha = 0.4f)
                                )
                        }

                        // Divider between items (not after the last one)
                        if (index < days.lastIndex) {
                                // Only show divider if neither adjacent item is selected (optional
                                // polish, usually simple divider is fine)
                                // Or just no divider if we want the "connected look" without lines.
                                // User said "connected without gap". Simple background block for
                                // selected items looks best.
                                // But let's add a subtle divider if not selected.
                                if (!isSelected && !selectedDays.contains(index + 1)) {
                                        Box(
                                                modifier =
                                                        Modifier.width(1.dp)
                                                                .fillMaxHeight(0.6f)
                                                                .background(
                                                                        Color.White.copy(
                                                                                alpha = 0.1f
                                                                        )
                                                                )
                                        )
                                }
                        }
                }
        }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(range: IntRange, initialValue: Int, onValueChange: (Int) -> Unit) {
        val count = range.count()
        val initialIndex = range.indexOf(initialValue)
        // Start in the middle
        val initialListIndex =
                (Int.MAX_VALUE / 2) - ((Int.MAX_VALUE / 2) % count) + initialIndex - 1

        val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialListIndex)
        val haptic = LocalHapticFeedback.current
        val itemHeight = 46.dp

        // We want 3 items visible. 46 * 3 = 138.
        // Box height 140.
        // (140 - 138) / 2 = 1.dp padding to center the block of 3 items.

        // Use derivedStateOf to calculate the currently centered item index in real-time
        val centeredIndex by remember {
                derivedStateOf {
                        val layoutInfo = listState.layoutInfo
                        if (layoutInfo.visibleItemsInfo.isEmpty()) return@derivedStateOf 0

                        val viewportCenter = layoutInfo.viewportEndOffset / 2

                        val centerItem =
                                layoutInfo.visibleItemsInfo.minByOrNull {
                                        kotlin.math.abs((it.offset + it.size / 2) - viewportCenter)
                                }
                        centerItem?.index ?: 0
                }
        }

        LaunchedEffect(listState.isScrollInProgress, centeredIndex) {
                if (!listState.isScrollInProgress) {
                        // Normalize the index to positive range
                        val normalizedIndex = ((centeredIndex % count) + count) % count
                        val value = range.elementAt(normalizedIndex)
                        if (value != initialValue) {
                                onValueChange(value)
                        }
                }
        }

        LaunchedEffect(centeredIndex) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }

        Box(modifier = Modifier.height(140.dp).width(70.dp), contentAlignment = Alignment.Center) {
                LazyColumn(
                        state = listState,
                        flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize(),
                        // Minimal padding to center the 3 items vertically
                        contentPadding = PaddingValues(vertical = 1.dp)
                ) {
                        items(Int.MAX_VALUE) { index ->
                                val itemValue = range.elementAt(index % count)
                                val isSelected = index == centeredIndex

                                // Improve selection visual
                                val alpha = if (isSelected) 1f else 0.3f
                                val scale =
                                        if (isSelected) 1.25f
                                        else 0.9f // Scale up slightly for emphasis

                                Box(
                                        modifier = Modifier.height(itemHeight),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Text(
                                                text = itemValue.toString().padStart(2, '0'),
                                                style =
                                                        MaterialTheme.typography.headlineMedium
                                                                .copy(
                                                                        fontWeight =
                                                                                if (isSelected)
                                                                                        FontWeight
                                                                                                .Bold
                                                                                else
                                                                                        FontWeight
                                                                                                .Medium,
                                                                        color =
                                                                                Color.White.copy(
                                                                                        alpha =
                                                                                                alpha
                                                                                ),
                                                                        fontSize = 32.sp
                                                                ),
                                                modifier = Modifier.scale(scale)
                                        )
                                }
                        }
                }
        }
}

private fun formatDuration(totalMinutes: Int): String {
        if (totalMinutes == 0) return "0m"
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return when {
                h > 0 && m > 0 -> "${h}h ${m}m"
                h > 0 -> "${h}h"
                else -> "${m}m"
        }
}
