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
}
