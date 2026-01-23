package com.example.kavach.util

import android.content.Context
import com.example.kavach.data.AppDatabase
import com.example.kavach.data.entities.BlockLog
import com.example.kavach.data.entities.BlockType
import com.example.kavach.data.entities.BlockedApp
import com.example.kavach.data.entities.FocusSession
import com.example.kavach.data.entities.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

object KavachRepository {

  private var database: AppDatabase? = null
  private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  // --- User Preferences State Flows (Backed by Room) ---
  // We observe the DB flow and map it to individual fields.
  // Default values match the UserPreferences entity defaults.

  private val _userPreferencesFlow = MutableStateFlow<UserPreferences?>(null)

  val isBlockingActive: StateFlow<Boolean> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.isBlockingEnabled }
            .stateIn(repositoryScope, SharingStarted.Eagerly, true)
  }

  val blockDelay: StateFlow<Long> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.blockDelay }
            .stateIn(repositoryScope, SharingStarted.Eagerly, 3000L)
  }

  val isShortsBlockEnabled: StateFlow<Boolean> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.isShortsBlockEnabled }
            .stateIn(repositoryScope, SharingStarted.Eagerly, false)
  }

  val isReelsBlockEnabled: StateFlow<Boolean> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.isReelsBlockEnabled }
            .stateIn(repositoryScope, SharingStarted.Eagerly, false)
  }

  val isInstaSearchBlockEnabled: StateFlow<Boolean> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.isInstaSearchBlockEnabled }
            .stateIn(repositoryScope, SharingStarted.Eagerly, false)
  }

  val isDeveloperOptionsBlockEnabled: StateFlow<Boolean> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.isDeveloperOptionsBlockEnabled }
            .stateIn(repositoryScope, SharingStarted.Eagerly, false)
  }

  val isFamilyFilterEnabled: StateFlow<Boolean> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.isFamilyFilterEnabled }
            .stateIn(repositoryScope, SharingStarted.Eagerly, false)
  }

  val isBatteryOptimizationEnabled: StateFlow<Boolean> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.isBatteryOptimizationEnabled }
            .stateIn(repositoryScope, SharingStarted.Eagerly, false)
  }

  // Lock State
  val lockEndTime: StateFlow<Long> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.lockEndTime }
            .stateIn(repositoryScope, SharingStarted.Eagerly, 0L)
  }

  val lockType: StateFlow<String> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.lockType }
            .stateIn(repositoryScope, SharingStarted.Eagerly, "NONE")
  }

  val streakStartTime: StateFlow<Long> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.streakStartTime }
            .stateIn(repositoryScope, SharingStarted.Eagerly, 0L)
  }

  val lastCelebratedMilestoneIndex: StateFlow<Int> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.lastCelebratedMilestoneIndex }
            .stateIn(repositoryScope, SharingStarted.Eagerly, -1)
  }

  // Delay Lock Configuration
  val delayDuration: StateFlow<Long> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.delayDuration }
            .stateIn(repositoryScope, SharingStarted.Eagerly, 30 * 60 * 1000L)
  }

  val delayUnlockRequestTime: StateFlow<Long> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.delayUnlockRequestTime }
            .stateIn(repositoryScope, SharingStarted.Eagerly, 0L)
  }

  val randomTextLength: StateFlow<Int> by lazy {
    _userPreferencesFlow
            .filterNotNull()
            .map { it.randomTextLength }
            .stateIn(repositoryScope, SharingStarted.Eagerly, 100)
  }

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

    repositoryScope.launch {
      val dao = database?.userPreferencesDao()
      // Ensure default preferences exist
      if (dao?.getUserPreferencesSync() == null) {
        dao?.insertOrUpdate(UserPreferences())
      }

      // Hook up the flow source
      dao?.getUserPreferences()?.collect { prefs ->
        if (prefs != null) {
          _userPreferencesFlow.value = prefs
        }
      }
    }

    // Handle crash/kill session cleanup
    repositoryScope.launch {
      val lastActive = database?.statsDao()?.getCurrentActiveSession()
      if (lastActive != null && !isBlockingEffectivelyActive()) {
        endFocusSession()
      }
    }

    isInitialized = true
  }

  // Deprecated but kept for compatibility if needed, though mostly unused now
  fun refreshState(context: Context) {
    // No-op, managed by Flow
  }

  // --- Helper Logic ---

  fun isBlockingEffectivelyActive(): Boolean {
    // Efficient memory-only check using current StateFlow values
    val type = lockType.value
    val endTime = lockEndTime.value
    return when (type) {
      "NONE" -> endTime > 0
      "TIMER", "DELAY", "RANDOM_TEXT" -> endTime > System.currentTimeMillis()
      else -> false
    }
  }

  // --- Update Methods (Suspending for Room) ---

  fun updateBlockingActive(active: Boolean) {
    repositoryScope.launch { database?.userPreferencesDao()?.updateBlockingEnabled(active) }
  }

  fun updateDeveloperOptionsBlockState(enabled: Boolean) {
    repositoryScope.launch {
      database?.userPreferencesDao()?.updateDeveloperOptionsBlockEnabled(enabled)
    }
  }

  fun updateBlockDelay(delay: Long) {
    repositoryScope.launch { database?.userPreferencesDao()?.updateBlockDelay(delay) }
  }

  fun updateLockState(endTime: Long, type: String) {
    repositoryScope.launch { database?.userPreferencesDao()?.updateLockState(endTime, type) }
  }

  fun updateStreakStartTime(timestamp: Long) {
    repositoryScope.launch { database?.userPreferencesDao()?.updateStreakStartTime(timestamp) }
  }

  fun updateLastCelebratedMilestoneIndex(index: Int) {
    repositoryScope.launch {
      database?.userPreferencesDao()?.updateLastCelebratedMilestoneIndex(index)
    }
  }

  fun updateShortsBlockState(enabled: Boolean) {
    repositoryScope.launch { database?.userPreferencesDao()?.updateShortsBlockEnabled(enabled) }
  }

  fun updateReelsBlockState(enabled: Boolean) {
    repositoryScope.launch { database?.userPreferencesDao()?.updateReelsBlockEnabled(enabled) }
  }

  fun updateInstaSearchBlockState(enabled: Boolean) {
    repositoryScope.launch {
      database?.userPreferencesDao()?.updateInstaSearchBlockEnabled(enabled)
    }
  }

  fun updateFamilyFilterState(enabled: Boolean) {
    repositoryScope.launch { database?.userPreferencesDao()?.updateFamilyFilterEnabled(enabled) }
  }

  fun updateBatteryOptimizationState(enabled: Boolean) {
    repositoryScope.launch {
      database?.userPreferencesDao()?.updateBatteryOptimizationEnabled(enabled)
    }
  }

  fun updateDelayDuration(duration: Long) {
    repositoryScope.launch { database?.userPreferencesDao()?.updateDelayDuration(duration) }
  }

  fun updateDelayUnlockRequestTime(timestamp: Long) {
    repositoryScope.launch {
      database?.userPreferencesDao()?.updateDelayUnlockRequestTime(timestamp)
    }
  }

  fun updateRandomTextLength(length: Int) {
    repositoryScope.launch { database?.userPreferencesDao()?.updateRandomTextLength(length) }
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

  // Compatibility helpers for transition
  fun isLocked(): Boolean {
    // Just for compatibility with old KavachPreferences usage pattern if needed
    return System.currentTimeMillis() < lockEndTime.value
  }
}
