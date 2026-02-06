package com.kavach.app.service.managers

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.kavach.app.data.entities.BlockType
import com.kavach.app.data.repository.KavachRepository

class BrowserBlocker(
        private val service: AccessibilityService,
        private val onBlock: (String) -> Unit
) {
  companion object {
    private const val TAG = "BrowserBlocker"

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

    private val URL_BAR_IDS =
            listOf(
                    "com.android.chrome:id/url_bar",
                    "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
                    "com.microsoft.emobile:id/url_bar",
                    "com.brave.browser:id/url_bar",
                    "com.opera.browser:id/url_field"
            )
  }

  fun handleEvent(event: AccessibilityEvent) {
    if (!KavachRepository.isBlockingEffectivelyActive()) return

    val packageName = event.packageName?.toString() ?: return
    if (!BROWSER_PACKAGES.contains(packageName)) return

    val root = service.rootInActiveWindow ?: event.source ?: return

    // DIRECT URL CHECK
    // We strictly look for the URL patterns ONLY in the address bar.
    val url = detectUrlFromAddressBar(root)
    if (url.isBlank()) return

    // 1. YouTube Shorts
    if (KavachRepository.isShortsBlockEnabled.value) {
      if (url.contains("youtube.com/shorts", ignoreCase = true)) {
        Log.d(TAG, "BLOCKED: Browser Shorts detected ($packageName)")
        KavachRepository.logBlockEvent(BlockType.REEL, packageName)
        onBlock("Kavach: Shorts Blocked")
        return
      }
    }

    // 2. Instagram Reels
    if (KavachRepository.isReelsBlockEnabled.value) {
      if (url.contains("instagram.com/reel", ignoreCase = true)) {
        Log.d(TAG, "BLOCKED: Browser Reels detected ($packageName)")
        KavachRepository.logBlockEvent(BlockType.REEL, packageName)
        onBlock("Kavach: Reels Blocked")
        return
      }
    }

    // 3. Instagram Search/Explore
    if (KavachRepository.isInstaSearchBlockEnabled.value) {
      if (url.contains("instagram.com/explore", ignoreCase = true) ||
                      url.contains("instagram.com/search", ignoreCase = true)
      ) {
        Log.d(TAG, "BLOCKED: Browser Insta Search/Explore detected ($packageName)")
        KavachRepository.logBlockEvent(BlockType.INSTA_SEARCH, packageName)
        onBlock("Kavach: Search/Explore Blocked")
        return
      }
    }

    // 4. Custom Website Blocking
    val blockedWebsites = KavachRepository.blockedWebsites.value
    if (blockedWebsites.isNotEmpty()) {
      for (website in blockedWebsites) {
        // Normalize the website string to match the URL bar content more reliably
        val normalizedLimit =
                website.replace("https://", "", ignoreCase = true)
                        .replace("http://", "", ignoreCase = true)
                        .replace("www.", "", ignoreCase = true)
                        .trim()

        if (url.contains(normalizedLimit, ignoreCase = true)) {
          Log.d(TAG, "BLOCKED: Restricted Website detected: $website")
          KavachRepository.logBlockEvent(BlockType.WEBSITE_BLOCK, website)
          onBlock("Kavach: Site Blocked")
          return
        }
      }
    }
  }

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
}
