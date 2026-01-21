package com.example.kavach.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object KavachPreferences {
  private const val PREFS_NAME = "kavach_prefs"
  private const val KEY_BLOCKING_ENABLED = "blocking_enabled"

  private fun getPrefs(context: Context): SharedPreferences {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  }

  fun isBlockingEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BLOCKING_ENABLED, true)
  }

  fun setBlockingEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_BLOCKING_ENABLED, enabled) }
  }

  private const val KEY_BLOCK_DEV_OPTIONS = "block_dev_options"

  fun isDeveloperOptionsBlockEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BLOCK_DEV_OPTIONS, false)
  }

  fun setDeveloperOptionsBlockEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_BLOCK_DEV_OPTIONS, enabled) }
  }

  private const val KEY_BLOCK_DELAY = "block_delay"

  fun getBlockDelay(context: Context): Long {
    return getPrefs(context).getLong(KEY_BLOCK_DELAY, 3000L)
  }

  fun setBlockDelay(context: Context, delayMs: Long) {
    getPrefs(context).edit(commit = true) { putLong(KEY_BLOCK_DELAY, delayMs) }
  }

  private const val KEY_LOCK_END_TIMESTAMP = "lock_end_timestamp"
  private const val KEY_STREAK_START_TIMESTAMP = "streak_start_timestamp"
  private const val KEY_NOTIFICATION_SHOWN = "notification_shown"

  fun getLockEndTime(context: Context): Long {
    return getPrefs(context).getLong(KEY_LOCK_END_TIMESTAMP, 0L)
  }

  fun setLockEndTime(context: Context, timestamp: Long) {
    getPrefs(context).edit(commit = true) {
      putLong(KEY_LOCK_END_TIMESTAMP, timestamp)
      // Reset notification flag for new lock session
      putBoolean(KEY_NOTIFICATION_SHOWN, false)
    }
  }

  fun getStreakStartTime(context: Context): Long {
    return getPrefs(context).getLong(KEY_STREAK_START_TIMESTAMP, 0L)
  }

  fun setStreakStartTime(context: Context, timestamp: Long) {
    getPrefs(context).edit(commit = true) { putLong(KEY_STREAK_START_TIMESTAMP, timestamp) }
  }

  fun isLocked(context: Context): Boolean {
    return System.currentTimeMillis() < getLockEndTime(context)
  }

  // App Specific Blocking Preferences
  private const val KEY_BLOCK_SHORTS = "block_shorts"
  private const val KEY_BLOCK_REELS = "block_reels"
  private const val KEY_BLOCK_INSTA_SEARCH = "block_insta_search"

  fun isShortsBlockEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BLOCK_SHORTS, false)
  }

  fun setShortsBlockEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_BLOCK_SHORTS, enabled) }
  }

  fun isReelsBlockEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BLOCK_REELS, false)
  }

  fun setReelsBlockEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_BLOCK_REELS, enabled) }
  }

  fun isInstaSearchBlockEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BLOCK_INSTA_SEARCH, false)
  }

  fun setInstaSearchBlockEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_BLOCK_INSTA_SEARCH, enabled) }
  }

  // Family Filter Preferences
  private const val KEY_FAMILY_FILTER_ENABLED = "family_filter_enabled"

  fun isFamilyFilterEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_FAMILY_FILTER_ENABLED, false)
  }

  fun setFamilyFilterEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_FAMILY_FILTER_ENABLED, enabled) }
  }

  // Force Charging Preferences (Previously Battery Optimization)
  private const val KEY_BATTERY_OPTIMIZATION_ENABLED = "battery_optimization_enabled"

  fun isBatteryOptimizationEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BATTERY_OPTIMIZATION_ENABLED, false)
  }

  fun setBatteryOptimizationEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_BATTERY_OPTIMIZATION_ENABLED, enabled) }
  }

  // Distracting Apps Blocking Preferences
  private const val KEY_BLOCK_DISTRACTING_APPS = "block_distracting_apps"

  fun isDistractingAppsBlockEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BLOCK_DISTRACTING_APPS, false)
  }

  fun setDistractingAppsBlockEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_BLOCK_DISTRACTING_APPS, enabled) }
  }
  // Custom Blocked Apps Preferences
  private const val KEY_CUSTOM_BLOCKED_APPS = "custom_blocked_apps"

  fun getCustomBlockedApps(context: Context): Set<String> {
    return getPrefs(context).getStringSet(KEY_CUSTOM_BLOCKED_APPS, emptySet()) ?: emptySet()
  }

  fun addCustomBlockedApp(context: Context, packageName: String) {
    val current = getCustomBlockedApps(context).toMutableSet()
    current.add(packageName)
    getPrefs(context).edit(commit = true) { putStringSet(KEY_CUSTOM_BLOCKED_APPS, current) }
  }

  fun removeCustomBlockedApp(context: Context, packageName: String) {
    val current = getCustomBlockedApps(context).toMutableSet()
    current.remove(packageName)
    getPrefs(context).edit(commit = true) { putStringSet(KEY_CUSTOM_BLOCKED_APPS, current) }
  }

  // Meditation History Preferences
  private const val KEY_MEDITATION_HISTORY = "meditation_history"

  data class MeditationSession(val startTime: Long, val durationMs: Long)

  fun getMeditationHistory(context: Context): List<MeditationSession> {
    val json = getPrefs(context).getString(KEY_MEDITATION_HISTORY, "[]") ?: "[]"
    return try {
      val sessions = mutableListOf<MeditationSession>()
      // Parse simple JSON array: [[startTime,duration],[startTime,duration],...]
      val content = json.trim().removePrefix("[").removeSuffix("]")
      if (content.isNotBlank()) {
        content.split("],[").forEach { pair ->
          val cleaned = pair.removePrefix("[").removeSuffix("]")
          val parts = cleaned.split(",")
          if (parts.size == 2) {
            sessions.add(MeditationSession(parts[0].toLong(), parts[1].toLong()))
          }
        }
      }
      sessions.sortedByDescending { it.startTime }
    } catch (e: Exception) {
      emptyList()
    }
  }

  fun addMeditationSession(context: Context, startTime: Long, durationMs: Long) {
    val current = getMeditationHistory(context).toMutableList()
    current.add(0, MeditationSession(startTime, durationMs))
    val json = current.joinToString(",", "[", "]") { "[${it.startTime},${it.durationMs}]" }
    getPrefs(context).edit(commit = true) { putString(KEY_MEDITATION_HISTORY, json) }
  }

  fun clearMeditationHistory(context: Context) {
    getPrefs(context).edit(commit = true) { putString(KEY_MEDITATION_HISTORY, "[]") }
  }

  // Timer Notification Tracking
  fun isTimerNotificationShown(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_NOTIFICATION_SHOWN, false)
  }

  fun setTimerNotificationShown(context: Context, shown: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_NOTIFICATION_SHOWN, shown) }
  }

  // Lock Type Preferences
  private const val KEY_LOCK_TYPE = "lock_type"
  private const val KEY_TIME_RANGE_START_HOUR = "time_range_start_hour"
  private const val KEY_TIME_RANGE_START_MINUTE = "time_range_start_minute"
  private const val KEY_TIME_RANGE_END_HOUR = "time_range_end_hour"
  private const val KEY_TIME_RANGE_END_MINUTE = "time_range_end_minute"
  private const val KEY_TIME_RANGE_ACTIVE_DAYS = "time_range_active_days"
  private const val KEY_DELAY_DURATION = "delay_duration"
  private const val KEY_DELAY_UNLOCK_REQUEST_TIME = "delay_unlock_request_time"
  private const val KEY_RANDOM_TEXT_LENGTH = "random_text_length"
  private const val KEY_TIMER_AUTO_DISABLE = "timer_auto_disable"

  fun getLockType(context: Context): String {
    return getPrefs(context).getString(KEY_LOCK_TYPE, "NONE") ?: "NONE"
  }

  fun setLockType(context: Context, type: String) {
    getPrefs(context).edit(commit = true) { putString(KEY_LOCK_TYPE, type) }
  }

  // Timer Lock Config
  fun getTimerAutoDisable(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_TIMER_AUTO_DISABLE, true)
  }

  fun setTimerAutoDisable(context: Context, autoDisable: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_TIMER_AUTO_DISABLE, autoDisable) }
  }

  // Time Range Lock Config
  fun getTimeRangeConfig(context: Context): TimeRangeConfig {
    val prefs = getPrefs(context)
    return TimeRangeConfig(
            startHour = prefs.getInt(KEY_TIME_RANGE_START_HOUR, 9),
            startMinute = prefs.getInt(KEY_TIME_RANGE_START_MINUTE, 0),
            endHour = prefs.getInt(KEY_TIME_RANGE_END_HOUR, 17),
            endMinute = prefs.getInt(KEY_TIME_RANGE_END_MINUTE, 0),
            activeDays =
                    prefs.getStringSet(KEY_TIME_RANGE_ACTIVE_DAYS, setOf("2", "3", "4", "5", "6"))
                            ?.mapNotNull { it.toIntOrNull() }
                            ?.toSet()
                            ?: setOf(2, 3, 4, 5, 6) // Mon-Fri
    )
  }

  fun setTimeRangeConfig(context: Context, config: TimeRangeConfig) {
    getPrefs(context).edit(commit = true) {
      putInt(KEY_TIME_RANGE_START_HOUR, config.startHour)
      putInt(KEY_TIME_RANGE_START_MINUTE, config.startMinute)
      putInt(KEY_TIME_RANGE_END_HOUR, config.endHour)
      putInt(KEY_TIME_RANGE_END_MINUTE, config.endMinute)
      putStringSet(KEY_TIME_RANGE_ACTIVE_DAYS, config.activeDays.map { it.toString() }.toSet())
    }
  }

  data class TimeRangeConfig(
          val startHour: Int,
          val startMinute: Int,
          val endHour: Int,
          val endMinute: Int,
          val activeDays: Set<Int>
  ) {
    fun isCurrentlyActive(): Boolean {
      val now = java.util.Calendar.getInstance()
      val currentDay = now.get(java.util.Calendar.DAY_OF_WEEK)

      // Check if today is an active day
      if (currentDay !in activeDays) return false

      val currentHour = now.get(java.util.Calendar.HOUR_OF_DAY)
      val currentMinute = now.get(java.util.Calendar.MINUTE)
      val currentTimeMinutes = currentHour * 60 + currentMinute
      val startTimeMinutes = startHour * 60 + startMinute
      val endTimeMinutes = endHour * 60 + endMinute

      // Handle overnight ranges (e.g., 22:00 to 06:00)
      return if (startTimeMinutes <= endTimeMinutes) {
        currentTimeMinutes in startTimeMinutes..endTimeMinutes
      } else {
        currentTimeMinutes >= startTimeMinutes || currentTimeMinutes <= endTimeMinutes
      }
    }
  }

  // Delay Lock Config
  fun getDelayDuration(context: Context): Long {
    return getPrefs(context).getLong(KEY_DELAY_DURATION, 30 * 60 * 1000L) // Default 30 min
  }

  fun setDelayDuration(context: Context, durationMs: Long) {
    getPrefs(context).edit(commit = true) { putLong(KEY_DELAY_DURATION, durationMs) }
  }

  fun getDelayUnlockRequestTime(context: Context): Long {
    return getPrefs(context).getLong(KEY_DELAY_UNLOCK_REQUEST_TIME, 0L)
  }

  fun setDelayUnlockRequestTime(context: Context, timestamp: Long) {
    getPrefs(context).edit(commit = true) { putLong(KEY_DELAY_UNLOCK_REQUEST_TIME, timestamp) }
  }

  fun isDelayUnlockReady(context: Context): Boolean {
    val requestTime = getDelayUnlockRequestTime(context)
    if (requestTime == 0L) return false
    val delayDuration = getDelayDuration(context)
    return System.currentTimeMillis() >= requestTime + delayDuration
  }

  fun getDelayRemainingTime(context: Context): Long {
    val requestTime = getDelayUnlockRequestTime(context)
    if (requestTime == 0L) return 0L
    val delayDuration = getDelayDuration(context)
    val remaining = (requestTime + delayDuration) - System.currentTimeMillis()
    return remaining.coerceAtLeast(0L)
  }

  // Random Text Lock Config
  fun getRandomTextLength(context: Context): Int {
    return getPrefs(context).getInt(KEY_RANDOM_TEXT_LENGTH, 100)
  }

  fun setRandomTextLength(context: Context, length: Int) {
    getPrefs(context).edit(commit = true) { putInt(KEY_RANDOM_TEXT_LENGTH, length) }
  }

  /** Check if the blocker is effectively active based on lock type and current state. */
  fun isBlockerEffectivelyActive(context: Context): Boolean {
    val lockType = getLockType(context)
    return when (lockType) {
      "NONE" -> getLockEndTime(context) > 0 // Uses lockEndTime > 0 as "enabled" flag
      "TIMER" -> isLocked(context)
      "TIME_RANGE" -> getTimeRangeConfig(context).isCurrentlyActive()
      "DELAY" -> getLockEndTime(context) > 0 // Always active when enabled
      "RANDOM_TEXT" -> getLockEndTime(context) > 0 // Always active when enabled
      else -> false
    }
  }

  /** Clear all lock-related settings (for unlock/reset). */
  fun clearLockState(context: Context) {
    getPrefs(context).edit(commit = true) {
      putLong(KEY_LOCK_END_TIMESTAMP, 0L)
      putLong(KEY_DELAY_UNLOCK_REQUEST_TIME, 0L)
      putString(KEY_LOCK_TYPE, "NONE")
    }
  }
}
