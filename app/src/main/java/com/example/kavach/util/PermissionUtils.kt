package com.example.kavach.util

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.PowerManager
import android.provider.Settings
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
}
