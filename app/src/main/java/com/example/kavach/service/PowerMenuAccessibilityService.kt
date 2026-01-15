package com.example.kavach.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.PixelFormat
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.kavach.ui.BlockingScreen
import com.example.kavach.util.KavachPreferences
import com.example.kavach.util.OverlayLifecycleOwner

class PowerMenuAccessibilityService : AccessibilityService() {

  companion object {
    private const val TAG = "PowerMenuService"

    // Samsung power dialog identifiers
    private val POWER_DIALOG_CLASSES =
            listOf(
                    "GlobalActionsDialog",
                    "GlobalActionsGridLayout",
                    "GlobalActions",
                    "ShutdownThread",
                    "PowerOffDialog"
            )

    // Debounce mechanism
    private var lastTriggerTime = 0L
    private const val DEBOUNCE_MS = 500L

    var isServiceRunning = false
      private set
  }

  private var windowManager: WindowManager? = null
  private var overlayView: ComposeView? = null
  private var lifecycleOwner: OverlayLifecycleOwner? = null

  override fun onServiceConnected() {
    super.onServiceConnected()
    isServiceRunning = true
    Log.d(TAG, "Kavach Accessibility Service connected")

    // Initialize WindowManager
    windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

    // Initialize LifecycleOwner for Compose
    lifecycleOwner = OverlayLifecycleOwner()
    lifecycleOwner?.onCreate()

    android.widget.Toast.makeText(
                    this,
                    "Kavach Protection Active",
                    android.widget.Toast.LENGTH_SHORT
            )
            .show()

    // Redirect user back to Kavach app with a slight delay to ensure service is fully bound
    // and to bypass potential immediate background restrictions.
    android.os.Handler(android.os.Looper.getMainLooper())
            .postDelayed(
                    {
                      val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
                      if (launchIntent != null) {
                        launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        startActivity(launchIntent)
                      }
                    },
                    500
            )

    // Configure service for optimal detection
    serviceInfo =
            serviceInfo.apply {
              eventTypes =
                      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                              AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
              feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
              flags =
                      AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                              AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
              notificationTimeout = 0 // Instant response
            }
  }

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    if (event == null) return

    val packageName = event.packageName?.toString() ?: return
    val className = event.className?.toString() ?: ""

    // Broad logging for debugging
    Log.d(TAG, "Event: pkg=$packageName, class=$className, type=${event.eventType}")

    // 1. Check for Power Dialog
    if (isPowerDialog(className, event, packageName)) {
      handlePowerDialogDetected()
      return
    }

    // 2. Check for Settings Protection
    if (packageName == "com.android.settings") {
      handleSettingsProtection(event)
    }
  }

  private fun isPowerDialog(
          className: String,
          event: AccessibilityEvent,
          packageName: String
  ): Boolean {
    // Broaden class check
    for (pattern in POWER_DIALOG_CLASSES) {
      if (className.contains(pattern, ignoreCase = true)) {
        Log.d(TAG, "Power dialog detected via class: $className")
        return true
      }
    }

    // Check text/content
    val text = event.text?.joinToString(" ") ?: ""
    val contentDesc = event.contentDescription?.toString() ?: ""

    val powerKeywords =
            listOf("power off", "restart", "reboot", "shutdown", "emergency mode", "medical info")
    for (keyword in powerKeywords) {
      if (text.contains(keyword, ignoreCase = true) ||
                      contentDesc.contains(keyword, ignoreCase = true)
      ) {
        Log.d(TAG, "Power dialog detected via content: $text")
        return true
      }
    }

    return false
  }

  private fun handlePowerDialogDetected() {
    // Check if blocking is enabled
    if (!KavachPreferences.isBlockingEnabled(this)) {
      Log.d(TAG, "Power dialog detected but blocking is disabled")
      return
    }

    // Debounce to prevent flickering or multiple overlays
    val currentTime = System.currentTimeMillis()
    if (currentTime - lastTriggerTime < DEBOUNCE_MS) {
      return
    }
    lastTriggerTime = currentTime

    Log.d(TAG, "BLOCKING: Power dialog detected")

    // VISUAL BLOCK: Show Overlay
    showOverlay()
  }

  private fun showOverlay(
          message: String = "Don't leave your\nsafe zone",
          subMessage: String = "Power actions are blocked by Kavach"
  ) {
    if (overlayView != null) return // Already showing

    android.widget.Toast.makeText(this, "Logic: Showing Overlay", android.widget.Toast.LENGTH_SHORT)
            .show()

    lifecycleOwner?.onResume()

    overlayView =
            ComposeView(this).apply {
              setViewTreeLifecycleOwner(lifecycleOwner)
              setViewTreeSavedStateRegistryOwner(lifecycleOwner)
              setContent {
                val context = androidx.compose.ui.platform.LocalContext.current
                val delayMs = remember { KavachPreferences.getBlockDelay(context) }
                BlockingScreen(
                        delayMs = delayMs,
                        onClose = { dismissOverlayAndPowerMenu() },
                        message = message,
                        subMessage = subMessage
                )
              }
            }

    val params =
            WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT
            )
    params.gravity = Gravity.CENTER

    try {
      windowManager?.addView(overlayView, params)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to add overlay view", e)
    }
  }

  private fun dismissOverlayAndPowerMenu() {
    android.widget.Toast.makeText(
                    this,
                    "Logic: Dismissing Overlay & Power Menu",
                    android.widget.Toast.LENGTH_SHORT
            )
            .show()

    // 1. Remove Overlay
    removeOverlay()

    // 2. Dismiss Power Menu
    // We send BACK to dismiss the power menu dialog that is potentially behind our overlay
    performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
    postDelayed(100) { performGlobalAction(GLOBAL_ACTION_BACK) }
    postDelayed(300) { performGlobalAction(GLOBAL_ACTION_HOME) }
  }

  private fun removeOverlay() {
    if (overlayView != null) {
      try {
        windowManager?.removeView(overlayView)
        overlayView = null
        lifecycleOwner?.onPause()
        Log.d(TAG, "Overlay removed")
      } catch (e: Exception) {
        Log.e(TAG, "Failed to remove overlay view", e)
      }
    }
  }

  private fun handleSettingsProtection(event: AccessibilityEvent) {
    val text = event.text?.joinToString(" ") ?: ""
    val contentDesc = event.contentDescription?.toString() ?: ""

    // If user is looking at Kavach settings, kick them out
    if (text.contains("Kavach", ignoreCase = true) ||
                    contentDesc.contains("Kavach", ignoreCase = true)
    ) {
      Log.d(TAG, "PROTECTION: User detected in Settings > Kavach - redirecting")
      performGlobalAction(GLOBAL_ACTION_BACK)
      performGlobalAction(GLOBAL_ACTION_HOME)
      return
    }

    // Check for Developer Options
    if (text.contains("Developer options", ignoreCase = true) ||
                    contentDesc.contains("Developer options", ignoreCase = true)
    ) {
      if (KavachPreferences.isBlockingEnabled(this) &&
                      KavachPreferences.isDeveloperOptionsBlockEnabled(this)
      ) {
        Log.d(TAG, "PROTECTION: User detected in Developer Options - blocking")
        showOverlay(
                message = "Restricted Area",
                subMessage = "Developer Options are blocked by Kavach"
        )
      }
    }
  }

  private fun postDelayed(delayMs: Long, action: () -> Unit) {
    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(action, delayMs)
  }

  override fun onInterrupt() {
    Log.d(TAG, "Kavach Accessibility Service interrupted")
  }

  override fun onDestroy() {
    super.onDestroy()
    isServiceRunning = false
    removeOverlay()
    lifecycleOwner?.onDestroy()
    Log.d(TAG, "Kavach Accessibility Service destroyed")
  }
}
