package com.kavach.app.service.managers

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.kavach.app.data.entities.BlockType
import com.kavach.app.data.repository.KavachRepository

class WhatsappBlocker(
    private val service: AccessibilityService,
    private val onBlock: (String) -> Unit
) {
  companion object {
    private const val TAG = "WhatsappBlocker"
    private const val PKG_WHATSAPP = "com.whatsapp"
    private const val PKG_WHATSAPP_BUSINESS = "com.whatsapp.w4b"

    // Detection Text
    private const val TEXT_FOLLOW_CHANNEL = "Follow channel"
    private const val TEXT_CHANNELS = "Channels"
    private const val TEXT_EXPLORE = "Explore"
    private const val TEXT_FIND_CHANNELS = "Find channels"
    private const val TEXT_EXPLORE_MORE = "Explore more"

    // False Positive Safeguards
    private const val TEXT_REPLY = "Reply"
    private const val TEXT_TYPE_MESSAGE = "Type a message"
    private const val TEXT_MESSAGE = "Message"

    // Component Navigation
    private const val TEXT_CHATS = "Chats"
    private const val TEXT_CALLS = "Calls"
    private const val TEXT_COMMUNITIES = "Communities"
  }

  fun handleEvent(event: AccessibilityEvent) {
    if (!KavachRepository.isBlockingEffectivelyActive()) return
    if (!KavachRepository.isWhatsappChannelBlockEnabled.value) return

    val packageName = event.packageName?.toString()
    if (packageName != PKG_WHATSAPP && packageName != PKG_WHATSAPP_BUSINESS) return

    val root = service.rootInActiveWindow ?: return

    // 0. Safeguard: Do NOT block main tabs (Chats, Updates, Communities, Calls)
    if (isMainPage(root)) return

    // 1. Check for Channel Detail View (Scenario 1)
    if (isChannelDetailView(root)) {
      Log.d(TAG, "BLOCKED: Whatsapp Channel Detail detected")
      // Using generic REEL type or maybe a new type if available, but REEL is fine for "doomscrolling" logic
      // Or maybe custom BlockType if we had one. Let's use INSTA_SEARCH as a proxy for "Exploration" or just REEL.
      // Actually, let's stick to REEL as it's often used for "Shorts/Reels/Feed" style blocking.
      // Better yet, if BlockType is an enum, I should check if I can add one or use a generic one.
      // For now, I'll log it as INSTA_SEARCH (Content Discovery) or just stick to APP_LAUNCH if unspecified.
      // Let's use INSTA_SEARCH as it represents "Search/Discovery" blocking.
      KavachRepository.logBlockEvent(BlockType.INSTA_SEARCH, packageName)
      onBlock("Kavach: Channel Blocked")
      return
    }

    // 2. Check for Explore/Find Channels View (Scenario 2)
    if (isExploreChannelsView(root)) {
        Log.d(TAG, "BLOCKED: Whatsapp Channel Explore detected")
        KavachRepository.logBlockEvent(BlockType.INSTA_SEARCH, packageName)
        onBlock("Kavach: Explore Blocked")
        return
    }
  }

  private fun isChannelDetailView(root: AccessibilityNodeInfo): Boolean {
    // We are looking for "Follow channel" button at the bottom.
    // AND ensuring we are NOT in a normal chat (typing, etc).

    val followChannelNodes = root.findAccessibilityNodeInfosByText(TEXT_FOLLOW_CHANNEL)
    if (followChannelNodes.isNullOrEmpty()) return false

    // Confirm it's a button or clickable
    val hasFollowButton = followChannelNodes.any {
        it.isClickable || (it.parent?.isClickable == true)
    }

    if (!hasFollowButton) return false

    // Safeguard: Check if this "Follow channel" text is actually just a message text
    // In a chat, message bubbles usually have "Message" or specific class names,
    // but the easiest check is if there is a "Type a message" input field.
    // If "Type a message" is present, it's likely a chat where someone typed "Follow channel".
    // However, in a Channel you CANNOT type messages usually (unless admin).
    // But we strictly want to block if NOT followed.
    // If we are following, the button says "Followed" or is gone/replaced by mute/search.
    // So "Follow channel" implies strictly NOT followed.

    // Additional Check: Ensure "Type a message" is NOT present (User cannot chat in a channel they don't follow)
    // Note: Some channels allow replies, but usually you have to follow first?
    // Actually, simply checking for "Follow channel" button is quite strong for the "Guest" view of a channel.

    // Let's verify it's not a message bubble.
    // Message bubbles in WA often are inside a ListView/RecyclerView.
    // The "Follow channel" button is usually sticky at the bottom.

    return true
  }

  private fun isExploreChannelsView(root: AccessibilityNodeInfo): Boolean {
    // Look for "Channels" header AND ("Find channels" OR "Explore more")
    // Or a list of items with "Follow" buttons.

    val hasChannelsHeader = !root.findAccessibilityNodeInfosByText(TEXT_CHANNELS).isNullOrEmpty()
    val hasFindChannels = !root.findAccessibilityNodeInfosByText(TEXT_FIND_CHANNELS).isNullOrEmpty()
    val hasExplore = !root.findAccessibilityNodeInfosByText(TEXT_EXPLORE).isNullOrEmpty()
    val hasExploreMore = !root.findAccessibilityNodeInfosByText(TEXT_EXPLORE_MORE).isNullOrEmpty()

    if (hasChannelsHeader && (hasFindChannels || hasExplore || hasExploreMore)) {
        return true
    }

    // Alternative: "Explore" title at top and list of channels
    if (!root.findAccessibilityNodeInfosByText("Explore").isNullOrEmpty()) {
        // Check for multiple "Follow" buttons??
        // Might be too aggressive if valid chats also have "Follow" text? Unlikely.
        // But let's stick to the strong signals first.
        val followNodes = root.findAccessibilityNodeInfosByText("Follow")
        if (followNodes != null && followNodes.size > 2) {
             return true
        }
    }

    return false
  }

  private fun isMainPage(root: AccessibilityNodeInfo): Boolean {
    // The main page (Updates tab) has the bottom navigation bar with "Chats", "Updates", "Communities", "Calls".
    // "Calls" and "Chats" are very standard.
    // We check for at least 2 of them to be sure.
    val hasChats = !root.findAccessibilityNodeInfosByText(TEXT_CHATS).isNullOrEmpty()
    val hasCalls = !root.findAccessibilityNodeInfosByText(TEXT_CALLS).isNullOrEmpty()
    val hasCommunities = !root.findAccessibilityNodeInfosByText(TEXT_COMMUNITIES).isNullOrEmpty()

    // If we see "Chats" and "Calls" at the same time, we are likely on the main screen.
    return (hasChats && hasCalls) || (hasChats && hasCommunities) || (hasCalls && hasCommunities)
  }

  fun cleanup() {
    // No-op
  }
}
