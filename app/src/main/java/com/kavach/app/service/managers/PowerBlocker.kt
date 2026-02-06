package com.kavach.app.service.managers

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.kavach.app.data.repository.KavachRepository

class PowerBlocker(private val service: AccessibilityService, private val onBlock: () -> Unit) {
  companion object {
    private const val TAG = "PowerBlocker"

    private val POWER_DIALOG_CLASSES =
            listOf(
                    "GlobalActionsDialog",
                    "GlobalActionsGridLayout",
                    "GlobalActions",
                    "ShutdownThread",
                    "PowerOffDialog"
            )

    private val POWER_KEYWORDS =
            listOf("power off", "restart", "reboot", "shutdown", "emergency mode", "medical info")

    private const val DEBOUNCE_MS = 500L
  }

  private var lastTriggerTime = 0L

  fun handleEvent(event: AccessibilityEvent) {
    // MASTER CHECK: Only proceed if timer session is active (locked)
    // We use Repository here for in-memory check speed, similar to the main service check
    if (!KavachRepository.isBlockingEffectivelyActive()) {
      return
    }

    // NEW CHECK: User Preference
    if (!KavachRepository.isBlockingActive.value) { // This corresponds to isBlockingEnabled pref
      return
    }

    val packageName = event.packageName?.toString() ?: return
    val className = event.className?.toString() ?: ""

    if (isPowerDialog(className, event, packageName)) {
      // Debounce
      val currentTime = System.currentTimeMillis()
      if (currentTime - lastTriggerTime < DEBOUNCE_MS) {
        return
      }
      lastTriggerTime = currentTime

      Log.d(TAG, "BLOCKING: Power dialog detected")
      onBlock()
    }
  }

  private fun isPowerDialog(
          className: String,
          event: AccessibilityEvent,
          packageName: String
  ): Boolean {
    // CRITICAL: Ignore our own app. "Block Phone Reboot" text in settings triggers this!
    if (packageName == service.packageName) return false

    // STEP 1: Check for definitive Power Dialog class names
    var isDefinitivePowerDialogClass = false
    for (pattern in POWER_DIALOG_CLASSES) {
      if (className.contains(pattern, ignoreCase = true)) {
        Log.d(TAG, "Power dialog detected via class: $className")
        isDefinitivePowerDialogClass = true
        break
      }
    }

    if (isDefinitivePowerDialogClass) {
      return true
    }

    // STEP 2: Strict filtering for text-based detection
    val notificationShadePatterns =
            listOf(
                    "StatusBar",
                    "NotificationShade",
                    "NotificationPanel",
                    "QuickSettings",
                    "QSPanel",
                    "KeyguardStatusBar",
                    "ShadeHeader",
                    "NotificationStack"
            )
    val isNotificationShade =
            notificationShadePatterns.any { className.contains(it, ignoreCase = true) }

    if (isNotificationShade) {
      Log.d(TAG, "Skipping power check: Notification shade context ($className)")
      return false
    }

    if (packageName == "com.android.systemui") {
      Log.d(TAG, "Skipping power check: SystemUI without definitive class name ($className)")
      return false
    }

    // STEP 3: Text-based detection
    val text = event.text.joinToString(" ")
    val contentDesc = event.contentDescription?.toString() ?: ""

    if (containsAnyKeyword(text, contentDesc, POWER_KEYWORDS)) {
      if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
        Log.d(TAG, "Power dialog detected via content (window state change): $text")
        return true
      } else {
        Log.d(TAG, "Power keywords found but event type is content change, ignoring: $text")
      }
    }

    return false
  }

  private fun containsAnyKeyword(
          text: String,
          contentDesc: String,
          keywords: List<String>,
          ignoreCase: Boolean = true
  ): Boolean {
    return keywords.any { keyword ->
      text.contains(keyword, ignoreCase) || contentDesc.contains(keyword, ignoreCase)
    }
  }
}
