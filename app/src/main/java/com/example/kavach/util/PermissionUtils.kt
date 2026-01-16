package com.example.kavach.util

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.kavach.admin.KavachDeviceAdminReceiver
import com.example.kavach.service.PowerMenuAccessibilityService

object PermissionUtils {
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

  // Notification Permission (Android 13+)
  fun isNotificationPermissionGranted(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) ==
              PackageManager.PERMISSION_GRANTED
    } else {
      // Notification permission is not required on Android 12 and below
      true
    }
  }
}
