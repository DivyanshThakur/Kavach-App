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
import com.kavach.app.data.entities.RuleConfig
import com.kavach.app.data.models.BatteryConfigParser
import com.kavach.app.data.models.BatteryProtectionAction
import com.kavach.app.ui.BlockingScreen
import com.kavach.app.util.KavachPreferences
import com.kavach.app.util.KavachRepository
import com.kavach.app.util.OverlayLifecycleOwner
import java.util.ArrayList
import java.util.Calendar
import java.util.HashMap
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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

    private val BROWSER_PACKAGES =
            listOf(
                    "com.android.chrome",
                    "org.mozilla.firefox",
                    "com.microsoft.emobile",
                    "com.sec.android.app.sbrowser",
                    "com.opera.browser",
                    "com.brave.browser",
                    "com.duckduckgo.mobile.android",
                    "com.google.android.googlequicksearchbox"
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
    private const val TEXT_APP_INFO = "App info"
    private const val TEXT_DEVICE_ADMIN = "Device admin app"

    // Dangerous Action Keywords
    private const val TEXT_UNINSTALL = "Uninstall"
    private const val TEXT_FORCE_STOP = "Force stop"
    private const val TEXT_DEACTIVATE = "Deactivate"
    private const val TEXT_ACCESSIBILITY = "Accessibility"

    // YouTube Shorts Detection IDs
    private val REEL_IDS =
            listOf(
                    "com.google.android.youtube:id/reel_player",
                    "com.google.android.youtube:id/reel_recycler",
                    "com.google.android.youtube:id/reel_watch_layout"
            )
    private const val ID_PLAYER_SEEKBAR = "com.google.android.youtube:id/player_seekbar"

    // Debounce mechanism
    private var lastTriggerTime = 0L
    private var lastInstagramBlockTime = 0L
    private const val INSTAGRAM_BLOCK_COOLDOWN_MS = 400L // 400ms cooldown after blocking
    private var lastKeywordScanTime = 0L
    private const val KEYWORD_SCAN_COOLDOWN_MS =
            2000L // 2 sec debounce to prevent double-blocking during nav

    private val URL_BAR_IDS =
            listOf(
                    "com.android.chrome:id/url_bar",
                    "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
                    "com.microsoft.emobile:id/url_bar",
                    "com.brave.browser:id/url_bar",
                    "com.opera.browser:id/url_field"
            )

    var isServiceRunning = false
      private set
  }

  private var windowManager: WindowManager? = null
  private var overlayView: ComposeView? = null
  private var lifecycleOwner: OverlayLifecycleOwner? = null

  // Overlay State (Managed via Compose State)
  private var overlayMessage by mutableStateOf("Don't leave your\nsafe zone")
  private var overlaySubMessage by mutableStateOf("Power actions are blocked by Kavach")
  private var isOverlayDismissible by mutableStateOf(true)

  // Battery Monitoring
  private var batteryReceiver: BatteryReceiver? = null
  private var lastBatteryLevel = -1
  private var isCharging = false

  // Shared handler for all delayed operations (prevents memory leaks from creating multiple
  // handlers)
  private val mainHandler by lazy { android.os.Handler(android.os.Looper.getMainLooper()) }
  private val serviceScope = CoroutineScope(Dispatchers.Main + Job())

  // Track pending callbacks for proper cleanup
  private var pendingYouTubeCheck: Runnable? = null
  private var pendingInstagramCheck: Runnable? = null

  // Rule Configs
  private var shortsConfig: RuleConfig? = null
  private var reelsConfig: RuleConfig? = null
  private var instaSearchConfig: RuleConfig? = null

  // Usage Tracking Throttling
  private val lastUsageIncrementTime = ConcurrentHashMap<String, Long>()
  private val USAGE_INCREMENT_INTERVAL_MS = 60000L // 1 minute

  // Instagram Detection Keywords
  private val INSTAGRAM_REEL_ACTIONS =
          setOf("Like", "Comment", "Share", "Send", "More options", "Audio")
  private val INSTAGRAM_AVOID_KEYWORDS = setOf("Camera", "Follow", "Message", "Delete", "Reply")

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

    // Register Battery Receiver
    batteryReceiver = BatteryReceiver()
    registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

    // Observer Rule Configs
    serviceScope.launch {
      KavachRepository.getRuleConfig("shorts").collectLatest { config -> shortsConfig = config }
    }
    serviceScope.launch {
      KavachRepository.getRuleConfig("reels").collectLatest { config -> reelsConfig = config }
    }
    serviceScope.launch {
      KavachRepository.getRuleConfig("insta_search").collectLatest { config ->
        instaSearchConfig = config
      }
    }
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
  }

  private fun setupAccessibilityServiceInfo() {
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

    // 0. EARLY EXIT: If no protection is needed, return immediately to save battery.
    // We check the Repository (memory) instead of SharedPreferences (disk) for speed.
    val isBlockingActive = KavachRepository.isBlockingEffectivelyActive()
    if (!isBlockingActive) {
      return
    }

    val packageName = event.packageName?.toString() ?: return
    val className = event.className?.toString() ?: ""

    // Debug logging (only in debug mode to reduce overhead)
    if (DEBUG_MODE) {
      Log.d(TAG, "Event: pkg=$packageName, class=$className, type=${event.eventType}")
    }

    // 1. Check for Power Dialog (Only if blocking is active)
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

    // 5. Browser Protection
    if (BROWSER_PACKAGES.contains(packageName)) {
      handleBrowserProtection(event)
    }

    // 6. Custom Apps Protection
    handleDistractingAppsProtection(event)

    // 7. Global Keyword Protection
    handleKeywordProtection(event)
  }

  private fun handleKeywordProtection(event: AccessibilityEvent) {
    // MASTER CHECK: Locked session only
    if (!KavachRepository.isBlockingEffectivelyActive()) return

    // CRITICAL: Never block ourselves (to prevent loop when viewing the list)
    if (event.packageName?.toString() == this.packageName) return

    val keywords = KavachRepository.blockedKeywords.value
    if (keywords.isEmpty()) return

    // DOUBLE CHECK: Even if event came from SystemUI (e.g. keyboard), check the root window package
    val root = rootInActiveWindow ?: event.source ?: return
    if (root.packageName?.toString() == this.packageName) return

    // Limit scan frequency to avoid performance hit
    if (System.currentTimeMillis() - lastKeywordScanTime < KEYWORD_SCAN_COOLDOWN_MS) return

    // We only care about text content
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
    if (node == null || depth > 50) return false // Increased depth for complex UIs like YouTube

    // Check current node text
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

    // Check children
    val count = node.childCount
    for (i in 0 until count) {
      if (findKeywordInHierarchy(node.getChild(i), keywords, depth + 1)) return true
    }

    return false
  }

  private fun handleDistractingAppsProtection(event: AccessibilityEvent) {
    // MASTER CHECK: Locked session only
    if (!KavachRepository.isBlockingEffectivelyActive()) return

    val packageName = event.packageName?.toString() ?: return

    // CRITICAL: Never block ourselves
    if (packageName == this.packageName) return

    val blockedApps = KavachRepository.customBlockedApps.value

    if (blockedApps.contains(packageName)) {
      Log.d(TAG, "BLOCKED: Distracting App detected: $packageName")
      KavachRepository.logBlockEvent(BlockType.APP_LAUNCH, packageName)
      showOverlay(message = "Restricted App", subMessage = "This app is blocked by Kavach")
    }
  }

  // ============================================================================
  // App-Specific Protection Methods
  // ============================================================================

  private fun handleBrowserProtection(event: AccessibilityEvent) {
    // MASTER CHECK: Locked session only
    if (!KavachRepository.isBlockingEffectivelyActive()) return

    val packageName = event.packageName?.toString() ?: "browser"
    val root = rootInActiveWindow ?: event.source ?: return

    // DIRECT URL CHECK
    // We strictly look for the URL patterns ONLY in the address bar.
    // This prevents blocking when "Instagram" is just mentioned on a webpage or search result.

    val url = detectUrlFromAddressBar(root)
    if (url.isBlank()) return

    // 1. YouTube Shorts
    if (KavachRepository.isShortsBlockEnabled.value) {
      val allowed = checkAccessTime(shortsConfig, "shorts")
      if (allowed) {
        // Allowed by Access Time exception
      } else if (url.contains("youtube.com/shorts", ignoreCase = true)) {
        Log.d(TAG, "BLOCKED: Browser Shorts detected ($packageName)")
        KavachRepository.logBlockEvent(BlockType.REEL, packageName)
        blockAndNavigateHome("Kavach: Shorts Blocked")
        return
      }
    }

    // 2. Instagram Reels
    if (KavachRepository.isReelsBlockEnabled.value) {
      val allowed = checkAccessTime(reelsConfig, "reels")
      if (allowed) {
        // Allowed
      } else if (url.contains("instagram.com/reel", ignoreCase = true)) {
        Log.d(TAG, "BLOCKED: Browser Reels detected ($packageName)")
        KavachRepository.logBlockEvent(BlockType.REEL, packageName)
        blockAndNavigateHome("Kavach: Reels Blocked")
        return
      }
    }

    // 4. Custom Website Blocking
    val blockedWebsites = KavachRepository.blockedWebsites.value
    if (blockedWebsites.isNotEmpty()) {
      for (website in blockedWebsites) {
        // Normalize the website string to match the URL bar content more reliably
        // e.g. "https://www.facebook.com" -> "facebook.com"
        val normalizedLimit =
                website.replace("https://", "", ignoreCase = true)
                        .replace("http://", "", ignoreCase = true)
                        .replace("www.", "", ignoreCase = true)
                        .trim()

        if (url.contains(normalizedLimit, ignoreCase = true)) {
          Log.d(TAG, "BLOCKED: Restricted Website detected: $website")
          KavachRepository.logBlockEvent(BlockType.WEBSITE_BLOCK, website)
          blockAndNavigateHome("Kavach: Site Blocked")
          return
        }
      }
    }
  }

  /** Scans the view hierarchy for known URL bar resource IDs and returns the text content. */
  private fun detectUrlFromAddressBar(root: AccessibilityNodeInfo?): String {
    if (root == null) return ""

    for (id in URL_BAR_IDS) {
      val nodes = root.findAccessibilityNodeInfosByViewId(id)
      if (!nodes.isNullOrEmpty()) {
        for (node in nodes) {
          val text = node.text?.toString()
          if (!text.isNullOrBlank()) {
            return text
          }
        }
      }
    }
    return ""
  }

  /**
   * Simple recursive check for a specific string in any node's text or content description.
   * Case-insensitive.
   */
  private fun containsStringRecursive(node: AccessibilityNodeInfo?, target: String): Boolean {
    if (node == null) return false

    // Check current node
    val text = node.text?.toString() ?: ""
    val desc = node.contentDescription?.toString() ?: ""

    if (text.contains(target, ignoreCase = true) || desc.contains(target, ignoreCase = true)) {
      return true
    }

    // Check children
    val count = node.childCount
    for (i in 0 until count) {
      if (containsStringRecursive(node.getChild(i), target)) {
        return true
      }
    }
    return false
  }
  @Suppress("UNUSED_PARAMETER")
  private fun handleYouTubeProtection(event: AccessibilityEvent) {
    // MASTER CHECK: Locked session only
    if (!KavachRepository.isBlockingEffectivelyActive() ||
                    !KavachRepository.isShortsBlockEnabled.value
    )
            return

    // 1. Immediate Tab Check (Restored)
    // This catches users explicitly tapping the "Shorts" tab
    if (isTabSelected(TEXT_SHORTS)) {
      if (checkAccessTime(shortsConfig, "shorts")) {
        return // Allow
      }
      Log.d(TAG, "BLOCKED: YouTube Shorts detected (Tab Selected)")
      KavachRepository.logBlockEvent(BlockType.REEL, PKG_YOUTUBE)
      blockAndNavigateHome("Kavach: Shorts Blocked")
      return
    }

    // 2. Debounced Structural Check (Robust)
    // This catches Shorts opened from Home feed, Search, etc.
    val delayMs = 400L
    mainHandler.postDelayed(
            {
              try {
                val root = rootInActiveWindow
                if (root != null && isYouTubeShorts(root)) {
                  if (checkAccessTime(shortsConfig, "shorts")) {
                    return@postDelayed // Allow
                  }
                  Log.d(TAG, "BLOCKED: YouTube Shorts detected (Strong Signal)")
                  KavachRepository.logBlockEvent(BlockType.REEL, PKG_YOUTUBE)
                  blockAndNavigateHome("Kavach: Shorts Blocked")
                }
              } catch (e: Exception) {
                Log.e(TAG, "Error checking for Shorts", e)
              }
            },
            delayMs
    )
  }

  private fun isYouTubeShorts(root: AccessibilityNodeInfo): Boolean {
    val hasReel = findByIds(root, REEL_IDS)
    val hasNoSeekBar = !findById(root, ID_PLAYER_SEEKBAR)
    val hasVerticalActions = detectVerticalActionStack(root)

    val isShort = hasReel && hasNoSeekBar && hasVerticalActions
    if (isShort) {
      Log.d(
              TAG,
              "Shorts Detected: Reel=$hasReel, NoSeekBar=$hasNoSeekBar, VerticalStack=$hasVerticalActions"
      )
    }
    return isShort
  }

  private fun findByIds(root: AccessibilityNodeInfo, ids: List<String>): Boolean {
    for (id in ids) {
      if (root.findAccessibilityNodeInfosByViewId(id)?.isNotEmpty() == true) return true
    }
    return false
  }

  private fun findById(root: AccessibilityNodeInfo, id: String): Boolean {
    return root.findAccessibilityNodeInfosByViewId(id)?.isNotEmpty() == true
  }

  private fun detectVerticalActionStack(root: AccessibilityNodeInfo): Boolean {
    // Collect all clickable nodes
    val clickables = ArrayList<AccessibilityNodeInfo>()
    collectClickableNodes(root, clickables)

    // Group by X coordinates (with some tolerance)
    val columns = HashMap<Int, MutableList<AccessibilityNodeInfo>>()
    val tolerance = 20 // pixels

    for (node in clickables) {
      val rect = android.graphics.Rect()
      node.getBoundsInScreen(rect)

      // Filter out small/invisible nodes
      if (rect.width() < 20 || rect.height() < 20) continue

      // Find a matching column
      var foundColumnKey: Int? = null
      for (key in columns.keys) {
        if (abs(rect.left - key) <= tolerance) {
          foundColumnKey = key
          break
        }
      }

      if (foundColumnKey != null) {
        columns[foundColumnKey]?.add(node)
      } else {
        columns[rect.left] = mutableListOf(node)
      }
    }

    // Check for a stack of 3+ buttons
    for (column in columns.values) {
      if (column.size >= 3) {
        // Sort by Y to ensure they are stacked vertically
        column.sortBy {
          val r = android.graphics.Rect()
          it.getBoundsInScreen(r)
          r.top
        }

        // Verify implicit vertical structure (checking if they are roughly same width and aligned)
        // For now, having 3+ clickable items in a strict vertical alignment is a strong signal for
        // the side bar
        return true
      }
    }

    return false
  }

  private fun collectClickableNodes(
          node: AccessibilityNodeInfo?,
          list: MutableList<AccessibilityNodeInfo>
  ) {
    if (node == null) return
    if (node.isClickable && node.isVisibleToUser) {
      list.add(node)
    }
    for (i in 0 until node.childCount) {
      collectClickableNodes(node.getChild(i), list)
    }
  }

  // ============================================================================
  // Instagram Reels Detection (Multi-Signal Heuristic)
  // ============================================================================

  /**
   * Main entry point for Instagram Reels detection.
   *
   * KEY INSIGHT: Right-side action rail is the PRIMARY signal for Reels.
   *
   * In ANY Reels view (Reels tab, opened from feed, from explore):
   * - Action buttons (Like/Comment/Share) are stacked VERTICALLY on the RIGHT
   * - This is unique to Reels viewer
   *
   * In regular feed posts (including Reels shown as posts):
   * - Action buttons are BELOW the content, horizontally arranged
   * - NO right-side vertical action rail
   *
   * So we ONLY need to detect the centered right-side action rail. If found → it's a Reel viewer →
   * block.
   */
  private fun isInstagramReel(root: AccessibilityNodeInfo): Boolean {
    // PRIMARY CHECK: Right-side action rail must be VERTICALLY CENTERED
    // This is the KEY differentiator - only Reels viewer has this layout
    val hasCenteredRightRail = detectCenteredRightActionRail(root)
    if (!hasCenteredRightRail) {
      if (DEBUG_MODE) Log.d(TAG, "Instagram: No centered right-side action rail - NOT a Reel")
      return false
    }

    Log.d(
            TAG,
            "Instagram: Found centered right-side action rail with Valid Content - This is a REEL"
    )
    return true
  }

  /**
   * Detects right-side action rail that is VERTICALLY CENTERED on screen.
   *
   * In fullscreen Reels: buttons are in the middle 50% of screen height In feed/other views:
   * buttons might be on right but near edges, not centered
   */
  private fun detectCenteredRightActionRail(root: AccessibilityNodeInfo): Boolean {
    val screenWidth = getScreenWidth()
    val screenHeight = getScreenHeight()

    // STRICT: rightmost 20% of screen
    val rightEdgeThreshold = (screenWidth * 0.80).toInt()
    val verticalCenterTop = (screenHeight * 0.20).toInt()
    val verticalCenterBottom = (screenHeight * 0.80).toInt()
    val minVerticalSpan = (screenHeight * 0.25).toInt() // Must span 25% of screen
    val tolerance = 25

    val clickables = ArrayList<AccessibilityNodeInfo>()
    collectClickableNodes(root, clickables)

    // Filter for nodes that are in the centered right region
    val centeredRightNodes =
            clickables.filter { node ->
              val rect = android.graphics.Rect()
              node.getBoundsInScreen(rect)
              val centerY = rect.centerY()

              rect.left >= rightEdgeThreshold &&
                      rect.width() > 20 &&
                      rect.height() > 20 &&
                      centerY >= verticalCenterTop &&
                      centerY <= verticalCenterBottom
            }

    if (centeredRightNodes.size < 4) return false // Need 4+ buttons

    // Group by X coordinate to find vertical alignment
    val columns = HashMap<Int, MutableList<AccessibilityNodeInfo>>()

    for (node in centeredRightNodes) {
      val rect = android.graphics.Rect()
      node.getBoundsInScreen(rect)

      var foundColumnKey: Int? = null
      for (key in columns.keys) {
        if (abs(rect.centerX() - key) <= tolerance) {
          foundColumnKey = key
          break
        }
      }

      if (foundColumnKey != null) {
        columns[foundColumnKey]?.add(node)
      } else {
        columns[rect.centerX()] = mutableListOf(node)
      }
    }

    // Check for column with 4+ buttons AND significant vertical span
    for (column in columns.values) {
      if (column.size >= 3) { // Lowered to 3 to be safe, but we will add content validation
        val yPositions =
                column.map { node ->
                  val rect = android.graphics.Rect()
                  node.getBoundsInScreen(rect)
                  rect.centerY()
                }
        val verticalSpan = yPositions.maxOrNull()!! - yPositions.minOrNull()!!

        // Structural validation
        if (verticalSpan >= minVerticalSpan) {
          // CONTENT VALIDATION (Crucial for avoiding False Positives)
          if (validateReelActionContent(column)) {
            Log.d(
                    TAG,
                    "Reels rail: ${column.size} buttons, span: ${verticalSpan}px, Content Validated"
            )
            return true
          } else {
            Log.d(TAG, "Reels rail structure found but content rejected")
          }
        }
      }
    }

    return false
  }

  private fun validateReelActionContent(nodes: List<AccessibilityNodeInfo>): Boolean {
    var reelActionMatchCount = 0
    var distinctDescriptions = mutableSetOf<String>()

    for (node in nodes) {
      val desc = node.contentDescription?.toString() ?: node.text?.toString() ?: ""
      if (desc.isBlank()) continue

      // Check for Avoid keywords (Immediate disqualification)
      // "Camera" -> DM list
      // "Follow" -> Notifications
      for (avoid in INSTAGRAM_AVOID_KEYWORDS) {
        if (desc.contains(avoid, ignoreCase = true)) {
          Log.d(TAG, "Reel Rejected: Found avoid keyword '$avoid' in '$desc'")
          return false
        }
      }

      distinctDescriptions.add(desc)

      // Check for Reel Action keywords
      for (action in INSTAGRAM_REEL_ACTIONS) {
        if (desc.contains(action, ignoreCase = true)) {
          reelActionMatchCount++
          break // One match per node is enough
        }
      }
    }

    // Rule 1: Diversity. Reels have different buttons. DM/Notifs have repeated buttons.
    // If we found 4 buttons but only 1 unique description (e.g. 4 "Camera" buttons), it's a list.
    if (nodes.size > 2 && distinctDescriptions.size <= 1) {
      Log.d(
              TAG,
              "Reel Rejected: Lack of diversity. ${nodes.size} nodes, but only ${distinctDescriptions.size} unique: $distinctDescriptions"
      )
      return false
    }

    // Rule 2: Relevance. Must match at least 2 distinct Reel actions (e.g. Like AND Comment)
    // We allow 2 matches.
    if (reelActionMatchCount >= 2) {
      return true
    }

    Log.d(
            TAG,
            "Reel Rejected: Not enough action matches ($reelActionMatchCount). Nodes: $distinctDescriptions"
    )
    return false
  }

  // Screen dimension helpers
  private fun getScreenWidth(): Int {
    val displayMetrics = resources.displayMetrics
    return displayMetrics.widthPixels
  }

  private fun getScreenHeight(): Int {
    val displayMetrics = resources.displayMetrics
    return displayMetrics.heightPixels
  }

  private fun handleInstagramProtection(event: AccessibilityEvent) {
    // MASTER CHECK: Locked session only
    if (!KavachRepository.isBlockingEffectivelyActive()) return

    // Check for Reels
    if (KavachRepository.isReelsBlockEnabled.value) {
      // Cooldown check: Don't block again if we just blocked recently
      // This prevents infinite loops where blocking triggers more events
      val currentTime = System.currentTimeMillis()
      if (currentTime - lastInstagramBlockTime < INSTAGRAM_BLOCK_COOLDOWN_MS) {
        return
      }

      // Debounced Structural Check - catches all Reels scenarios
      // (from feed, explore, Reels tab, notifications, etc.)
      //
      // We rely on structural detection instead of tab selection because:
      // 1. isTabSelected can match incorrectly when nav is visible
      // 2. Structural detection (no bottom nav + centered action rail) is more accurate
      val delayMs = 400L
      mainHandler.postDelayed(
              {
                try {
                  // Check cooldown again inside the delayed callback
                  val callbackTime = System.currentTimeMillis()
                  if (callbackTime - lastInstagramBlockTime < INSTAGRAM_BLOCK_COOLDOWN_MS) {
                    return@postDelayed
                  }

                  val root = rootInActiveWindow
                  if (root != null && isInstagramReel(root)) {
                    if (checkAccessTime(reelsConfig, "reels")) {
                      return@postDelayed // Allow
                    }
                    Log.d(TAG, "BLOCKED: Instagram Reels detected (Multi-Signal)")
                    KavachRepository.logBlockEvent(BlockType.REEL, PKG_INSTAGRAM)
                    lastInstagramBlockTime = callbackTime
                    blockAndNavigateHome("Kavach: Reels Blocked")
                  }
                } catch (e: Exception) {
                  Log.e(TAG, "Error checking for Instagram Reels", e)
                }
              },
              delayMs
      )
    }

    // Check for Search / Explore
    if (KavachRepository.isInstaSearchBlockEnabled.value) {
      // Use stricter detection: Check if "Search" or "Explore" tab is SELECTED
      // Just finding the text "Search" is too broad (e.g. search icon in Reels)
      val isSearchTabSelected = isTabSelected(TEXT_SEARCH) || isTabSelected(TEXT_EXPLORE)

      // Fallback: If tab detection fails, looking for large headers might be needed,
      // but for now, rely on Tab Selection as it's the specific "Search Tab" we want to block.
      // Alternatively, check if the text exists AND we are NOT in a Reel view (if we can tell).

      if (isSearchTabSelected) {
        if (checkAccessTime(instaSearchConfig, "insta_search")) {
          return // Allow
        }
        Log.d(TAG, "BLOCKED: Instagram Search Tab detected")
        KavachRepository.logBlockEvent(BlockType.INSTA_SEARCH, PKG_INSTAGRAM)
        blockAndNavigateHome("Kavach: Search Blocked")
        return
      }
    }
  }

  private fun handleSettingsProtection(event: AccessibilityEvent) {
    // MASTER CHECK: Locked session only
    if (!KavachRepository.isBlockingEffectivelyActive()) return

    val root = rootInActiveWindow ?: return

    // Priority 1: Block Device Admin screen for Kavach
    // User should NOT be able to deactivate Kavach as device admin
    // Only block if BOTH uninstall protection is enabled AND blocker is active
    if (KavachRepository.isUninstallProtectionEnabled.value && isKavachDeviceAdminScreen(root)) {
      Log.d(TAG, "PROTECTION: Blocked Device Admin screen for Kavach")
      KavachRepository.logBlockEvent(BlockType.SETTINGS_ACCESS, PKG_SETTINGS)
      blockSettingsAndNavigateBack("Device Admin Protected")
      return
    }

    // Priority 2: Block Accessibility screen for Kavach
    // User should NOT be able to disable Kavach accessibility service
    // Only block if BOTH uninstall protection is enabled AND blocker is active
    if (KavachRepository.isUninstallProtectionEnabled.value && isKavachAccessibilityScreen(root)) {
      Log.d(TAG, "PROTECTION: Blocked Accessibility screen for Kavach")
      KavachRepository.logBlockEvent(BlockType.SETTINGS_ACCESS, PKG_SETTINGS)
      blockSettingsAndNavigateBack("Accessibility Protected")
      return
    }

    // Priority 3: Allow App Info viewing, but block Uninstall/Force Stop attempts
    // User CAN view App Info, but CANNOT uninstall or force stop
    // Only block if BOTH uninstall protection is enabled AND blocker is active
    if (KavachRepository.isUninstallProtectionEnabled.value && isKavachDangerousAction(root)) {
      Log.d(TAG, "PROTECTION: Blocked dangerous action on Kavach App Info")
      KavachRepository.logBlockEvent(BlockType.UNINSTALL_ATTEMPT, PKG_SETTINGS)
      blockSettingsAndNavigateBack("Action Blocked")
      return
    }

    // Developer Options blocking (existing logic)
    val text = getEventText(event)
    val contentDesc = getEventContentDescription(event)
    if (containsKeyword(text, contentDesc, TEXT_DEV_OPTIONS)) {
      if (KavachRepository.isBlockingEffectivelyActive() &&
                      KavachRepository.isDeveloperOptionsBlockEnabled.value
      ) {
        Log.d(TAG, "PROTECTION: User detected in Developer Options - blocking")
        KavachRepository.logBlockEvent(BlockType.SETTINGS_ACCESS, PKG_SETTINGS)
        showOverlay(
                message = "Restricted Area",
                subMessage = "Developer Options are blocked by Kavach"
        )
      }
    }
  }

  /** Helper to block settings access and navigate back with feedback. */
  private fun blockSettingsAndNavigateBack(toastMessage: String) {
    performGlobalAction(GLOBAL_ACTION_BACK)
    performGlobalAction(GLOBAL_ACTION_HOME)
    android.widget.Toast.makeText(this, toastMessage, android.widget.Toast.LENGTH_SHORT).show()
  }

  /**
   * Detects if user is on Device Admin settings screen for Kavach. This screen allows deactivating
   * device admin which we must block.
   */
  private fun isKavachDeviceAdminScreen(root: AccessibilityNodeInfo): Boolean {
    val kavachNodes = root.findAccessibilityNodeInfosByText(TEXT_KAVACH)
    if (kavachNodes.isNullOrEmpty()) return false

    // Check for "Device admin app" or "Deactivate" button
    val deviceAdminNodes = root.findAccessibilityNodeInfosByText(TEXT_DEVICE_ADMIN)
    val deactivateNodes = root.findAccessibilityNodeInfosByText(TEXT_DEACTIVATE)

    if (!deviceAdminNodes.isNullOrEmpty()) {
      Log.d(TAG, "Detected Device Admin screen with Kavach")
      return true
    }

    if (!deactivateNodes.isNullOrEmpty()) {
      Log.d(TAG, "Detected Deactivate button with Kavach")
      return true
    }

    return false
  }

  /**
   * Detects if user is on Accessibility settings screen for Kavach. This screen allows disabling
   * the accessibility service which we must block.
   *
   * Detection Strategy (works across all OEMs):
   * - Pixel: Shows "Use Kavach" toggle
   * - Samsung: Shows "On" toggle with "Kavach" title
   * - Both: Show "Kavach shortcut" option and the description about power menu
   */
  private fun isKavachAccessibilityScreen(root: AccessibilityNodeInfo): Boolean {
    val kavachNodes = root.findAccessibilityNodeInfosByText(TEXT_KAVACH)
    if (kavachNodes.isNullOrEmpty()) return false

    // PRIMARY CHECK: Look for the unique service description that appears on ALL devices
    // Both screenshots show: "Kavach monitors for power menu..."
    val descriptionNodes = root.findAccessibilityNodeInfosByText("monitors for power menu")
    if (!descriptionNodes.isNullOrEmpty()) {
      Log.d(TAG, "Detected Kavach Accessibility screen via description text")
      return true
    }

    // SECONDARY CHECK: "Kavach shortcut" is unique to accessibility service settings
    val shortcutNodes = root.findAccessibilityNodeInfosByText("Kavach shortcut")
    if (!shortcutNodes.isNullOrEmpty()) {
      Log.d(TAG, "Detected Kavach Accessibility screen via 'Kavach shortcut' option")
      return true
    }

    // TERTIARY CHECK: "Use Kavach" toggle (Pixel/Stock Android)
    val useKavachNodes = root.findAccessibilityNodeInfosByText("Use Kavach")
    if (!useKavachNodes.isNullOrEmpty()) {
      Log.d(TAG, "Detected Kavach Accessibility screen via 'Use Kavach' toggle")
      return true
    }

    return false
  }

  /**
   * Detects if user is attempting a dangerous action on Kavach's App Info screen. Dangerous
   * actions: Uninstall, Force stop
   *
   * NOTE: We allow viewing App Info, but block these specific actions.
   */
  private fun isKavachDangerousAction(root: AccessibilityNodeInfo): Boolean {
    val kavachNodes = root.findAccessibilityNodeInfosByText(TEXT_KAVACH)
    if (kavachNodes.isNullOrEmpty()) return false

    // Check if we're on App Info screen
    val appInfoNodes = root.findAccessibilityNodeInfosByText(TEXT_APP_INFO)
    if (appInfoNodes.isNullOrEmpty()) return false

    // Now check for dangerous action buttons being present AND focused/clicked
    // We look for Uninstall button
    val uninstallNodes = root.findAccessibilityNodeInfosByText(TEXT_UNINSTALL)
    if (!uninstallNodes.isNullOrEmpty()) {
      for (node in uninstallNodes) {
        // Check if the uninstall button is focused or was just clicked
        // We detect this by checking if it's the focused element or if there's
        // a confirmation dialog appearing
        if (node.isFocused || node.isAccessibilityFocused) {
          Log.d(TAG, "Detected focused Uninstall button")
          return true
        }

        // Also check parent for focus (some UIs wrap buttons)
        val parent = node.parent
        if (parent != null && (parent.isFocused || parent.isAccessibilityFocused)) {
          Log.d(TAG, "Detected focused Uninstall parent")
          return true
        }
      }
    }

    // Check for uninstall confirmation dialog
    // Samsung and other OEMs show "Uninstall" in a dialog
    val confirmNodes = root.findAccessibilityNodeInfosByText("Do you want to uninstall")
    if (!confirmNodes.isNullOrEmpty()) {
      Log.d(TAG, "Detected uninstall confirmation dialog")
      return true
    }

    // Check for "OK" button in context of uninstall (confirmation dialog)
    val okNodes = root.findAccessibilityNodeInfosByText("OK")
    val cancelNodes = root.findAccessibilityNodeInfosByText("Cancel")
    if (!uninstallNodes.isNullOrEmpty() && !okNodes.isNullOrEmpty() && !cancelNodes.isNullOrEmpty()
    ) {
      // If we see Uninstall + OK + Cancel together, it's likely the confirmation dialog
      Log.d(TAG, "Detected uninstall confirmation dialog (OK/Cancel pattern)")
      return true
    }

    return false
  }

  // ============================================================================
  // Power Dialog Detection and Blocking
  // ============================================================================

  private fun isPowerDialog(
          className: String,
          event: AccessibilityEvent,
          packageName: String
  ): Boolean {
    // CRITICAL: Ignore our own app. "Block Phone Reboot" text in settings triggers this!
    if (packageName == this.packageName) return false

    // STEP 1: Check for definitive Power Dialog class names
    // These class names are specific to the power menu dialog and are highly reliable
    var isDefinitivePowerDialogClass = false
    for (pattern in POWER_DIALOG_CLASSES) {
      if (className.contains(pattern, ignoreCase = true)) {
        Log.d(TAG, "Power dialog detected via class: $className")
        isDefinitivePowerDialogClass = true
        break
      }
    }

    // If the class definitively indicates a power dialog, block immediately
    if (isDefinitivePowerDialogClass) {
      return true
    }

    // STEP 2: For text-based detection, apply stricter filtering
    // CRITICAL: The notification shade (StatusBar, NotificationShade) is also from systemui
    // but we should NOT block it just because it contains "emergency" or similar words.
    // Only proceed with text checks if we're NOT in notification shade contexts.

    // Skip text-based detection for notification/status bar UI elements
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
      // This is notification shade, not power menu. Don't check text content.
      Log.d(TAG, "Skipping power check: Notification shade context ($className)")
      return false
    }

    // STEP 3: Text-based detection with additional validation
    // For generic/unknown classes, we need BOTH:
    // a) Power keywords in text
    // b) Event type should be window state change (dialogs trigger this, not content changes)
    val text = getEventText(event)
    val contentDesc = getEventContentDescription(event)

    if (containsAnyKeyword(text, contentDesc, POWER_KEYWORDS)) {
      // Additional safeguard: Power dialogs typically trigger TYPE_WINDOW_STATE_CHANGED
      // Content updates (like notification text) use TYPE_WINDOW_CONTENT_CHANGED
      if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
        Log.d(TAG, "Power dialog detected via content (window state change): $text")
        return true
      } else {
        // Log but don't block - this is likely a false positive from content updates
        Log.d(TAG, "Power keywords found but event type is content change, ignoring: $text")
      }
    }

    return false
  }

  private fun handlePowerDialogDetected() {
    // MASTER CHECK: Only proceed if timer session is active (locked)
    if (!KavachPreferences.isBlockerEffectivelyActive(this)) {
      Log.d(TAG, "Power dialog detected but timer is not active")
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

  private fun handleBatteryStateChange(batteryPct: Int, newIsCharging: Boolean) {
    if (batteryPct == -1) return

    // Update state
    val wasCharging = isCharging
    isCharging = newIsCharging

    // If we just started charging, and we were in strict lock mode, relax it
    if (!wasCharging && isCharging && overlayView != null && !isOverlayDismissible) {
      Log.d(TAG, "Device plugged in, allowing dismissal")
      isOverlayDismissible = true
      overlayMessage = "Charging Detected"
      overlaySubMessage = "You can now close this screen"
      return
    }

    // Check feature and thresholds
    if (KavachPreferences.isBatteryProtectionEnabled(this) && !isCharging) {
      checkBatteryThresholds(batteryPct)
    }

    // Always update the last battery level to ensure accurate tracking
    lastBatteryLevel = batteryPct
  }

  // State to track the last level we successfully processed/warned about
  private var lastProcessedLevel = -1

  private fun checkBatteryThresholds(batteryPct: Int) {
    // Optimization: If the battery level hasn't changed since we last processed it, do nothing.
    // This prevents spamming on repeated broadcasts for the same level.
    if (batteryPct == lastProcessedLevel) return

    val configStr = KavachPreferences.getBatteryProtectionConfig(this)
    val rules = BatteryConfigParser.deserialize(configStr)

    // Find the rule with the lowest level that is currently applicable (battery <= level)
    val activeRule = rules.filter { batteryPct <= it.level }.minByOrNull { it.level }

    if (activeRule == null) {
      lastProcessedLevel = batteryPct
      return
    }

    // Logic:
    // WARN/NOTIFY should only trigger if we crossed into a new threshold or if it's a fresh drop.
    // However, if we are in STRICT mode, we might want to be persistent (but user asked for reduced
    // frequency for warning).
    // The previous issue was "warning userr by showing block screen, its too frequent".
    // So for WARN, we only show it ONCE when he hits that level.

    // Check if we already handled this constraint for this specific level drop
    // We update lastProcessedLevel AT THE END of successful handling.

    when (activeRule.action) {
      BatteryProtectionAction.STRICT -> {
        // Strict is continuous block, so we must show it every time if he tries to dismiss (but
        // overlay handles non-dismissable)
        // Re-showing it ensures if he managed to kill it, it comes back.
        showOverlay(
                message = "Battery Depleted ($batteryPct%)",
                subMessage = "Strict Lock active below ${activeRule.level}%",
                dismissible = false
        )
      }
      BatteryProtectionAction.WARN -> {
        // Warning is dismissible. Show only if we haven't shown it for this level yet.
        // Or if we dropped further.
        if (batteryPct < lastProcessedLevel || lastProcessedLevel == -1) {
          showOverlay(
                  message = "Battery Warning ($batteryPct%)",
                  subMessage = "Please charge your phone",
                  dismissible = true
          )
        }
      }
      BatteryProtectionAction.NOTIFY -> {
        // Only notify if we just crossed the threshold to avoid spamming
        // e.g. if rule is 10%, and we go 11->10.
        // We compare against the rule level directly.
        if (lastProcessedLevel > activeRule.level && batteryPct <= activeRule.level) {
          android.widget.Toast.makeText(
                          this,
                          "Battery Low: $batteryPct% (Trigger: ${activeRule.level}%)",
                          android.widget.Toast.LENGTH_LONG
                  )
                  .show()
        }
      }
      BatteryProtectionAction.NONE -> {
        // Do nothing
      }
    }

    lastProcessedLevel = batteryPct
  }

  // ============================================================================
  // Overlay Management
  // ============================================================================

  private fun showOverlay(
          message: String = "Don't leave your\nsafe zone",
          subMessage: String = "Power actions are blocked by Kavach",
          dismissible: Boolean = true
  ) {
    // Update State
    overlayMessage = message
    overlaySubMessage = subMessage
    isOverlayDismissible = dismissible

    if (overlayView != null) {
      // Compose auto-updates, just ensure lifecycle is resumed
      lifecycleOwner?.onResume()
      return
    }

    showDebugToast("Logic: Showing Overlay")

    lifecycleOwner?.onResume()

    overlayView =
            ComposeView(this).apply {
              setViewTreeLifecycleOwner(lifecycleOwner)
              setViewTreeSavedStateRegistryOwner(lifecycleOwner)
              setContent {
                val context = androidx.compose.ui.platform.LocalContext.current
                val delayMs = KavachPreferences.getBlockDelay(context)

                // Use the Service members (State backed)
                BlockingScreen(
                        delayMs = delayMs,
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
      android.widget.Toast.makeText(this, toastMessage, android.widget.Toast.LENGTH_SHORT).show()
    }
  }

  private fun showDebugToast(message: String) {
    if (DEBUG_MODE) {
      android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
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

    if (batteryReceiver != null) {
      try {
        unregisterReceiver(batteryReceiver)
      } catch (e: Exception) {
        Log.e(TAG, "Error unregistering battery receiver", e)
      }
      batteryReceiver = null
    }

    // Cancel pending handler callbacks to prevent leaks
    pendingYouTubeCheck?.let { mainHandler.removeCallbacks(it) }
    pendingInstagramCheck?.let { mainHandler.removeCallbacks(it) }
    mainHandler.removeCallbacksAndMessages(null)

    Log.d(TAG, "Kavach Accessibility Service destroyed")
  }

  private fun getEventText(event: AccessibilityEvent): String {
    return event.text.joinToString(" ")
  }

  private fun getEventContentDescription(event: AccessibilityEvent): String {
    return event.contentDescription?.toString() ?: ""
  }

  // --- Access Time Enforcement ---

  private fun checkAccessTime(config: RuleConfig?, ruleId: String): Boolean {
    if (config == null) return false // No config, follow main block rule

    val now = System.currentTimeMillis()
    val lastUsedCalendar = Calendar.getInstance().apply { timeInMillis = config.lastUsedDate }
    val currentCalendar = Calendar.getInstance().apply { timeInMillis = now }

    val isSameDay =
            lastUsedCalendar.get(Calendar.YEAR) == currentCalendar.get(Calendar.YEAR) &&
                    lastUsedCalendar.get(Calendar.DAY_OF_YEAR) ==
                            currentCalendar.get(Calendar.DAY_OF_YEAR)

    // Effective values (reset if new day)
    val effectiveBlockedForToday = if (isSameDay) config.isBlockedForToday else false
    val effectiveUsedTime = if (isSameDay) config.usedTimeMinutes else 0

    // 1. Check if Blocked For Today (Override)
    if (effectiveBlockedForToday) return false

    // 2. Check Day
    val calendar = Calendar.getInstance()
    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2, ... Sat=7
    // Map to 0-6 index where 0=Sun
    val dayIndex = dayOfWeek - 1

    // Check if char at dayIndex is '1'
    if (dayIndex < 0 ||
                    dayIndex >= config.selectedDays.length ||
                    config.selectedDays[dayIndex] != '1'
    ) {
      return false // Day not allowed
    }

    // 3. Check Time Limit
    if (effectiveUsedTime < config.timeLimitMinutes) {
      // ALLOWED
      throttleUsageIncrement(ruleId)
      return true
    }

    return false // Time up
  }

  private fun throttleUsageIncrement(ruleId: String) {
    val now = System.currentTimeMillis()
    val lastTime = lastUsageIncrementTime[ruleId] ?: 0L

    if (now - lastTime >= USAGE_INCREMENT_INTERVAL_MS) {
      lastUsageIncrementTime[ruleId] = now
      // Increment in DB
      KavachRepository.incrementRuleUsage(ruleId, 1) // 1 minute
      Log.d(TAG, "AccessTime: Incremented usage for $ruleId")
    }
  }
}
