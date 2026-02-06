package com.kavach.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kavach.app.data.repository.KavachRepository
import com.kavach.app.ui.components.BatteryProtectionDialog
import com.kavach.app.ui.components.KavachCompactConfigItem
import com.kavach.app.ui.components.shared.KavachGlassCard
import com.kavach.app.ui.components.shared.KavachGlassInfoDialog
import com.kavach.app.ui.components.shared.RuleInfo
import com.kavach.app.ui.theme.KavachBackgroundGradient
import com.kavach.app.ui.theme.KavachPurple
import com.kavach.app.util.KavachPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GodModeScreen(onBack: () -> Unit) {
        val context = LocalContext.current
        var infoDialogData by remember { mutableStateOf<RuleInfo?>(null) }

        // Repository State
        val isLocked by remember { derivedStateOf { KavachPreferences.isLocked(context) } }
        val isExperimentalModeEnabled by KavachRepository.isExperimentalModeEnabled.collectAsState()
        val isBatteryProtectionEnabled by
                KavachRepository.isBatteryProtectionEnabled.collectAsState()
        val batteryProtectionConfig by KavachRepository.batteryProtectionConfig.collectAsState()

        BackHandler(onBack = onBack)

        Scaffold(
                topBar = {
                        TopAppBar(
                                title = {
                                        Text(
                                                "God Mode",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                        )
                                },
                                navigationIcon = {
                                        IconButton(onClick = onBack) {
                                                Icon(
                                                        imageVector =
                                                                Icons.AutoMirrored.Filled.ArrowBack,
                                                        contentDescription = "Back",
                                                        tint = Color.White
                                                )
                                        }
                                },
                                actions = {
                                        // Main Toggle for Experimental Mode
                                        Switch(
                                                modifier = Modifier.padding(end = 16.dp),
                                                checked = isExperimentalModeEnabled,
                                                onCheckedChange = {
                                                        KavachRepository
                                                                .updateExperimentalModeEnabled(it)
                                                        if (!it) {
                                                                onBack() // Exit screen if disabled
                                                        }
                                                },
                                                colors =
                                                        SwitchDefaults.colors(
                                                                checkedThumbColor = Color.White,
                                                                checkedTrackColor = KavachPurple,
                                                                uncheckedThumbColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.6f
                                                                        ),
                                                                uncheckedTrackColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.1f
                                                                        )
                                                        )
                                        )
                                },
                                colors =
                                        TopAppBarDefaults.topAppBarColors(
                                                containerColor = Color.Transparent
                                        )
                        )
                },
                containerColor = Color.Transparent
        ) { padding ->
                Box(
                        modifier =
                                Modifier.fillMaxSize()
                                        .background(brush = KavachBackgroundGradient)
                                        .padding(padding)
                ) {
                        Column(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .verticalScroll(rememberScrollState())
                                                .padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                                // Warning Banner
                                Box(
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .background(
                                                                Color(0xFFfbbf24)
                                                                        .copy(alpha = 0.1f),
                                                                MaterialTheme.shapes.medium
                                                        )
                                                        .padding(16.dp)
                                ) {
                                        Text(
                                                text =
                                                        "These features provide extreme control and safety for power users. Use with responsibility.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFFfbbf24)
                                        )
                                }

                                // Battery Protection Section (Moved from RulesScreen)
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Text(
                                                text = "BATTERY OPTIMIZATION",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = KavachPurple,
                                                letterSpacing = 1.sp,
                                                modifier = Modifier.padding(start = 8.dp)
                                        )

                                        KavachGlassCard {
                                                val showBatteryDialog = remember {
                                                        mutableStateOf(false)
                                                }

                                                KavachCompactConfigItem(
                                                        title = "Smart Battery Protection",
                                                        onActionClick = {
                                                                showBatteryDialog.value = true
                                                        },
                                                        onLongPress = {
                                                                infoDialogData =
                                                                        RuleInfo(
                                                                                title =
                                                                                        "Smart Battery Protection",
                                                                                description =
                                                                                        "Configure rules for low battery scenarios. Tap the settings icon to set thresholds and actions."
                                                                        )
                                                        }
                                                )

                                                if (showBatteryDialog.value) {
                                                        BatteryProtectionDialog(
                                                                initialConfigRaw =
                                                                        batteryProtectionConfig,
                                                                initialEnabled =
                                                                        isBatteryProtectionEnabled,
                                                                isLocked = isLocked,
                                                                onSave = { newConfig, enabled ->
                                                                        KavachPreferences
                                                                                .setBatteryProtectionConfig(
                                                                                        context,
                                                                                        newConfig
                                                                                )
                                                                        KavachPreferences
                                                                                .setBatteryProtectionEnabled(
                                                                                        context,
                                                                                        enabled
                                                                                )
                                                                },
                                                                onDismiss = {
                                                                        showBatteryDialog.value =
                                                                                false
                                                                }
                                                        )
                                                }
                                        }
                                }
                        }

                        if (infoDialogData != null) {
                                KavachGlassInfoDialog(
                                        info = infoDialogData!!,
                                        onDismiss = { infoDialogData = null }
                                )
                        }
                }
        }
}
