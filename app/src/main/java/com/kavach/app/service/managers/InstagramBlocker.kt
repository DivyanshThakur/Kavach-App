package com.kavach.app.service.managers

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.kavach.app.data.entities.BlockType
import com.kavach.app.data.repository.KavachRepository
import java.util.ArrayList
import java.util.HashMap
import kotlin.math.abs

class InstagramBlocker(
        private val service: AccessibilityService,
        private val onBlock: (String) -> Unit
) {
  companion object {
    private const val TAG = "InstagramBlocker"
    private const val PKG_INSTAGRAM = "com.instagram.android"

    // Detection Text
    private const val TEXT_SEARCH = "Search"
    private const val TEXT_EXPLORE = "Explore"
    private const val TEXT_REELS = "Reels"
    private const val TEXT_HOME = "Home"

    // Instagram Detection Keywords
    private val INSTAGRAM_REEL_ACTIONS =
            setOf("Like", "Comment", "Share", "Send", "More options", "Audio")
    private val INSTAGRAM_AVOID_KEYWORDS = setOf("Camera", "Follow", "Message", "Delete", "Reply")

    // Reduced cooldown for faster blocking
    private const val INSTAGRAM_BLOCK_COOLDOWN_MS = 150L
  }

  private val mainHandler = Handler(Looper.getMainLooper())
  private var lastInstagramBlockTime = 0L
  private var pendingReelCheck: Runnable? = null
  private var lastReelsTabSelected = false

  // Debug Configuration (can be passed in or set here)
  private val DEBUG_MODE = false

  fun handleEvent(event: AccessibilityEvent) {
    if (!KavachRepository.isBlockingEffectivelyActive()) return
    if (event.packageName?.toString() != PKG_INSTAGRAM) return
    val root = service.rootInActiveWindow

    // Check for Reels
    if (KavachRepository.isReelsBlockEnabled.value) {
      val currentTime = System.currentTimeMillis()
      if (currentTime - lastInstagramBlockTime < INSTAGRAM_BLOCK_COOLDOWN_MS) {
        return
      }

      // 1. Immediate Tab Check (Fastest)
      val reelsTabSelected = root?.let { isTabSelected(TEXT_REELS, it) } ?: false
      if (reelsTabSelected && !lastReelsTabSelected) {
        Log.d(TAG, "BLOCKED: Instagram Reels Tab detected")
        KavachRepository.logBlockEvent(BlockType.REEL, PKG_INSTAGRAM)
        lastInstagramBlockTime = currentTime
        onBlock("Kavach: Reels Blocked")
        lastReelsTabSelected = true
        return
      }

      // Throttle: Only schedule a new check if one isn't already pending.
      // This ensures we check every 150ms during continuous scrolling/usage.
      if (pendingReelCheck != null) return

      // Reduced delay for faster visual detection
      val delayMs = 150L
      pendingReelCheck = Runnable {
        pendingReelCheck = null // Reset flag
        try {
          val callbackTime = System.currentTimeMillis()
          if (callbackTime - lastInstagramBlockTime < INSTAGRAM_BLOCK_COOLDOWN_MS) {
            return@Runnable
          }

          val root = service.rootInActiveWindow ?: return@Runnable

          // Robust Loop Prevention:
          // If the Bottom Navigation Bar is visible (Home, Reels, etc. buttons present)
          // AND the Reels tab is NOT currently selected...
          // Then we are surfing the Feed, Search, or Profile.
          // Structural detection here would flag reel-posts as full reels, causing infinite blocks.
          // We only want to block if:
          // 1. We are explicitly on the Reels Tab (handled by isTabSelected combined with below)
          // 2. We are in Full Screen Mode (Bottom Nav is hidden)
          if (isBottomNavVisible(root) && !isTabSelected(TEXT_REELS, root)) {
            return@Runnable
          }

          if (isInstagramReel(root)) {
            Log.d(TAG, "BLOCKED: Instagram Reels detected (Multi-Signal)")
            KavachRepository.logBlockEvent(BlockType.REEL, PKG_INSTAGRAM)
            lastInstagramBlockTime = callbackTime
            onBlock("Kavach: Reels Blocked")
          }
        } catch (e: Exception) {
          Log.e(TAG, "Error checking for Instagram Reels", e)
        }
      }
      mainHandler.postDelayed(pendingReelCheck!!, delayMs)
    }

    // Check for Search / Explore
    lastReelsTabSelected = root?.let { isTabSelected(TEXT_REELS, it) } ?: lastReelsTabSelected

    if (KavachRepository.isInstaSearchBlockEnabled.value) {
      if (isTabSelected(TEXT_SEARCH) || isTabSelected(TEXT_EXPLORE)) {
        Log.d(TAG, "BLOCKED: Instagram Search Tab detected")
        KavachRepository.logBlockEvent(BlockType.INSTA_SEARCH, PKG_INSTAGRAM)
        onBlock("Kavach: Search Blocked")
        return
      }
    }
  }

  private fun isInstagramReel(root: AccessibilityNodeInfo): Boolean {
    if (isCommentsVisible(root)) {
      if (DEBUG_MODE) Log.d(TAG, "Instagram: Comments UI visible - NOT a Reel")
      return false
    }
    val hasCenteredRightRail = detectCenteredRightActionRail(root)
    if (!hasCenteredRightRail) {
      if (DEBUG_MODE) Log.d(TAG, "Instagram: No centered right-side action rail - NOT a Reel")
      return false
    }
    return true
  }

  private fun detectCenteredRightActionRail(root: AccessibilityNodeInfo): Boolean {
    val displayMetrics = service.resources.displayMetrics
    val screenWidth = displayMetrics.widthPixels
    val screenHeight = displayMetrics.heightPixels

    // Relaxed thresholds for better detection
    val rightEdgeThreshold = (screenWidth * 0.75).toInt() // Was 0.80
    val verticalCenterTop = (screenHeight * 0.20).toInt()
    val verticalCenterBottom = (screenHeight * 0.80).toInt()
    val minVerticalSpan = (screenHeight * 0.20).toInt() // Was 0.25
    val tolerance = 30 // Slightly increased tolerance

    val clickables = ArrayList<AccessibilityNodeInfo>()
    collectClickableNodes(root, clickables)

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

    // Reduced count requirement (sometimes 1 node might be missing or off-screen)
    if (centeredRightNodes.size < 3) return false // Was 4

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

    for (column in columns.values) {
      // Reduced column size requirement
      if (column.size >= 2) { // Was 3
        val yPositions =
                column.map { node ->
                  val rect = android.graphics.Rect()
                  node.getBoundsInScreen(rect)
                  rect.centerY()
                }
        val verticalSpan = yPositions.maxOrNull()!! - yPositions.minOrNull()!!

        if (verticalSpan >= minVerticalSpan) {
          if (validateReelActionContent(column)) {
            return true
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

      for (avoid in INSTAGRAM_AVOID_KEYWORDS) {
        if (desc.contains(avoid, ignoreCase = true)) {
          return false
        }
      }

      distinctDescriptions.add(desc)

      for (action in INSTAGRAM_REEL_ACTIONS) {
        if (desc.contains(action, ignoreCase = true)) {
          reelActionMatchCount++
          break
        }
      }
    }

    if (nodes.size > 2 && distinctDescriptions.size <= 1) {
      return false
    }

    if (reelActionMatchCount >= 2) {
      return true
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

  private fun isTabSelected(tabText: String, root: AccessibilityNodeInfo? = null): Boolean {
    val rootNode = root ?: service.rootInActiveWindow ?: return false
    val nodes = rootNode.findAccessibilityNodeInfosByText(tabText) ?: return false

    for (node in nodes) {
      if (node.isSelected) return true
      val parent = node.parent
      if (parent != null && parent.isSelected) return true
    }
    return false
  }

  private fun isBottomNavVisible(root: AccessibilityNodeInfo): Boolean {
    // Check for presence of key tab elements (Content Description or Text)
    val hasHome = !root.findAccessibilityNodeInfosByText(TEXT_HOME).isNullOrEmpty()
    val hasReels = !root.findAccessibilityNodeInfosByText(TEXT_REELS).isNullOrEmpty()

    // If we see both Home and Reels, the Bottom Navigation Bar is definitively visible.
    // In Full Screen Reels, these are typically hidden.
    return hasHome && hasReels
  }

  private fun isCommentsVisible(root: AccessibilityNodeInfo): Boolean {
    val hasCommentsTitle = !root.findAccessibilityNodeInfosByText("Comments").isNullOrEmpty()
    val hasRepliesTitle = !root.findAccessibilityNodeInfosByText("Replies").isNullOrEmpty()
    return hasCommentsTitle || hasRepliesTitle
  }

  fun cleanup() {
    pendingReelCheck?.let { mainHandler.removeCallbacks(it) }
  }
}
