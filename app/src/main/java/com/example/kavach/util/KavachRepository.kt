package com.example.kavach.util

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Repository to manage global application state for Kavach. Uses StateFlow for reactive updates and
 * caches preferences in memory to avoid blocking I/O on the main thread (AccessibilityService).
 */
object KavachRepository {

  // Blocking State
  private val _isBlockingActive = MutableStateFlow(false)
  val isBlockingActive: StateFlow<Boolean> = _isBlockingActive.asStateFlow()

  private val _blockDelay = MutableStateFlow(3000L)
  val blockDelay: StateFlow<Long> = _blockDelay.asStateFlow()

  // Feature Toggles
  private val _isReelsBlockEnabled = MutableStateFlow(false)
  val isReelsBlockEnabled: StateFlow<Boolean> = _isReelsBlockEnabled.asStateFlow()

  private val _isShortsBlockEnabled = MutableStateFlow(false)
  val isShortsBlockEnabled: StateFlow<Boolean> = _isShortsBlockEnabled.asStateFlow()

  private val _isInstaSearchBlockEnabled = MutableStateFlow(false)
  val isInstaSearchBlockEnabled: StateFlow<Boolean> = _isInstaSearchBlockEnabled.asStateFlow()

  private val _isDeveloperOptionsBlockEnabled = MutableStateFlow(false)
  val isDeveloperOptionsBlockEnabled: StateFlow<Boolean> =
          _isDeveloperOptionsBlockEnabled.asStateFlow()

  private val _isFamilyFilterEnabled = MutableStateFlow(false)
  val isFamilyFilterEnabled: StateFlow<Boolean> = _isFamilyFilterEnabled.asStateFlow()

  // Custom Blocked Apps
  private val _customBlockedApps = MutableStateFlow<Set<String>>(emptySet())
  val customBlockedApps: StateFlow<Set<String>> = _customBlockedApps.asStateFlow()

  private var isInitialized = false

  /**
   * Initialize the repository with values from SharedPreferences. Should be called in
   * Application.onCreate or Service.onServiceConnected.
   */
  fun initialize(context: Context) {
    if (isInitialized) return

    // Load initial values state
    refreshState(context)
    isInitialized = true
  }

  /**
   * Force refresh state from Preferences (useful if changed externally, though we should aim to
   * route all changes through here).
   */
  fun refreshState(context: Context) {
    _isBlockingActive.value = KavachPreferences.isBlockerEffectivelyActive(context)
    _blockDelay.value = KavachPreferences.getBlockDelay(context)
    _isReelsBlockEnabled.value = KavachPreferences.isReelsBlockEnabled(context)
    _isShortsBlockEnabled.value = KavachPreferences.isShortsBlockEnabled(context)
    _isInstaSearchBlockEnabled.value = KavachPreferences.isInstaSearchBlockEnabled(context)
    _isDeveloperOptionsBlockEnabled.value =
            KavachPreferences.isDeveloperOptionsBlockEnabled(context)
    _isFamilyFilterEnabled.value = KavachPreferences.isFamilyFilterEnabled(context)
    _customBlockedApps.value = KavachPreferences.getCustomBlockedApps(context)
  }

  // --- Lock State ---
  private val _lockEndTime = MutableStateFlow(0L)
  val lockEndTime: StateFlow<Long> = _lockEndTime.asStateFlow()

  private val _lockType = MutableStateFlow("NONE")
  val lockType: StateFlow<String> = _lockType.asStateFlow()

  fun isBlockingEffectivelyActive(): Boolean {
    // Efficient memory-only check
    val type = _lockType.value
    val endTime = _lockEndTime.value
    return when (type) {
      "NONE" -> endTime > 0 // Uses lockEndTime > 0 as "enabled" flag logic from Prefs
      "TIMER", "DELAY", "RANDOM_TEXT" -> endTime > System.currentTimeMillis()
      else -> false
    }
  }

  // --- Update Methods (StateFlow Only) --- Called by KavachPreferences

  fun updateLockState(endTime: Long, type: String) {
    _lockEndTime.value = endTime
    _lockType.value = type
  }

  fun updateBlockDelay(delay: Long) {
    _blockDelay.value = delay
  }

  fun updateReelsBlockState(enabled: Boolean) {
    _isReelsBlockEnabled.value = enabled
  }

  fun updateShortsBlockState(enabled: Boolean) {
    _isShortsBlockEnabled.value = enabled
  }

  fun updateInstaSearchBlockState(enabled: Boolean) {
    _isInstaSearchBlockEnabled.value = enabled
  }

  fun updateDeveloperOptionsBlockState(enabled: Boolean) {
    _isDeveloperOptionsBlockEnabled.value = enabled
  }

  fun updateFamilyFilterState(enabled: Boolean) {
    _isFamilyFilterEnabled.value = enabled
  }

  fun addCustomBlockedAppToState(packageName: String) {
    _customBlockedApps.update { it + packageName }
  }

  fun removeCustomBlockedAppFromState(packageName: String) {
    _customBlockedApps.update { it - packageName }
  }
}
