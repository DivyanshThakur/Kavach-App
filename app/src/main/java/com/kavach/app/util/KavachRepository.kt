package com.kavach.app.util

import android.content.Context
import com.kavach.app.data.AppDatabase
import com.kavach.app.data.entities.BlockLog
import com.kavach.app.data.entities.BlockType
import com.kavach.app.data.entities.BlockedApp
import com.kavach.app.data.entities.FocusSession
import com.kavach.app.data.entities.UserPreferences
import com.kavach.app.data.entities.WebKeywordItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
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

  /**
   * Generic helper function to create StateFlow from UserPreferences fields. Reduces duplication
   * across all preference-backed StateFlows.
   */
  private fun <T> preferenceFlow(selector: (UserPreferences) -> T, defaultValue: T): StateFlow<T> =
          _userPreferencesFlow
                  .filterNotNull()
                  .map(selector)
                  .stateIn(repositoryScope, SharingStarted.Eagerly, defaultValue)

  val isBlockingActive: StateFlow<Boolean> by lazy {
    preferenceFlow({ it.isBlockingEnabled }, true)
  }

  val blockDelay: StateFlow<Long> by lazy { preferenceFlow({ it.blockDelay }, 3000L) }

  val isShortsBlockEnabled: StateFlow<Boolean> by lazy {
    preferenceFlow({ it.isShortsBlockEnabled }, false)
  }

  val isReelsBlockEnabled: StateFlow<Boolean> by lazy {
    preferenceFlow({ it.isReelsBlockEnabled }, false)
  }

  val isInstaSearchBlockEnabled: StateFlow<Boolean> by lazy {
    preferenceFlow({ it.isInstaSearchBlockEnabled }, false)
  }

  val isDeveloperOptionsBlockEnabled: StateFlow<Boolean> by lazy {
    preferenceFlow({ it.isDeveloperOptionsBlockEnabled }, false)
  }

  val isBatteryProtectionEnabled: StateFlow<Boolean> by lazy {
    preferenceFlow({ it.batteryProtectionEnabled }, false)
  }

  val batteryProtectionConfig: StateFlow<String> by lazy {
    preferenceFlow({ it.batteryProtectionConfig }, "20:WARN|15:WARN|10:NOTIFY|5:STRICT")
  }

  val isExperimentalModeEnabled: StateFlow<Boolean> by lazy {
    preferenceFlow({ it.isExperimentalModeEnabled }, false)
  }

  val isUninstallProtectionEnabled: StateFlow<Boolean> by lazy {
    preferenceFlow({ it.isUninstallProtectionEnabled }, false)
  }

  // Lock State
  val lockEndTime: StateFlow<Long> by lazy { preferenceFlow({ it.lockEndTime }, 0L) }

  val lockType: StateFlow<String> by lazy { preferenceFlow({ it.lockType }, "NONE") }

  val streakStartTime: StateFlow<Long> by lazy { preferenceFlow({ it.streakStartTime }, 0L) }

  val lastCelebratedMilestoneIndex: StateFlow<Int> by lazy {
    preferenceFlow({ it.lastCelebratedMilestoneIndex }, -1)
  }

  // Delay Lock Configuration
  val delayDuration: StateFlow<Long> by lazy {
    preferenceFlow({ it.delayDuration }, 30 * 60 * 1000L)
  }

  val delayUnlockRequestTime: StateFlow<Long> by lazy {
    preferenceFlow({ it.delayUnlockRequestTime }, 0L)
  }

  val randomTextLength: StateFlow<Int> by lazy { preferenceFlow({ it.randomTextLength }, 100) }

  // Custom Blocked Apps (Source of Truth: Room DB)
  val customBlockedApps: StateFlow<Set<String>> by lazy {
    database?.blockedAppDao()
            ?.getAllBlockedPackages()
            ?.map { it.toSet() }
            ?.stateIn(repositoryScope, SharingStarted.Eagerly, emptySet())
            ?: MutableStateFlow(emptySet())
  }

  // Web & Keyword Blocking (Source of Truth: Room DB)
  val blockedWebsites: StateFlow<Set<String>> by lazy {
    database?.webKeywordDao()
            ?.getItemsByType("WEBSITE")
            ?.map { items -> items.map { it.value }.toSet() }
            ?.stateIn(repositoryScope, SharingStarted.Eagerly, emptySet())
            ?: MutableStateFlow(emptySet())
  }

  val blockedKeywords: StateFlow<Set<String>> by lazy {
    database?.webKeywordDao()
            ?.getItemsByType("KEYWORD")
            ?.map { items -> items.map { it.value }.toSet() }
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

    // Handle crash/kill session cleanup - delete orphaned sessions
    // instead of closing them to prevent incorrect duration calculations
    repositoryScope.launch {
      val lastActive = database?.statsDao()?.getCurrentActiveSession()
      if (lastActive != null && !isBlockingEffectivelyActive()) {
        database?.statsDao()?.deleteOrphanedSessions()
      }
    }

    isInitialized = true
  }

  // --- Helper Logic ---

  fun isBlockingEffectivelyActive(): Boolean {
    // Efficient memory-only check using current StateFlow values
    val type = lockType.value
    val endTime = lockEndTime.value
    // Add a small grace period (2 seconds) to prevent flicker during state transition
    // when timer expires but "No Lock" state hasn't been committed to DB yet.
    val gracePeriodMs = 500L
    return when (type) {
      "NONE" -> endTime > 0
      "TIMER", "DELAY", "RANDOM_TEXT" -> {
        // Handle indefinite locks (Delay/Random Text) which use Long.MAX_VALUE
        if (endTime == Long.MAX_VALUE) true
        else endTime + gracePeriodMs > System.currentTimeMillis()
      }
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

  fun updateBatteryProtectionEnabled(enabled: Boolean) {
    repositoryScope.launch {
      database?.userPreferencesDao()?.updateBatteryProtectionEnabled(enabled)
    }
  }

  fun updateBatteryProtectionConfig(config: String) {
    repositoryScope.launch { database?.userPreferencesDao()?.updateBatteryProtectionConfig(config) }
  }

  fun updateExperimentalModeEnabled(enabled: Boolean) {
    repositoryScope.launch {
      database?.userPreferencesDao()?.updateExperimentalModeEnabled(enabled)
    }
  }

  fun updateUninstallProtectionState(enabled: Boolean) {
    repositoryScope.launch {
      database?.userPreferencesDao()?.updateUninstallProtectionEnabled(enabled)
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
      // DISCARD any existing open session (orphans) instead of saving them
      // This prevents "zombie" sessions from earlier crashes/backups from
      // counting as massive streaks.
      database?.statsDao()?.deleteOrphanedSessions()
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

  fun addWebKeyword(type: String, value: String) {
    repositoryScope.launch {
      database?.webKeywordDao()?.insertItem(WebKeywordItem(type = type, value = value))
    }
  }

  fun removeWebKeyword(type: String, value: String) {
    repositoryScope.launch { database?.webKeywordDao()?.deleteItem(type = type, value = value) }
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

  // --- Rule Config Methods ---

  fun getRuleConfig(ruleId: String): Flow<com.kavach.app.data.entities.RuleConfig?> {
    return database?.ruleConfigDao()?.getRuleConfig(ruleId) ?: kotlinx.coroutines.flow.flowOf(null)
  }

  suspend fun getRuleConfigSync(ruleId: String): com.kavach.app.data.entities.RuleConfig? {
    return database?.ruleConfigDao()?.getRuleConfigSync(ruleId)
  }

  fun updateRuleConfig(config: com.kavach.app.data.entities.RuleConfig) {
    repositoryScope.launch { database?.ruleConfigDao()?.insertOrUpdate(config) }
  }

  fun incrementRuleUsage(ruleId: String, minutes: Int = 1) {
    repositoryScope.launch {
      val config = getRuleConfigSync(ruleId) ?: return@launch
      val now = System.currentTimeMillis()

      val lastUsedCalendar =
              java.util.Calendar.getInstance().apply { timeInMillis = config.lastUsedDate }
      val currentCalendar = java.util.Calendar.getInstance().apply { timeInMillis = now }

      val isSameDay =
              lastUsedCalendar.get(java.util.Calendar.YEAR) ==
                      currentCalendar.get(java.util.Calendar.YEAR) &&
                      lastUsedCalendar.get(java.util.Calendar.DAY_OF_YEAR) ==
                              currentCalendar.get(java.util.Calendar.DAY_OF_YEAR)

      val newUsage = if (isSameDay) config.usedTimeMinutes + minutes else minutes
      // Reset block status if it's a new day
      val newBlockedStatus = if (isSameDay) config.isBlockedForToday else false

      val newConfig =
              config.copy(
                      usedTimeMinutes = newUsage,
                      lastUsedDate = now,
                      isBlockedForToday = newBlockedStatus
              )
      database?.ruleConfigDao()?.insertOrUpdate(newConfig)
    }
  }
}
