package com.kavach.app.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.BatteryManager
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.kavach.app.data.entities.BlockType
import com.kavach.app.data.models.BatteryConfigParser
import com.kavach.app.data.models.BatteryProtectionAction
import com.kavach.app.data.models.BatteryProtectionRule
import com.kavach.app.data.repository.KavachRepository
import com.kavach.app.service.managers.BrowserBlocker
import com.kavach.app.service.managers.InstagramBlocker
import com.kavach.app.service.managers.PowerBlocker

import com.kavach.app.service.managers.YouTubeBlocker
import com.kavach.app.service.managers.WhatsappBlocker
import com.kavach.app.ui.BlockingScreen
import com.kavach.app.util.KavachPreferences
import com.kavach.app.util.OverlayLifecycleOwner

class PowerMenuAccessibilityService : AccessibilityService() {

  companion object {
    private const val TAG = "PowerMenuService"
    private const val DEBUG_MODE = false
    private const val APP_LAUNCH_DELAY_MS = 500L
    private const val NOTIFICATION_DISMISS_DELAY_MS = 100L
    private const val BACK_ACTION_DELAY_MS = 300L

    // Detection Text
    private const val TEXT_KAVACH = "Kavach"
    private const val TEXT_HOME = "Home"
    private const val TEXT_DEV_OPTIONS = "Developer options"
    private const val TEXT_APP_INFO = "App info"
    private const val TEXT_DEVICE_ADMIN = "Device admin app"

    // Dangerous Action Keywords
    private const val TEXT_UNINSTALL = "Uninstall"
    private const val TEXT_DEACTIVATE = "Deactivate"

    private const val PKG_SETTINGS = "com.android.settings"
    private const val KEYWORD_SCAN_COOLDOWN_MS = 2000L

    var isServiceRunning = false
      private set
  }

  private var windowManager: WindowManager? = null
  private var overlayView: ComposeView? = null
  private var lifecycleOwner: OverlayLifecycleOwner? = null

  // Overlay State
  private var overlayMessage by mutableStateOf("Don't leave your\nsafe zone")
  private var overlaySubMessage by mutableStateOf("Power actions are blocked by Kavach")
  private var isOverlayDismissible by mutableStateOf(true)

  // Battery Monitoring
  private var batteryReceiver: BatteryReceiver? = null
  private var lastBatteryLevel = -1
  private var isCharging = false

  // Helpers
  private val mainHandler by lazy { android.os.Handler(android.os.Looper.getMainLooper()) }

  // Blockers
  // Blockers
  private lateinit var youtubeBlocker: YouTubeBlocker
  private lateinit var instagramBlocker: InstagramBlocker
  private lateinit var whatsappBlocker: WhatsappBlocker
  private lateinit var browserBlocker: BrowserBlocker
  private lateinit var powerBlocker: PowerBlocker

  private var lastKeywordScanTime = 0L

  private inner class BatteryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
      if (intent.action == Intent.ACTION_BATTERY_CHANGED) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)

        val batteryPct =
                if (level != -1 && scale != -1) {
                  (level * 100 / scale.toFloat()).toInt()
                } else {
                  -1
                }

        val newIsCharging =
                status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL

        handleBatteryStateChange(batteryPct, newIsCharging)
      }
    }
  }

  override fun onServiceConnected() {
    super.onServiceConnected()
    isServiceRunning = true
    Log.d(TAG, "Kavach Accessibility Service connected")

    windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    setupOverlayLifecycle()
    showServiceConnectedToast()
    launchMainApp()
    setupAccessibilityServiceInfo()

    // Initialize Blockers
    // Initialize Blockers
    youtubeBlocker = YouTubeBlocker(this) { msg -> blockAndNavigateHome(msg) }
    instagramBlocker = InstagramBlocker(this) { msg -> blockAndNavigateHome(msg) }
    whatsappBlocker = WhatsappBlocker(this) { msg -> blockAndNavigateHome(msg) }
    browserBlocker = BrowserBlocker(this) { msg -> blockAndNavigateHome(msg) }
    powerBlocker = PowerBlocker(this) { blockPowerMenu() }

    // Register Battery Receiver
    batteryReceiver = BatteryReceiver()
    registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
  }

  private fun setupOverlayLifecycle() {
    lifecycleOwner = OverlayLifecycleOwner()
    lifecycleOwner?.onCreate()
  }

  private fun showServiceConnectedToast() {
    android.widget.Toast.makeText(
                    this,
                    "Kavach Protection Active",
                    android.widget.Toast.LENGTH_SHORT
            )
            .show()
  }

  private fun launchMainApp() {
    postDelayed(APP_LAUNCH_DELAY_MS) {
      val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
      if (launchIntent != null) {
        launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP)
        launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(launchIntent)
      }
    }
  }

  private fun setupAccessibilityServiceInfo() {
    serviceInfo =
            serviceInfo.apply {
              eventTypes =
                      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                              AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
              feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
              flags =
                      AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                              AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
              notificationTimeout = 0
            }
  }

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    if (event == null) return

    // 0. EARLY EXIT
    if (!KavachRepository.isBlockingEffectivelyActive()) return

    // Delegate to Blockers
    // Delegate to Blockers
    powerBlocker.handleEvent(event)
    youtubeBlocker.handleEvent(event)
    instagramBlocker.handleEvent(event)
    whatsappBlocker.handleEvent(event)
    browserBlocker.handleEvent(event)

    // Existing Checks that are not yet moved to managers
    val packageName = event.packageName?.toString() ?: return

    // Settings Protection
    if (packageName == PKG_SETTINGS) {
      handleSettingsProtection(event)
    }

    // Custom Apps Protection
    handleDistractingAppsProtection(event)

    // Global Keyword Protection
    handleKeywordProtection(event)
  }

  // ============================================================================
  // Remaining Protection Logic (Settings, Custom Apps, Keywords, Battery)
  // ============================================================================

  private fun handleKeywordProtection(event: AccessibilityEvent) {
    if (!KavachRepository.isBlockingEffectivelyActive()) return
    if (event.packageName?.toString() == this.packageName) return

    val keywords = KavachRepository.blockedKeywords.value
    if (keywords.isEmpty()) return

    val root = rootInActiveWindow ?: event.source ?: return
    if (root.packageName?.toString() == this.packageName) return

    if (System.currentTimeMillis() - lastKeywordScanTime < KEYWORD_SCAN_COOLDOWN_MS) return

    if (findKeywordInHierarchy(root, keywords)) {
      Log.d(TAG, "BLOCKED: Keyword detected")
      KavachRepository.logBlockEvent(BlockType.KEYWORD_DETECTED, "keyword_detected")
      lastKeywordScanTime = System.currentTimeMillis()
      blockAndNavigateHome("Kavach: Keyword Detected")
    }
  }

  private fun findKeywordInHierarchy(
          node: AccessibilityNodeInfo?,
          keywords: Set<String>,
          depth: Int = 0
  ): Boolean {
    if (node == null || depth > 50) return false
    val text = node.text?.toString()
    val desc = node.contentDescription?.toString()

    if (!text.isNullOrBlank()) {
      for (keyword in keywords) {
        if (text.contains(keyword, ignoreCase = true)) return true
      }
    }
    if (!desc.isNullOrBlank()) {
      for (keyword in keywords) {
        if (desc.contains(keyword, ignoreCase = true)) return true
      }
    }
    val count = node.childCount
    for (i in 0 until count) {
      if (findKeywordInHierarchy(node.getChild(i), keywords, depth + 1)) return true
    }
    return false
  }

  private fun handleDistractingAppsProtection(event: AccessibilityEvent) {
    if (!KavachRepository.isBlockingEffectivelyActive()) return
    val packageName = event.packageName?.toString() ?: return
    if (packageName == this.packageName) return

    val blockedApps = KavachRepository.customBlockedApps.value
    if (blockedApps.contains(packageName)) {
      Log.d(TAG, "BLOCKED: Distracting App detected: $packageName")
      KavachRepository.logBlockEvent(BlockType.APP_LAUNCH, packageName)
      blockAndNavigateHome("Restricted App")
    }
  }

  private fun handleSettingsProtection(event: AccessibilityEvent) {
    if (!KavachRepository.isBlockingEffectivelyActive()) return
    val root = rootInActiveWindow ?: return

    if (KavachRepository.isUninstallProtectionEnabled.value && isKavachDeviceAdminScreen(root)) {
      Log.d(TAG, "PROTECTION: Blocked Device Admin screen for Kavach")
      KavachRepository.logBlockEvent(BlockType.SETTINGS_ACCESS, PKG_SETTINGS)
      blockSettingsAndNavigateBack("Device Admin Protected")
      return
    }

    if (KavachRepository.isUninstallProtectionEnabled.value && isKavachAccessibilityScreen(root)) {
      Log.d(TAG, "PROTECTION: Blocked Accessibility screen for Kavach")
      KavachRepository.logBlockEvent(BlockType.SETTINGS_ACCESS, PKG_SETTINGS)
      blockSettingsAndNavigateBack("Accessibility Protected")
      return
    }

    if (KavachRepository.isUninstallProtectionEnabled.value && isKavachDangerousAction(root)) {
      Log.d(TAG, "PROTECTION: Blocked dangerous action on Kavach App Info")
      KavachRepository.logBlockEvent(BlockType.UNINSTALL_ATTEMPT, PKG_SETTINGS)
      blockSettingsAndNavigateBack("Action Blocked")
      return
    }

    val text = getEventText(event)
    val contentDesc = getEventContentDescription(event)
    if (containsKeyword(text, contentDesc, TEXT_DEV_OPTIONS)) {
      if (KavachRepository.isBlockingEffectivelyActive() &&
                      KavachRepository.isDeveloperOptionsBlockEnabled.value
      ) {
        Log.d(TAG, "PROTECTION: User detected in Developer Options - blocking")
        KavachRepository.logBlockEvent(BlockType.SETTINGS_ACCESS, PKG_SETTINGS)
        blockSettingsAndNavigateBack("Developer Options Restricted")
      }
    }
  }

  private fun blockSettingsAndNavigateBack(toastMessage: String) {
    performGlobalAction(GLOBAL_ACTION_BACK)
    performGlobalAction(GLOBAL_ACTION_HOME)
    android.widget.Toast.makeText(this, toastMessage, android.widget.Toast.LENGTH_SHORT).show()
  }

  private fun isKavachDeviceAdminScreen(root: AccessibilityNodeInfo): Boolean {
    val kavachNodes = root.findAccessibilityNodeInfosByText(TEXT_KAVACH)
    if (kavachNodes.isNullOrEmpty()) return false
    val deviceAdminNodes = root.findAccessibilityNodeInfosByText(TEXT_DEVICE_ADMIN)
    val deactivateNodes = root.findAccessibilityNodeInfosByText(TEXT_DEACTIVATE)
    return !deviceAdminNodes.isNullOrEmpty() || !deactivateNodes.isNullOrEmpty()
  }

  private fun isKavachAccessibilityScreen(root: AccessibilityNodeInfo): Boolean {
    val kavachNodes = root.findAccessibilityNodeInfosByText(TEXT_KAVACH)
    if (kavachNodes.isNullOrEmpty()) return false
    val descriptionNodes = root.findAccessibilityNodeInfosByText("monitors for power menu")
    if (!descriptionNodes.isNullOrEmpty()) return true
    val shortcutNodes = root.findAccessibilityNodeInfosByText("Kavach shortcut")
    if (!shortcutNodes.isNullOrEmpty()) return true
    val useKavachNodes = root.findAccessibilityNodeInfosByText("Use Kavach")
    return !useKavachNodes.isNullOrEmpty()
  }

  private fun isKavachDangerousAction(root: AccessibilityNodeInfo): Boolean {
    val kavachNodes = root.findAccessibilityNodeInfosByText(TEXT_KAVACH)
    if (kavachNodes.isNullOrEmpty()) return false
    val appInfoNodes = root.findAccessibilityNodeInfosByText(TEXT_APP_INFO)
    if (appInfoNodes.isNullOrEmpty()) return false

    val uninstallNodes = root.findAccessibilityNodeInfosByText(TEXT_UNINSTALL)
    if (!uninstallNodes.isNullOrEmpty()) {
      for (node in uninstallNodes) {
        if (node.isFocused || node.isAccessibilityFocused) return true
        val parent = node.parent
        if (parent != null && (parent.isFocused || parent.isAccessibilityFocused)) return true
      }
    }

    val confirmNodes = root.findAccessibilityNodeInfosByText("Do you want to uninstall")
    if (!confirmNodes.isNullOrEmpty()) return true

    val okNodes = root.findAccessibilityNodeInfosByText("OK")
    val cancelNodes = root.findAccessibilityNodeInfosByText("Cancel")
    if (!uninstallNodes.isNullOrEmpty() && !okNodes.isNullOrEmpty() && !cancelNodes.isNullOrEmpty())
            return true

    return false
  }

  private fun handleBatteryStateChange(batteryPct: Int, newIsCharging: Boolean) {
    if (batteryPct == -1) return
    val wasCharging = isCharging
    isCharging = newIsCharging

    if (!wasCharging && isCharging && overlayView != null && !isOverlayDismissible) {
      isOverlayDismissible = true
      overlayMessage = "Charging Detected"
      overlaySubMessage = "You can now close this screen"
      return
    }

    if (KavachPreferences.isBatteryProtectionEnabled(this) && !isCharging) {
      checkBatteryThresholds(batteryPct)
    }
    lastBatteryLevel = batteryPct
  }

  private var lastProcessedLevel = -1
  private var lastLoadedConfig: String? = null
  private var cachedRules: List<BatteryProtectionRule> = emptyList()

  private fun checkBatteryThresholds(batteryPct: Int) {
    if (batteryPct == lastProcessedLevel) return

    val configStr = KavachPreferences.getBatteryProtectionConfig(this)
    if (configStr != lastLoadedConfig) {
      cachedRules = BatteryConfigParser.deserialize(configStr)
      lastLoadedConfig = configStr
    }

    val activeRule = cachedRules.filter { batteryPct <= it.level }.minByOrNull { it.level }

    if (activeRule == null) {
      lastProcessedLevel = batteryPct
      return
    }

    when (activeRule.action) {
      BatteryProtectionAction.STRICT -> {
        showOverlay(
                message = "Battery Depleted ($batteryPct%)",
                subMessage = "Strict Lock active below ${activeRule.level}%",
                dismissible = false
        )
      }
      BatteryProtectionAction.WARN -> {
        if (batteryPct < lastProcessedLevel || lastProcessedLevel == -1) {
          showOverlay(
                  message = "Battery Warning ($batteryPct%)",
                  subMessage = "Please charge your phone",
                  dismissible = true
          )
        }
      }
      BatteryProtectionAction.NOTIFY -> {
        if (lastProcessedLevel > activeRule.level && batteryPct <= activeRule.level) {
          android.widget.Toast.makeText(
                          this,
                          "Battery Low: $batteryPct% (Trigger: ${activeRule.level}%)",
                          android.widget.Toast.LENGTH_LONG
                  )
                  .show()
        }
      }
      BatteryProtectionAction.NONE -> {}
    }
    lastProcessedLevel = batteryPct
  }

  private fun blockPowerMenu() {
    performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
    showOverlay(
            message = "Action Blocked",
            subMessage = "Power menu access is restricted by Kavach",
            dismissible = true
    )
  }

  // Shared blocking & navigation
  private fun blockAndNavigateHome(toastMessage: String) {
    if (navigateToAppHome()) {
      android.widget.Toast.makeText(this, toastMessage, android.widget.Toast.LENGTH_SHORT).show()
    } else {
      performGlobalAction(GLOBAL_ACTION_BACK)
      android.widget.Toast.makeText(this, toastMessage, android.widget.Toast.LENGTH_SHORT).show()
    }
  }

  private fun navigateToAppHome(): Boolean {
    val rootNode = rootInActiveWindow ?: return false
    val homeNodes = rootNode.findAccessibilityNodeInfosByText(TEXT_HOME) ?: return false
    for (node in homeNodes) {
      if (node.isClickable) return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
      val parent = node.parent
      if (parent != null && parent.isClickable)
              return parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }
    return false
  }

  private fun showOverlay(
          message: String = "Don't leave your\nsafe zone",
          subMessage: String = "Power actions are blocked by Kavach",
          dismissible: Boolean = true
  ) {
    overlayMessage = message
    overlaySubMessage = subMessage
    isOverlayDismissible = dismissible

    if (overlayView != null) {
      lifecycleOwner?.onResume()
      return
    }

    lifecycleOwner?.onResume()
    overlayView =
            ComposeView(this).apply {
              setViewTreeLifecycleOwner(lifecycleOwner)
              setViewTreeSavedStateRegistryOwner(lifecycleOwner)
              setContent {
                BlockingScreen(
                        delayMs = 5000L,
                        onClose = { dismissOverlayAndPowerMenu() },
                        message = overlayMessage,
                        subMessage = overlaySubMessage,
                        isDismissible = isOverlayDismissible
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
    params.screenOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

    try {
      windowManager?.addView(overlayView, params)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to add overlay view", e)
    }
  }

  private fun dismissOverlayAndPowerMenu() {
    removeOverlay()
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
      } catch (e: Exception) {
        Log.e(TAG, "Failed to remove overlay view", e)
      }
    }
  }

  private fun postDelayed(delayMs: Long, action: () -> Unit) {
    mainHandler.postDelayed(action, delayMs)
  }

  override fun onInterrupt() {
    Log.d(TAG, "Kavach Accessibility Service interrupted")
  }

  override fun onDestroy() {
    super.onDestroy()
    isServiceRunning = false
    removeOverlay()
    lifecycleOwner?.onDestroy()

    youtubeBlocker.cleanup()
    instagramBlocker.cleanup()
    whatsappBlocker.cleanup()

    if (batteryReceiver != null) {
      try {
        unregisterReceiver(batteryReceiver)
      } catch (e: Exception) {
        Log.e(TAG, "Error unregistering battery receiver", e)
      }
      batteryReceiver = null
    }
    mainHandler.removeCallbacksAndMessages(null)
    Log.d(TAG, "Kavach Accessibility Service destroyed")
  }

  private fun getEventText(event: AccessibilityEvent): String {
    return event.text.joinToString(" ")
  }

  private fun getEventContentDescription(event: AccessibilityEvent): String {
    return event.contentDescription?.toString() ?: ""
  }

  private fun containsKeyword(
          text: String,
          contentDesc: String,
          keyword: String,
          ignoreCase: Boolean = true
  ): Boolean {
    return text.contains(keyword, ignoreCase) || contentDesc.contains(keyword, ignoreCase)
  }
}
