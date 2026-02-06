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

class YouTubeBlocker(
        private val service: AccessibilityService,
        private val onBlock: (String) -> Unit
) {
  companion object {
    private const val TAG = "YouTubeBlocker"
    private const val PKG_YOUTUBE = "com.google.android.youtube"
    private const val TEXT_SHORTS = "Shorts"

    // YouTube Shorts Detection IDs
    private val REEL_IDS =
            listOf(
                    "com.google.android.youtube:id/reel_player",
                    "com.google.android.youtube:id/reel_recycler",
                    "com.google.android.youtube:id/reel_watch_layout"
            )
    private const val ID_PLAYER_SEEKBAR = "com.google.android.youtube:id/player_seekbar"
  }

  private val mainHandler = Handler(Looper.getMainLooper())
  private var pendingCheck: Runnable? = null

  fun handleEvent(event: AccessibilityEvent) {
    // MASTER CHECK: Locked session only
    if (!KavachRepository.isBlockingEffectivelyActive() ||
                    !KavachRepository.isShortsBlockEnabled.value
    )
            return

    if (event.packageName?.toString() != PKG_YOUTUBE) return

    // 1. Immediate Tab Check (Restored)
    // This catches users explicitly tapping the "Shorts" tab
    if (isTabSelected(TEXT_SHORTS)) {
      Log.d(TAG, "BLOCKED: YouTube Shorts detected (Tab Selected)")
      KavachRepository.logBlockEvent(BlockType.REEL, PKG_YOUTUBE)
      onBlock("Kavach: Shorts Blocked")
      return
    }

    // 2. Debounced Structural Check (Robust)
    // This catches Shorts opened from Home feed, Search, etc.
    // Throttle: Only schedule if not already pending
    if (pendingCheck != null) return

    val delayMs = 400L
    pendingCheck = Runnable {
      pendingCheck = null
      try {
        val root = service.rootInActiveWindow
        if (root != null && isYouTubeShorts(root)) {
          Log.d(TAG, "BLOCKED: YouTube Shorts detected (Strong Signal)")
          KavachRepository.logBlockEvent(BlockType.REEL, PKG_YOUTUBE)
          onBlock("Kavach: Shorts Blocked")
        }
      } catch (e: Exception) {
        Log.e(TAG, "Error checking for Shorts", e)
      }
    }
    mainHandler.postDelayed(pendingCheck!!, delayMs)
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

  private fun isTabSelected(tabText: String): Boolean {
    val rootNode = service.rootInActiveWindow ?: return false
    val nodes = rootNode.findAccessibilityNodeInfosByText(tabText) ?: return false

    for (node in nodes) {
      if (node.isSelected) return true
      val parent = node.parent
      if (parent != null && parent.isSelected) return true
    }
    return false
  }

  fun cleanup() {
    pendingCheck?.let { mainHandler.removeCallbacks(it) }
  }
}
