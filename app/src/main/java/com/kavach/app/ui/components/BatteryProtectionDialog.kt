package com.kavach.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kavach.app.data.models.BatteryConfigParser
import com.kavach.app.data.models.BatteryProtectionAction
import com.kavach.app.data.models.BatteryProtectionRule
import com.kavach.app.ui.components.shared.KavachDialog
import com.kavach.app.ui.theme.KavachBlueDark
import com.kavach.app.ui.theme.KavachGlassGradient
import com.kavach.app.ui.theme.KavachPurple

@Composable
fun BatteryProtectionDialog(
        initialConfigRaw: String,
        initialEnabled: Boolean = false,
        isLocked: Boolean = false,
        onSave: (String, Boolean) -> Unit,
        onDismiss: () -> Unit
) {
        var rules by remember { mutableStateOf(BatteryConfigParser.deserialize(initialConfigRaw)) }
        // Ensure default rules are populated if empty
        if (rules.isEmpty()) {
                rules = BatteryConfigParser.getDefaultConfig()
        }
        var isEnabled by remember { mutableStateOf(initialEnabled) }
        var showConfirmation by remember { mutableStateOf(false) }
        var showInfoDialog by remember { mutableStateOf(false) }

        if (showInfoDialog) {
                BatteryInfoDialog(onDismiss = { showInfoDialog = false })
        }

        if (showConfirmation) {
                KavachDialog(onDismissRequest = { showConfirmation = false }) {
                        Text(
                                text = "Confirm Battery Lock",
                                style =
                                        MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                        )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                                text =
                                        if (isLocked)
                                                "You are about to enable Smart Battery Lock while a strict blocking session is active.\n\nOnce saved, you CANNOT disable this or change settings until your blocking session ends."
                                        else
                                                "You are enabling Smart Battery Lock.\n\nYour device features will be limited based on the battery level configuration.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                        ) {
                                Button(
                                        onClick = { showConfirmation = false },
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = Color.Transparent
                                                )
                                ) { Text("Cancel", color = Color.White.copy(alpha = 0.7f)) }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                        onClick = {
                                                onSave(
                                                        BatteryConfigParser.serialize(rules),
                                                        isEnabled
                                                )
                                                showConfirmation = false
                                                onDismiss()
                                        },
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = KavachPurple
                                                )
                                ) {
                                        Text(
                                                "Enable",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                        )
                                }
                        }
                }
        }

        Dialog(
                onDismissRequest = onDismiss,
                properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
                Box(
                        modifier =
                                Modifier.fillMaxWidth(0.95f)
                                        .background(
                                                brush = KavachGlassGradient,
                                                shape = RoundedCornerShape(24.dp)
                                        )
                                        .border(
                                                width = 1.dp,
                                                brush =
                                                        Brush.verticalGradient(
                                                                colors =
                                                                        listOf(
                                                                                Color.White.copy(
                                                                                        alpha = 0.2f
                                                                                ),
                                                                                Color.White.copy(
                                                                                        alpha =
                                                                                                0.05f
                                                                                )
                                                                        )
                                                        ),
                                                shape = RoundedCornerShape(24.dp)
                                        )
                                        .clip(RoundedCornerShape(24.dp))
                ) {
                        Column(
                                modifier =
                                        Modifier.background(KavachBlueDark.copy(alpha = 0.95f))
                                                .padding(24.dp)
                                                .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                                // Header
                                Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                ) {
                                        Box(
                                                modifier =
                                                        Modifier.size(40.dp)
                                                                .background(
                                                                        KavachPurple.copy(
                                                                                alpha = 0.2f
                                                                        ),
                                                                        CircleShape
                                                                )
                                                                .border(
                                                                        1.dp,
                                                                        KavachPurple.copy(
                                                                                alpha = 0.5f
                                                                        ),
                                                                        CircleShape
                                                                ),
                                                contentAlignment = Alignment.Center
                                        ) {
                                                Icon(
                                                        imageVector = Icons.Default.BatteryAlert,
                                                        contentDescription = null,
                                                        tint = KavachPurple
                                                )
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Text(
                                                text = "Smart Battery Lock",
                                                style =
                                                        MaterialTheme.typography.titleLarge.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White
                                                        )
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        IconButton(onClick = { showInfoDialog = true }) {
                                                Icon(
                                                        imageVector = Icons.Default.Info,
                                                        contentDescription = "Info",
                                                        tint = Color.White.copy(alpha = 0.7f)
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // Enable Toggle
                                Row(
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .background(
                                                                Color.White.copy(alpha = 0.05f),
                                                                RoundedCornerShape(12.dp)
                                                        )
                                                        .padding(
                                                                horizontal = 16.dp,
                                                                vertical = 12.dp
                                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                        Column {
                                                Text(
                                                        text = "Enable Protection",
                                                        style =
                                                                MaterialTheme.typography.bodyLarge
                                                                        .copy(
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .Medium
                                                                        ),
                                                        color = Color.White
                                                )
                                                if (isLocked && isEnabled) {
                                                        Text(
                                                                text = "Locked by session",
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .labelSmall,
                                                                color = KavachPurple
                                                        )
                                                }
                                        }

                                        Switch(
                                                checked = isEnabled,
                                                onCheckedChange = {
                                                        // Allow enabling even if global lock is on,
                                                        // but DON'T allow disabling if global lock
                                                        // is on AND it was already enabled
                                                        if (!isLocked || !isEnabled) {
                                                                isEnabled = it
                                                        }
                                                },
                                                enabled =
                                                        !(isLocked &&
                                                                initialEnabled), // Disable toggle
                                                // ONLY if locked
                                                // AND initially
                                                // enabled
                                                colors =
                                                        SwitchDefaults.colors(
                                                                checkedThumbColor = Color.White,
                                                                checkedTrackColor = KavachPurple,
                                                                uncheckedThumbColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.6f
                                                                        ),
                                                                uncheckedTrackColor =
                                                                        Color.Black.copy(
                                                                                alpha = 0.3f
                                                                        )
                                                        )
                                        )
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Presets
                                Text(
                                        text = "PRESETS",
                                        style = MaterialTheme.typography.labelMedium,
                                        color =
                                                KavachPurple.copy(
                                                        alpha = if (isEnabled) 1f else 0.5f
                                                ),
                                        modifier = Modifier.align(Alignment.Start)
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                        PresetButton(
                                                "Gentle",
                                                enabled = isEnabled && !(isLocked && initialEnabled)
                                        ) { rules = BatteryConfigParser.getGentleConfig() }
                                        PresetButton(
                                                "Balanced",
                                                enabled = isEnabled && !(isLocked && initialEnabled)
                                        ) { rules = BatteryConfigParser.getBalancedConfig() }
                                        PresetButton(
                                                "Strict",
                                                enabled = isEnabled && !(isLocked && initialEnabled)
                                        ) { rules = BatteryConfigParser.getStrictConfig() }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Rules List
                                Text(
                                        text = "CONFIGURATION",
                                        style = MaterialTheme.typography.labelMedium,
                                        color =
                                                KavachPurple.copy(
                                                        alpha = if (isEnabled) 1f else 0.5f
                                                ),
                                        modifier = Modifier.align(Alignment.Start)
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        rules.forEach { rule ->
                                                BatteryRuleRow(
                                                        rule = rule,
                                                        isLocked =
                                                                !isEnabled ||
                                                                        (isLocked &&
                                                                                initialEnabled),
                                                        onActionSelected = { newAction ->
                                                                if (isEnabled &&
                                                                                !(isLocked &&
                                                                                        initialEnabled)
                                                                ) {
                                                                        rules =
                                                                                rules.map {
                                                                                        if (it.level ==
                                                                                                        rule.level
                                                                                        )
                                                                                                it.copy(
                                                                                                        action =
                                                                                                                newAction
                                                                                                )
                                                                                        else it
                                                                                }
                                                                }
                                                        }
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(32.dp))

                                // Actions
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                        Button(
                                                onClick = onDismiss,
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor = Color.Transparent
                                                        ),
                                                modifier = Modifier.weight(1f)
                                        ) { Text("Cancel", color = Color.White.copy(alpha = 0.7f)) }

                                        Button(
                                                onClick = {
                                                        if (isLocked && initialEnabled) {
                                                                // Locked and already enabled: do
                                                                // nothing but closing
                                                                onDismiss()
                                                        } else {
                                                                // Either !isLocked, or (isLocked
                                                                // and !initialEnabled)
                                                                if (isEnabled) {
                                                                        // Enabling/Updating -> Show
                                                                        // Confirmation
                                                                        showConfirmation = true
                                                                } else {
                                                                        // Disabling (only possible
                                                                        // if !isLocked) -> Save
                                                                        // immediately
                                                                        onSave(
                                                                                BatteryConfigParser
                                                                                        .serialize(
                                                                                                rules
                                                                                        ),
                                                                                isEnabled
                                                                        )
                                                                        onDismiss()
                                                                }
                                                        }
                                                },
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor =
                                                                        if (isLocked &&
                                                                                        initialEnabled
                                                                        )
                                                                                KavachPurple.copy(
                                                                                        alpha = 0.5f
                                                                                )
                                                                        else KavachPurple
                                                        ),
                                                enabled = true,
                                                modifier = Modifier.weight(1f)
                                        ) {
                                                Text(
                                                        if (isLocked && initialEnabled) "Locked"
                                                        else "Save",
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                )
                                        }
                                }
                        }
                }
        }
}

@Composable
fun BatteryInfoDialog(onDismiss: () -> Unit) {
        Dialog(onDismissRequest = onDismiss) {
                Box(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .background(KavachBlueDark, RoundedCornerShape(24.dp))
                                        .border(
                                                1.dp,
                                                KavachPurple.copy(alpha = 0.3f),
                                                RoundedCornerShape(24.dp)
                                        )
                                        .padding(24.dp)
                ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                        "Understanding Modes",
                                        style =
                                                MaterialTheme.typography.titleLarge.copy(
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold
                                                )
                                )
                                Spacer(modifier = Modifier.height(24.dp))

                                InfoRow(
                                        title = "Notify Only",
                                        desc =
                                                "Get a simple notification when battery reaches this level.",
                                        color = Color.White
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                InfoRow(
                                        title = "Warning",
                                        desc =
                                                "Shows a full-screen warning overlay that can be dismissed. Useful for casual reminders.",
                                        color = Color(0xFFfbbf24)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                InfoRow(
                                        title = "Strict Block",
                                        desc =
                                                "COMPLETELY BLOCKS usage until you charge your phone. No dismissal allowed.",
                                        color = Color(0xFFef4444)
                                )

                                Spacer(modifier = Modifier.height(32.dp))
                                Button(
                                        onClick = onDismiss,
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = KavachPurple
                                                ),
                                        modifier = Modifier.fillMaxWidth()
                                ) { Text("Got it", color = Color.White) }
                        }
                }
        }
}

@Composable
fun InfoRow(title: String, desc: String, color: Color) {
        Row(verticalAlignment = Alignment.Top) {
                Box(
                        modifier =
                                Modifier.size(8.dp)
                                        .padding(top = 6.dp)
                                        .background(color, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                        Text(
                                title,
                                style =
                                        MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = color
                                        )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                                desc,
                                style =
                                        MaterialTheme.typography.bodyMedium.copy(
                                                color = Color.White.copy(alpha = 0.7f)
                                        )
                        )
                }
        }
}

@Composable
fun PresetButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
        Button(
                onClick = onClick,
                enabled = enabled,
                colors =
                        ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.1f),
                                disabledContainerColor = Color.White.copy(alpha = 0.05f),
                                disabledContentColor = Color.White.copy(alpha = 0.4f)
                        ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(36.dp)
        ) {
                Text(
                        text,
                        fontSize = 12.sp,
                        color = if (enabled) Color.White else Color.White.copy(alpha = 0.4f)
                )
        }
}

@Composable
fun BatteryRuleRow(
        rule: BatteryProtectionRule,
        isLocked: Boolean = false,
        onActionSelected: (BatteryProtectionAction) -> Unit
) {
        Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                        Modifier.fillMaxWidth()
                                .background(
                                        Color.White.copy(alpha = 0.05f),
                                        RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp)
        ) {
                Text(
                        text = "${rule.level}%",
                        style =
                                MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                ),
                        color = Color.White,
                        modifier = Modifier.width(48.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                ActionDropdown(
                        currentAction = rule.action,
                        isLocked = isLocked,
                        onActionSelected = onActionSelected
                )
        }
}

@Composable
fun ActionDropdown(
        currentAction: BatteryProtectionAction,
        isLocked: Boolean = false,
        onActionSelected: (BatteryProtectionAction) -> Unit
) {
        var expanded by remember { mutableStateOf(false) }

        Box {
                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                                Modifier.clickable(enabled = !isLocked) { expanded = true }
                                        .background(
                                                Color.White.copy(
                                                        alpha = if (isLocked) 0.05f else 0.1f
                                                ),
                                                RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                        Text(
                                text = currentAction.getDisplayName(),
                                style = MaterialTheme.typography.bodyMedium,
                                color =
                                        when (currentAction) {
                                                BatteryProtectionAction.STRICT ->
                                                        Color(0xFFef4444) // Red for Strict
                                                BatteryProtectionAction.WARN ->
                                                        Color(0xFFfbbf24) // Amber for Warn
                                                else -> Color.White
                                        }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                                Icons.Default.ArrowDropDown,
                                null,
                                tint = Color.White.copy(alpha = 0.5f),
                                modifier = Modifier.size(16.dp)
                        )
                }

                DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(KavachBlueDark)
                ) {
                        BatteryProtectionAction.values().forEach { action ->
                                DropdownMenuItem(
                                        text = {
                                                Text(action.getDisplayName(), color = Color.White)
                                        },
                                        onClick = {
                                                onActionSelected(action)
                                                expanded = false
                                        }
                                )
                        }
                }
        }
}
