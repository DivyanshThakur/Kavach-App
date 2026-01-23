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
    getPrefs(context).edit { putBoolean(KEY_BLOCKING_ENABLED, enabled) }
  }

  private const val KEY_BLOCK_DEV_OPTIONS = "block_dev_options"

  fun isDeveloperOptionsBlockEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BLOCK_DEV_OPTIONS, false)
  }

  fun setDeveloperOptionsBlockEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit { putBoolean(KEY_BLOCK_DEV_OPTIONS, enabled) }
    KavachRepository.updateDeveloperOptionsBlockState(enabled)
  }

  private const val KEY_BLOCK_DELAY = "block_delay"

  fun getBlockDelay(context: Context): Long {
    return getPrefs(context).getLong(KEY_BLOCK_DELAY, 3000L)
  }

  fun setBlockDelay(context: Context, delayMs: Long) {
    getPrefs(context).edit { putLong(KEY_BLOCK_DELAY, delayMs) }
    KavachRepository.updateBlockDelay(delayMs)
  }

  private const val KEY_LOCK_END_TIMESTAMP = "lock_end_timestamp"
  private const val KEY_STREAK_START_TIMESTAMP = "streak_start_timestamp"

  fun getLockEndTime(context: Context): Long {
    return getPrefs(context).getLong(KEY_LOCK_END_TIMESTAMP, 0L)
  }

  fun setLockEndTime(context: Context, timestamp: Long) {
    getPrefs(context).edit { putLong(KEY_LOCK_END_TIMESTAMP, timestamp) }
    KavachRepository.updateLockState(timestamp, getLockType(context))
  }

  fun getStreakStartTime(context: Context): Long {
    return getPrefs(context).getLong(KEY_STREAK_START_TIMESTAMP, 0L)
  }

  fun setStreakStartTime(context: Context, timestamp: Long) {
    getPrefs(context).edit { putLong(KEY_STREAK_START_TIMESTAMP, timestamp) }
  }

  private const val KEY_LAST_CELEBRATED_MILESTONE_INDEX = "last_celebrated_milestone_index"

  fun getLastCelebratedMilestoneIndex(context: Context): Int {
    return getPrefs(context).getInt(KEY_LAST_CELEBRATED_MILESTONE_INDEX, -1)
  }

  fun setLastCelebratedMilestoneIndex(context: Context, index: Int) {
    getPrefs(context).edit { putInt(KEY_LAST_CELEBRATED_MILESTONE_INDEX, index) }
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
    getPrefs(context).edit { putBoolean(KEY_BLOCK_SHORTS, enabled) }
    KavachRepository.updateShortsBlockState(enabled)
  }

  fun isReelsBlockEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BLOCK_REELS, false)
  }

  fun setReelsBlockEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit { putBoolean(KEY_BLOCK_REELS, enabled) }
    KavachRepository.updateReelsBlockState(enabled)
  }

  fun isInstaSearchBlockEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BLOCK_INSTA_SEARCH, false)
  }

  fun setInstaSearchBlockEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit { putBoolean(KEY_BLOCK_INSTA_SEARCH, enabled) }
    KavachRepository.updateInstaSearchBlockState(enabled)
  }

  // Family Filter Preferences
  private const val KEY_FAMILY_FILTER_ENABLED = "family_filter_enabled"

  fun isFamilyFilterEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_FAMILY_FILTER_ENABLED, false)
  }

  fun setFamilyFilterEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit { putBoolean(KEY_FAMILY_FILTER_ENABLED, enabled) }
    KavachRepository.updateFamilyFilterState(enabled)
  }

  // Force Charging Preferences (Previously Battery Optimization)
  private const val KEY_BATTERY_OPTIMIZATION_ENABLED = "battery_optimization_enabled"

  fun isBatteryOptimizationEnabled(context: Context): Boolean {
    return getPrefs(context).getBoolean(KEY_BATTERY_OPTIMIZATION_ENABLED, false)
  }

  fun setBatteryOptimizationEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit { putBoolean(KEY_BATTERY_OPTIMIZATION_ENABLED, enabled) }
  }

  // Distracting Apps Blocking Preferences

  // Meditation History Preferences

  // Lock Type Preferences
  private const val KEY_LOCK_TYPE = "lock_type"

  private const val KEY_DELAY_DURATION = "delay_duration"
  private const val KEY_DELAY_UNLOCK_REQUEST_TIME = "delay_unlock_request_time"
  private const val KEY_RANDOM_TEXT_LENGTH = "random_text_length"

  fun getLockType(context: Context): String {
    return getPrefs(context).getString(KEY_LOCK_TYPE, "NONE") ?: "NONE"
  }

  fun setLockType(context: Context, type: String) {
    getPrefs(context).edit { putString(KEY_LOCK_TYPE, type) }
    KavachRepository.updateLockState(getLockEndTime(context), type)
  }

  // Delay Lock Config
  fun getDelayDuration(context: Context): Long {
    return getPrefs(context).getLong(KEY_DELAY_DURATION, 30 * 60 * 1000L) // Default 30 min
  }

  fun setDelayDuration(context: Context, durationMs: Long) {
    getPrefs(context).edit { putLong(KEY_DELAY_DURATION, durationMs) }
  }

  fun getDelayUnlockRequestTime(context: Context): Long {
    return getPrefs(context).getLong(KEY_DELAY_UNLOCK_REQUEST_TIME, 0L)
  }

  fun setDelayUnlockRequestTime(context: Context, timestamp: Long) {
    getPrefs(context).edit { putLong(KEY_DELAY_UNLOCK_REQUEST_TIME, timestamp) }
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
    getPrefs(context).edit { putInt(KEY_RANDOM_TEXT_LENGTH, length) }
  }

  /** Check if the blocker is effectively active based on lock type and current state. */
  fun isBlockerEffectivelyActive(context: Context): Boolean {
    val lockType = getLockType(context)
    return when (lockType) {
      "NONE" -> getLockEndTime(context) > 0 // Uses lockEndTime > 0 as "enabled" flag
      "TIMER" -> getLockEndTime(context) > 0 // Always active until cleared
      "DELAY" -> getLockEndTime(context) > 0 // Always active when enabled
      "RANDOM_TEXT" -> getLockEndTime(context) > 0 // Always active when enabled
      else -> false
    }
  }

  /** Clear all lock-related settings (for unlock/reset). */
  fun clearLockState(context: Context, forceDisable: Boolean = false) {
    if (forceDisable) {
      getPrefs(context).edit {
        putLong(KEY_LOCK_END_TIMESTAMP, 0L)
        putLong(KEY_DELAY_UNLOCK_REQUEST_TIME, 0L)
        putString(KEY_LOCK_TYPE, "NONE")
        putInt(KEY_LAST_CELEBRATED_MILESTONE_INDEX, -1)
        putLong(KEY_STREAK_START_TIMESTAMP, 0L)
      }
      KavachRepository.updateLockState(0L, "NONE")
    } else {
      // Switch to "No Lock" mode (Active but no timer/challenge)
      // Switch to "No Lock" mode (Active but no timer/challenge)
      getPrefs(context).edit {
        // Ensure we have a valid timestamp to keep "NONE" mode active check passing (> 0)
        // We preserve the existing timestamp or set a new one if 0.
        val currentEnd = getLockEndTime(context)
        val newEnd = if (currentEnd == 0L) System.currentTimeMillis() else currentEnd

        if (currentEnd == 0L) {
          putLong(KEY_LOCK_END_TIMESTAMP, newEnd)
        }
        putLong(KEY_DELAY_UNLOCK_REQUEST_TIME, 0L)
        putString(KEY_LOCK_TYPE, "NONE")
      }
      // Since it's inside valid timestamp logic, we need to read it back or reuse local var
      // To be safe, we push the logic:
      val currentEnd = getLockEndTime(context)
      val effectiveEnd = if (currentEnd == 0L) System.currentTimeMillis() else currentEnd
      KavachRepository.updateLockState(effectiveEnd, "NONE")
    }
  }
}
