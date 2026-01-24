package com.example.kavach.ui.components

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import com.example.kavach.data.models.BatteryConfigParser
import com.example.kavach.data.models.BatteryProtectionAction
import com.example.kavach.data.models.BatteryProtectionRule
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachGlassGradient
import com.example.kavach.ui.theme.KavachPurple

@Composable
fun BatteryProtectionDialog(
        initialConfigRaw: String,
        initialEnabled: Boolean = false,
        isLocked: Boolean = false,
        onSave: (String, Boolean) -> Unit,
        onDismiss: () -> Unit
) {
        var rules by remember { mutableStateOf(BatteryConfigParser.deserialize(initialConfigRaw)) }
        if (rules.isEmpty()) {
                rules = BatteryConfigParser.getDefaultConfig()
        }
        var isEnabled by remember { mutableStateOf(initialEnabled) }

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
                                        Text(
                                                text = "Enable Protection",
                                                style =
                                                        MaterialTheme.typography.bodyLarge.copy(
                                                                fontWeight = FontWeight.Medium
                                                        ),
                                                color = Color.White
                                        )
                                        Switch(
                                                checked = isEnabled,
                                                onCheckedChange = { if (!isLocked) isEnabled = it },
                                                enabled = !isLocked,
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
                                        PresetButton("Gentle", enabled = isEnabled && !isLocked) {
                                                rules = BatteryConfigParser.getGentleConfig()
                                        }
                                        PresetButton("Balanced", enabled = isEnabled && !isLocked) {
                                                rules = BatteryConfigParser.getBalancedConfig()
                                        }
                                        PresetButton("Strict", enabled = isEnabled && !isLocked) {
                                                rules = BatteryConfigParser.getStrictConfig()
                                        }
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
                                                        isLocked = isLocked || !isEnabled,
                                                        onActionSelected = { newAction ->
                                                                if (!isLocked && isEnabled) {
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
                                                        if (!isLocked) {
                                                                onSave(
                                                                        BatteryConfigParser
                                                                                .serialize(rules),
                                                                        isEnabled
                                                                )
                                                        }
                                                        onDismiss()
                                                },
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor =
                                                                        if (isLocked)
                                                                                KavachPurple.copy(
                                                                                        alpha = 0.5f
                                                                                )
                                                                        else KavachPurple
                                                        ),
                                                enabled = !isLocked,
                                                modifier = Modifier.weight(1f)
                                        ) {
                                                Text(
                                                        if (isLocked) "Locked" else "Save",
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
