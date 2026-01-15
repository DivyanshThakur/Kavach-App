package com.example.kavach

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.admin.KavachDeviceAdminReceiver
import com.example.kavach.service.PowerMenuAccessibilityService
import com.example.kavach.ui.theme.KavachTheme
import com.example.kavach.util.KavachPreferences

class MainActivity : ComponentActivity() {

    private val deviceAdminLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ ->
                // Refresh UI after returning from device admin settings
            }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KavachTheme {
                KavachApp(
                        onRequestDeviceAdmin = { requestDeviceAdmin() },
                        onOpenAccessibilitySettings = { openAccessibilitySettings() },
                        onRequestBatteryOptimization = { requestBatteryOptimization() }
                )
            }
        }
    }

    private fun requestDeviceAdmin() {
        val componentName = ComponentName(this, KavachDeviceAdminReceiver::class.java)
        val intent =
                Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                    putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, componentName)
                    putExtra(
                            DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                            "Kavach needs device admin access to protect your device from unauthorized power actions."
                    )
                }
        deviceAdminLauncher.launch(intent)
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
        Toast.makeText(this, "Please enable Kavach in Accessibility settings", Toast.LENGTH_LONG)
                .show()
    }

    private fun requestBatteryOptimization() {
        val intent =
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // Trigger recomposition by invalidating
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KavachApp(
        onRequestDeviceAdmin: () -> Unit,
        onOpenAccessibilitySettings: () -> Unit,
        onRequestBatteryOptimization: () -> Unit
) {
    val context = LocalContext.current
    var isBlockingEnabled by remember {
        mutableStateOf(KavachPreferences.isBlockingEnabled(context))
    }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    // Check permission states
    val isAccessibilityEnabled = remember(refreshTrigger) { isAccessibilityServiceEnabled(context) }
    val isDeviceAdminEnabled = remember(refreshTrigger) { isDeviceAdminActive(context) }
    val isBatteryOptimizationDisabled =
            remember(refreshTrigger) { isBatteryOptimizationIgnored(context) }

    // Refresh states when window gains focus
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(500)
        refreshTrigger++
    }

    Scaffold(
            topBar = {
                TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = Color(0xFF8e2de2),
                                        modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                        text = "Kavach",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp
                                )
                            }
                        },
                        colors =
                                TopAppBarDefaults.topAppBarColors(
                                        containerColor = Color.Transparent
                                )
                )
            }
    ) { innerPadding ->
        Column(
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
                                .padding(innerPadding)
                                .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Main toggle card
            Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors =
                            CardDefaults.cardColors(
                                    containerColor = Color.White.copy(alpha = 0.08f)
                            ),
                    shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                                text = "Block Phone Reboot",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                                text =
                                        if (isBlockingEnabled) "Protection active"
                                        else "Protection disabled",
                                fontSize = 14.sp,
                                color =
                                        if (isBlockingEnabled) Color(0xFF4ade80)
                                        else Color.White.copy(alpha = 0.5f)
                        )
                    }
                    Switch(
                            checked = isBlockingEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && !isAccessibilityEnabled) {
                                    Toast.makeText(
                                                    context,
                                                    "Please enable Accessibility Service first",
                                                    Toast.LENGTH_SHORT
                                            )
                                            .show()
                                    onOpenAccessibilitySettings()
                                    return@Switch
                                }
                                isBlockingEnabled = enabled
                                KavachPreferences.setBlockingEnabled(context, enabled)
                            },
                            colors =
                                    SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = Color(0xFF8e2de2),
                                            uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                                            uncheckedTrackColor = Color.White.copy(alpha = 0.2f)
                                    )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                    text = "Required Permissions",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(start = 4.dp)
            )

            // Permission cards
            PermissionCard(
                    icon = Icons.Default.Accessibility,
                    title = "Accessibility Service",
                    description = "Required to detect power menu",
                    isEnabled = isAccessibilityEnabled,
                    onClick = {
                        onOpenAccessibilitySettings()
                        // Schedule refresh
                        refreshTrigger++
                    }
            )

            PermissionCard(
                    icon = Icons.Default.AdminPanelSettings,
                    title = "Device Admin",
                    description = "Prevents app uninstall",
                    isEnabled = isDeviceAdminEnabled,
                    onClick = {
                        onRequestDeviceAdmin()
                        refreshTrigger++
                    }
            )

            PermissionCard(
                    icon = Icons.Default.BatteryChargingFull,
                    title = "Battery Optimization",
                    description = "Keep app running in background",
                    isEnabled = isBatteryOptimizationDisabled,
                    onClick = {
                        onRequestBatteryOptimization()
                        refreshTrigger++
                    }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Status indicator
            Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors =
                            CardDefaults.cardColors(
                                    containerColor =
                                            if (isBlockingEnabled && isAccessibilityEnabled)
                                                    Color(0xFF4ade80).copy(alpha = 0.15f)
                                            else Color(0xFFef4444).copy(alpha = 0.15f)
                            ),
                    shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                            imageVector =
                                    if (isBlockingEnabled && isAccessibilityEnabled)
                                            Icons.Default.CheckCircle
                                    else Icons.Default.Warning,
                            contentDescription = null,
                            tint =
                                    if (isBlockingEnabled && isAccessibilityEnabled)
                                            Color(0xFF4ade80)
                                    else Color(0xFFef4444),
                            modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                            text =
                                    if (isBlockingEnabled && isAccessibilityEnabled)
                                            "Your device is protected"
                                    else "Protection not active",
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionCard(
        icon: ImageVector,
        title: String,
        description: String,
        isEnabled: Boolean,
        onClick: () -> Unit
) {
    Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(12.dp)
    ) {
        Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isEnabled) Color(0xFF4ade80) else Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                )
                Text(text = description, fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
            }
            Icon(
                    imageVector =
                            if (isEnabled) Icons.Default.CheckCircle
                            else Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = if (isEnabled) Color(0xFF4ade80) else Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(20.dp)
            )
        }
    }
}

// Helper functions
fun isAccessibilityServiceEnabled(context: Context): Boolean {
    val enabledServices =
            Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
                    ?: return false

    val serviceName =
            "${context.packageName}/${PowerMenuAccessibilityService::class.java.canonicalName}"
    return enabledServices.contains(serviceName, ignoreCase = true)
}

fun isDeviceAdminActive(context: Context): Boolean {
    val devicePolicyManager =
            context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    val componentName = ComponentName(context, KavachDeviceAdminReceiver::class.java)
    return devicePolicyManager.isAdminActive(componentName)
}

fun isBatteryOptimizationIgnored(context: Context): Boolean {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    return powerManager.isIgnoringBatteryOptimizations(context.packageName)
}
