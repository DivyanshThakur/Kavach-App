package com.kavach.app.util

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.PowerManager
import com.kavach.app.admin.KavachDeviceAdminReceiver
import com.kavach.app.service.PowerMenuAccessibilityService

object PermissionUtils {
  fun isAccessibilityServiceEnabled(context: Context): Boolean {
    val am =
            context.getSystemService(Context.ACCESSIBILITY_SERVICE) as
                    android.view.accessibility.AccessibilityManager
    val enabledServices =
            am.getEnabledAccessibilityServiceList(
                    android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK
            )

    val serviceName = PowerMenuAccessibilityService::class.java.name
    return enabledServices.any {
      it.resolveInfo.serviceInfo.packageName == context.packageName &&
              it.resolveInfo.serviceInfo.name == serviceName
    }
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
