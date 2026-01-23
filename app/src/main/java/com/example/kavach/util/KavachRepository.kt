package com.example.kavach.util

import android.content.Context
import com.example.kavach.data.AppDatabase
import com.example.kavach.data.entities.BlockLog
import com.example.kavach.data.entities.BlockType
import com.example.kavach.data.entities.BlockedApp
import com.example.kavach.data.entities.FocusSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

object KavachRepository {

  private var database: AppDatabase? = null
  private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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

  // Custom Blocked Apps (Source of Truth: Room DB)
  val customBlockedApps: StateFlow<Set<String>> by lazy {
    database?.blockedAppDao()
            ?.getAllBlockedPackages()
            ?.map { it.toSet() }
            ?.stateIn(repositoryScope, SharingStarted.Eagerly, emptySet())
            ?: MutableStateFlow(emptySet())
  }

  private var isInitialized = false

  fun initialize(context: Context) {
    if (isInitialized) return
    database = AppDatabase.getDatabase(context)

    // Handle crash/kill session cleanup
    repositoryScope.launch {
      val lastActive = database?.statsDao()?.getCurrentActiveSession()
      if (lastActive != null && !KavachPreferences.isBlockerEffectivelyActive(context)) {
        // If we have an open session but prefs say we are OFF, close it.
        // We use startTime as endTime to discard effectively, or just close it now.
        // Let's close it with current time to save what caught.
        endFocusSession()
      }
    }

    refreshState(context)
    isInitialized = true
  }

  fun refreshState(context: Context) {
    _isBlockingActive.value = KavachPreferences.isBlockerEffectivelyActive(context)
    _blockDelay.value = KavachPreferences.getBlockDelay(context)
    _isReelsBlockEnabled.value = KavachPreferences.isReelsBlockEnabled(context)
    _isShortsBlockEnabled.value = KavachPreferences.isShortsBlockEnabled(context)
    _isInstaSearchBlockEnabled.value = KavachPreferences.isInstaSearchBlockEnabled(context)
    _isDeveloperOptionsBlockEnabled.value =
            KavachPreferences.isDeveloperOptionsBlockEnabled(context)
    _isFamilyFilterEnabled.value = KavachPreferences.isFamilyFilterEnabled(context)
    // CustomBlockedApps is handled via Flow from DB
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
      "NONE" -> endTime > 0
      "TIMER", "DELAY", "RANDOM_TEXT" -> endTime > System.currentTimeMillis()
      else -> false
    }
  }

  // --- State Update Methods ---

  fun updateLockState(endTime: Long, type: String) {
    _lockEndTime.value = endTime
    _lockType.value = type

    // Track Focus Session
    // Note: Logic here is simplified. Ideally we track "Is Active" transitions.
    // We know 'isBlockingEffectivelyActive()' result might change.
    // But this var is just updating local state. The caller usually determines if active.
    // We need to check if we transitioned from Inactive -> Active or Active -> Inactive.

    // However, this method is called frequently. We should rely on explicit start/stop calls,
    // or check the resulting state.
    val isActive = isBlockingEffectivelyActive() // New state
    // We can't easily know "Old State" here without storing it or querying.
    // Let's assume the callers (UI/Service) handle session start/end via dedicated methods below.
  }

  fun startFocusSession() {
    repositoryScope.launch {
      // Close any existing open session first to be safe
      database?.statsDao()?.endAllActiveSessions(System.currentTimeMillis())
      database?.statsDao()?.insertFocusSession(FocusSession(startTime = System.currentTimeMillis()))
    }
  }

  fun endFocusSession() {
    repositoryScope.launch {
      database?.statsDao()?.endAllActiveSessions(System.currentTimeMillis())
    }
  }

  fun logBlockEvent(type: BlockType, packageName: String? = null) {
    repositoryScope.launch {
      database?.statsDao()?.logBlockEvent(BlockLog(blockType = type, packageName = packageName))
    }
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
    repositoryScope.launch {
      database?.blockedAppDao()?.insertBlockedApp(BlockedApp(packageName = packageName))
    }
  }

  fun removeCustomBlockedAppFromState(packageName: String) {
    repositoryScope.launch { database?.blockedAppDao()?.deleteBlockedApp(packageName) }
  }

  // Meditation History (Room DB)
  val meditationHistory:
          StateFlow<List<com.example.kavach.data.entities.MeditationSession>> by lazy {
    database?.meditationDao()
            ?.getAllSessions()
            ?.stateIn(repositoryScope, SharingStarted.Eagerly, emptyList())
            ?: MutableStateFlow(emptyList())
  }

  fun addMeditationSession(durationMs: Long) {
    repositoryScope.launch {
      database?.meditationDao()
              ?.insertSession(
                      com.example.kavach.data.entities.MeditationSession(
                              startTime = System.currentTimeMillis() - durationMs,
                              durationSeconds = durationMs / 1000
                      )
              )
    }
  }

  fun clearMeditationHistory() {
    repositoryScope.launch { database?.meditationDao()?.clear() }
  }

  // --- Stats Flows ---
  val bestFocusStreak: StateFlow<Long> by lazy {
    database?.statsDao()
            ?.getBestFocusDuration()
            ?.map { it ?: 0L }
            ?.stateIn(repositoryScope, SharingStarted.Eagerly, 0L)
            ?: MutableStateFlow(0L)
  }

  val totalSessions: StateFlow<Int> by lazy {
    database?.statsDao()
            ?.getTotalSessionsCount()
            ?.stateIn(repositoryScope, SharingStarted.Eagerly, 0)
            ?: MutableStateFlow(0)
  }
}
