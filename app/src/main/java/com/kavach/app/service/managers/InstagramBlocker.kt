package com.kavach.app.service.managers

import android.accessibilityservice.AccessibilityService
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

    // Instagram Detection Keywords
    private val INSTAGRAM_REEL_ACTIONS =
            setOf("Like", "Comment", "Share", "Send", "More options", "Audio")
    private val INSTAGRAM_AVOID_KEYWORDS = setOf("Camera", "Follow", "Message", "Delete", "Reply")

    // Reduced cooldown for faster blocking
    private const val INSTAGRAM_BLOCK_COOLDOWN_MS = 150L
    private const val REELS_TAB_BLOCK_COOLDOWN_MS = 1000L
  }

  private var lastInstagramBlockTime = 0L
  private var lastReelsTabBlockTime = 0L

  // Debug Configuration (can be passed in or set here)
  private val DEBUG_MODE = false

  // Cache for avoiding allocations
  private val tempRect = android.graphics.Rect()
  private val cachedClickables = ArrayList<AccessibilityNodeInfo>()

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

      val reelsTabSelected = root?.let { isTabSelected(TEXT_REELS, it) } ?: false
      val bottomNavVisible = root?.let { isBottomNavVisible(it) } ?: false

      // Block only when the Reels tab is explicitly selected.
      if (bottomNavVisible) {
        // Tightened check: Ensure we are DEFINITELY on Reels (bottom tab bar).
        if (reelsTabSelected && currentTime - lastReelsTabBlockTime >= REELS_TAB_BLOCK_COOLDOWN_MS
        ) {
          Log.d(TAG, "BLOCKED: Instagram Reels Tab detected")
          KavachRepository.logBlockEvent(BlockType.REEL, PKG_INSTAGRAM)
          lastInstagramBlockTime = currentTime
          lastReelsTabBlockTime = currentTime
          onBlock("Kavach: Reels Blocked")
        }
      }

      // If bottom nav isn't visible, only block full-screen reels (e.g., opened from Home).
      if (root != null && isInstagramReel(root)) {
        Log.d(TAG, "BLOCKED: Instagram Reels detected (Full Screen)")
        KavachRepository.logBlockEvent(BlockType.REEL, PKG_INSTAGRAM)
        lastInstagramBlockTime = currentTime
        onBlock("Kavach: Reels Blocked")
      }
    }

    // Check for Search / Explore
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
    val rightEdgeThreshold = (screenWidth * 0.80).toInt() // Reverted to 0.80
    val verticalCenterTop = (screenHeight * 0.20).toInt()
    val verticalCenterBottom = (screenHeight * 0.80).toInt()
    val minVerticalSpan = (screenHeight * 0.25).toInt() // Reverted to 0.25
    val tolerance = 30 // Slightly increased tolerance

    cachedClickables.clear()
    collectClickableNodes(root, cachedClickables)

    val centeredRightNodes = ArrayList<AccessibilityNodeInfo>()

    // Efficient filter using tempRect
    for (node in cachedClickables) {
      node.getBoundsInScreen(tempRect)
      val centerY = tempRect.centerY()

      // Bounds check
      if (tempRect.left >= rightEdgeThreshold &&
                      tempRect.width() > 20 &&
                      tempRect.height() > 20 &&
                      centerY >= verticalCenterTop &&
                      centerY <= verticalCenterBottom
      ) {
        centeredRightNodes.add(node)
      }
    }

    // Reduced count requirement (sometimes 1 node might be missing or off-screen)
    if (centeredRightNodes.size < 4) return false // Reverted to 4

    val columns = HashMap<Int, MutableList<AccessibilityNodeInfo>>()

    for (node in centeredRightNodes) {
      node.getBoundsInScreen(tempRect)
      val centerX = tempRect.centerX()

      var foundColumnKey: Int? = null
      for (key in columns.keys) {
        if (abs(centerX - key) <= tolerance) {
          foundColumnKey = key
          break
        }
      }

      if (foundColumnKey != null) {
        columns[foundColumnKey]?.add(node)
      } else {
        columns[centerX] = mutableListOf(node)
      }
    }

    for (column in columns.values) {
      // Reduced column size requirement
      if (column.size >= 3) { // Reverted to 3

        // Calculate span using tempRect to avoid allocations
        var minY = Int.MAX_VALUE
        var maxY = Int.MIN_VALUE

        for (node in column) {
          node.getBoundsInScreen(tempRect)
          val cY = tempRect.centerY()
          if (cY < minY) minY = cY
          if (cY > maxY) maxY = cY
        }

        val verticalSpan = maxY - minY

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

    val displayMetrics = service.resources.displayMetrics
    val screenHeight = displayMetrics.heightPixels
    val minTabY = (screenHeight * 0.90).toInt() // Tabs must be in the bottom 10%

    for (node in nodes) {
      // Check node itself
      if (node.isSelected) {
        node.getBoundsInScreen(tempRect)
        if (tempRect.top >= minTabY) return true
      }

      // Check parent (often the container is selected)
      val parent = node.parent
      if (parent != null && parent.isSelected) {
        parent.getBoundsInScreen(tempRect)
        if (tempRect.top >= minTabY) return true
      }
    }
    return false
  }

  private fun isBottomNavVisible(root: AccessibilityNodeInfo): Boolean {
    // Check for presence of key tab elements (Content Description or Text)
    // We can rely on Text labels for detection
    val hasReels = !root.findAccessibilityNodeInfosByText(TEXT_REELS).isNullOrEmpty()
    val hasSearch = !root.findAccessibilityNodeInfosByText(TEXT_SEARCH).isNullOrEmpty()
    val hasExplore = !root.findAccessibilityNodeInfosByText(TEXT_EXPLORE).isNullOrEmpty()

    // If we see any bottom nav label, assume the bar is visible.
    // This avoids false negatives that would trigger full-screen reel detection.
    return hasReels || hasSearch || hasExplore
  }

  private fun isCommentsVisible(root: AccessibilityNodeInfo): Boolean {
    val hasCommentsTitle = !root.findAccessibilityNodeInfosByText("Comments").isNullOrEmpty()
    val hasRepliesTitle = !root.findAccessibilityNodeInfosByText("Replies").isNullOrEmpty()
    return hasCommentsTitle || hasRepliesTitle
  }

  fun cleanup() {
    // No-op
  }
}
