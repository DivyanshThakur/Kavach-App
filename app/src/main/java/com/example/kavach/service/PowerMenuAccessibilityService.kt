package com.example.kavach.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.PixelFormat
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.kavach.ui.BlockingScreen
import com.example.kavach.util.KavachPreferences
import com.example.kavach.util.OverlayLifecycleOwner

class PowerMenuAccessibilityService : AccessibilityService() {

  companion object {
    private const val TAG = "PowerMenuService"

    // Debug Configuration
    private const val DEBUG_MODE = false

    // Package Names
    private const val PKG_YOUTUBE = "com.google.android.youtube"
    private const val PKG_INSTAGRAM = "com.instagram.android"
    private const val PKG_SETTINGS = "com.android.settings"

    // Timing Constants
    private const val DEBOUNCE_MS = 500L
    private const val APP_LAUNCH_DELAY_MS = 500L
    private const val NOTIFICATION_DISMISS_DELAY_MS = 100L
    private const val BACK_ACTION_DELAY_MS = 300L

    // Detection Keywords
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

    // Detection Text
    private const val TEXT_SHORTS = "Shorts"
    private const val TEXT_REELS = "Reels"
    private const val TEXT_SEARCH = "Search"
    private const val TEXT_EXPLORE = "Explore"
    private const val TEXT_HOME = "Home"
    private const val TEXT_KAVACH = "Kavach"
    private const val TEXT_DEV_OPTIONS = "Developer options"

    // Debounce mechanism
    private var lastTriggerTime = 0L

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
    postDelayed(APP_LAUNCH_DELAY_MS) {
      val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
      if (launchIntent != null) {
        launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP)
        launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(launchIntent)
      }
    }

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
    if (packageName == PKG_SETTINGS) {
      handleSettingsProtection(event)
    }

    // 3. YouTube Shorts Protection
    if (packageName == PKG_YOUTUBE) {
      handleYouTubeProtection(event)
    }

    // 4. Instagram Protection
    if (packageName == PKG_INSTAGRAM) {
      handleInstagramProtection(event)
    }
  }

  // ============================================================================
  // App-Specific Protection Methods
  // ============================================================================

  private fun handleYouTubeProtection(event: AccessibilityEvent) {
    if (!KavachPreferences.isBlockingEnabled(this) || !KavachPreferences.isShortsBlockEnabled(this))
            return

    val text = getEventText(event)
    val contentDesc = getEventContentDescription(event)

    var isShortsDetected = containsKeyword(text, contentDesc, TEXT_SHORTS)

    // Scan Window Content for more reliable detection
    if (!isShortsDetected) {
      isShortsDetected = isTabSelected(TEXT_SHORTS)
    }

    if (isShortsDetected) {
      Log.d(TAG, "BLOCKED: YouTube Shorts detected")
      blockAndNavigateHome("Kavach: Shorts Blocked")
    }
  }

  private fun handleInstagramProtection(event: AccessibilityEvent) {
    if (!KavachPreferences.isBlockingEnabled(this)) return

    val text = getEventText(event)
    val contentDesc = getEventContentDescription(event)

    // Check for Reels
    if (KavachPreferences.isReelsBlockEnabled(this) &&
                    containsKeyword(text, contentDesc, TEXT_REELS)
    ) {
      Log.d(TAG, "BLOCKED: Instagram Reels detected")
      blockAndNavigateHome("Kavach: Reels Blocked")
      return
    }

    // Check for Search / Explore
    if (KavachPreferences.isInstaSearchBlockEnabled(this)) {
      val isSearchDetected =
              containsAnyKeyword(text, contentDesc, listOf(TEXT_SEARCH, TEXT_EXPLORE))
      if (isSearchDetected) {
        Log.d(TAG, "BLOCKED: Instagram Search detected")
        blockAndNavigateHome("Kavach: Search Blocked")
        return
      }
    }
  }

  private fun handleSettingsProtection(event: AccessibilityEvent) {
    val text = getEventText(event)
    val contentDesc = getEventContentDescription(event)

    // If user is looking at Kavach settings, kick them out
    if (containsKeyword(text, contentDesc, TEXT_KAVACH)) {
      Log.d(TAG, "PROTECTION: User detected in Settings > Kavach - redirecting")
      performGlobalAction(GLOBAL_ACTION_BACK)
      performGlobalAction(GLOBAL_ACTION_HOME)
      return
    }

    // Check for Developer Options
    if (containsKeyword(text, contentDesc, TEXT_DEV_OPTIONS)) {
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

  // ============================================================================
  // Power Dialog Detection and Blocking
  // ============================================================================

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
    val text = getEventText(event)
    val contentDesc = getEventContentDescription(event)

    if (containsAnyKeyword(text, contentDesc, POWER_KEYWORDS)) {
      Log.d(TAG, "Power dialog detected via content: $text")
      return true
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

  // ============================================================================
  // Overlay Management
  // ============================================================================

  private fun showOverlay(
          message: String = "Don't leave your\nsafe zone",
          subMessage: String = "Power actions are blocked by Kavach"
  ) {
    if (overlayView != null) return // Already showing

    showDebugToast("Logic: Showing Overlay")

    lifecycleOwner?.onResume()

    overlayView =
            ComposeView(this).apply {
              setViewTreeLifecycleOwner(lifecycleOwner)
              setViewTreeSavedStateRegistryOwner(lifecycleOwner)
              setContent {
                val context = androidx.compose.ui.platform.LocalContext.current
                val delayMs = KavachPreferences.getBlockDelay(context)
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
    showDebugToast("Logic: Dismissing Overlay & Power Menu")

    // 1. Remove Overlay
    removeOverlay()

    // 2. Dismiss Power Menu
    // We send BACK to dismiss the power menu dialog that is potentially behind our overlay
    performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
    postDelayed(NOTIFICATION_DISMISS_DELAY_MS) { performGlobalAction(GLOBAL_ACTION_BACK) }
    postDelayed(BACK_ACTION_DELAY_MS) { performGlobalAction(GLOBAL_ACTION_HOME) }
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

  // ============================================================================
  // Helper Methods
  // ============================================================================

  private fun containsKeyword(
          text: String,
          contentDesc: String,
          keyword: String,
          ignoreCase: Boolean = true
  ): Boolean {
    return text.contains(keyword, ignoreCase) || contentDesc.contains(keyword, ignoreCase)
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

  private fun isTabSelected(tabText: String): Boolean {
    val rootNode = rootInActiveWindow ?: return false
    val nodes = rootNode.findAccessibilityNodeInfosByText(tabText) ?: return false

    for (node in nodes) {
      // Check if this node represents the Selected Tab
      if (node.isSelected) {
        Log.d(TAG, "Detected $tabText via Selected Tab")
        return true
      }
      // Check if parent is selected
      val parent = node.parent
      if (parent != null && parent.isSelected) {
        Log.d(TAG, "Detected $tabText via Selected Parent Tab")
        return true
      }
    }
    return false
  }

  private fun navigateToAppHome(): Boolean {
    val rootNode = rootInActiveWindow ?: return false
    val homeNodes = rootNode.findAccessibilityNodeInfosByText(TEXT_HOME) ?: return false

    for (node in homeNodes) {
      if (node.isClickable) {
        Log.d(TAG, "Navigating to Home via node")
        return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
      }
      // Sometimes the clickable parent holds the action
      val parent = node.parent
      if (parent != null && parent.isClickable) {
        Log.d(TAG, "Navigating to Home via parent")
        return parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
      }
    }
    Log.d(TAG, "Home node not found")
    return false
  }

  private fun blockAndNavigateHome(toastMessage: String) {
    if (navigateToAppHome()) {
      android.widget.Toast.makeText(this, toastMessage, android.widget.Toast.LENGTH_SHORT).show()
    } else {
      Log.d(TAG, "Home not found, performing Global Back")
      performGlobalAction(GLOBAL_ACTION_BACK)
      android.widget.Toast.makeText(this, "$toastMessage (Back)", android.widget.Toast.LENGTH_SHORT)
              .show()
    }
  }

  private fun showDebugToast(message: String) {
    if (DEBUG_MODE) {
      android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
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

  private fun getEventText(event: AccessibilityEvent): String {
    return event.text?.joinToString(" ") ?: ""
  }

  private fun getEventContentDescription(event: AccessibilityEvent): String {
    return event.contentDescription?.toString() ?: ""
  }
}
