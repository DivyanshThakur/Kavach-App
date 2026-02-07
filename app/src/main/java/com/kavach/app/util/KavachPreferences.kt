package com.kavach.app.util

import android.content.Context
import com.kavach.app.data.repository.KavachRepository

/**
 * Legacy Preferences manager. Now acts as a Facade to KavachRepository (Room DB). Kept to avoid
 * changing every single UI call site immediately, but implementation is now "Pro" (Room).
 */
object KavachPreferences {

  // --- Blocking State ---
  fun isBlockingEnabled(context: Context): Boolean {
    return KavachRepository.isBlockingActive.value
  }

  fun setBlockingEnabled(context: Context, enabled: Boolean) {
    KavachRepository.updateBlockingActive(enabled)
  }

  // --- Developer Options ---
  fun isDeveloperOptionsBlockEnabled(context: Context): Boolean {
    return KavachRepository.isDeveloperOptionsBlockEnabled.value
  }

  fun setDeveloperOptionsBlockEnabled(context: Context, enabled: Boolean) {
    KavachRepository.updateDeveloperOptionsBlockState(enabled)
  }

  // --- Lock State ---
  fun getLockEndTime(context: Context): Long {
    return KavachRepository.lockEndTime.value
  }

  fun setLockEndTime(context: Context, timestamp: Long) {
    KavachRepository.updateLockState(timestamp, getLockType(context))
  }

  fun getStreakStartTime(context: Context): Long {
    return KavachRepository.streakStartTime.value
  }

  fun setStreakStartTime(context: Context, timestamp: Long) {
    KavachRepository.updateStreakStartTime(timestamp)
  }

  fun getLastCelebratedMilestoneIndex(context: Context): Int {
    return KavachRepository.lastCelebratedMilestoneIndex.value
  }

  fun setLastCelebratedMilestoneIndex(context: Context, index: Int) {
    KavachRepository.updateLastCelebratedMilestoneIndex(index)
  }

  fun isLocked(context: Context): Boolean {
    return System.currentTimeMillis() < getLockEndTime(context)
  }

  // --- App Specific Blocking ---
  fun isShortsBlockEnabled(context: Context): Boolean {
    return KavachRepository.isShortsBlockEnabled.value
  }

  fun setShortsBlockEnabled(context: Context, enabled: Boolean) {
    KavachRepository.updateShortsBlockState(enabled)
  }

  fun isReelsBlockEnabled(context: Context): Boolean {
    return KavachRepository.isReelsBlockEnabled.value
  }

  fun setReelsBlockEnabled(context: Context, enabled: Boolean) {
    KavachRepository.updateReelsBlockState(enabled)
  }

  fun isInstaSearchBlockEnabled(context: Context): Boolean {
    return KavachRepository.isInstaSearchBlockEnabled.value
  }

  fun setInstaSearchBlockEnabled(context: Context, enabled: Boolean) {
    KavachRepository.updateInstaSearchBlockState(enabled)
  }

  fun isWhatsappChannelBlockEnabled(context: Context): Boolean {
    return KavachRepository.isWhatsappChannelBlockEnabled.value
  }

  fun setWhatsappChannelBlockEnabled(context: Context, enabled: Boolean) {
    KavachRepository.updateWhatsappChannelBlockState(enabled)
  }

  // --- Battery Protection ---
  fun isBatteryProtectionEnabled(context: Context): Boolean {
    return KavachRepository.isBatteryProtectionEnabled.value
  }

  fun setBatteryProtectionEnabled(context: Context, enabled: Boolean) {
    KavachRepository.updateBatteryProtectionEnabled(enabled)
  }

  fun getBatteryProtectionConfig(context: Context): String {
    return KavachRepository.batteryProtectionConfig.value
  }

  fun setBatteryProtectionConfig(context: Context, config: String) {
    KavachRepository.updateBatteryProtectionConfig(config)
  }

  // --- Uninstall Protection ---
  fun isUninstallProtectionEnabled(context: Context): Boolean {
    return KavachRepository.isUninstallProtectionEnabled.value
  }

  fun setUninstallProtectionEnabled(context: Context, enabled: Boolean) {
    KavachRepository.updateUninstallProtectionState(enabled)
  }

  // --- Lock Type ---
  fun getLockType(context: Context): String {
    return KavachRepository.lockType.value
  }

  fun setLockType(context: Context, type: String) {
    KavachRepository.updateLockState(getLockEndTime(context), type)
  }

  fun setLockConfiguration(context: Context, type: String, endTime: Long) {
    KavachRepository.updateLockState(endTime, type)
  }

  // --- Delay Lock Config ---
  fun getDelayDuration(context: Context): Long {
    return KavachRepository.delayDuration.value
  }

  fun setDelayDuration(context: Context, durationMs: Long) {
    KavachRepository.updateDelayDuration(durationMs)
  }

  fun getDelayUnlockRequestTime(context: Context): Long {
    return KavachRepository.delayUnlockRequestTime.value
  }

  fun setDelayUnlockRequestTime(context: Context, timestamp: Long) {
    KavachRepository.updateDelayUnlockRequestTime(timestamp)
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

  // --- Random Text Lock Config ---
  fun getRandomTextLength(context: Context): Int {
    return KavachRepository.randomTextLength.value
  }

  fun setRandomTextLength(context: Context, length: Int) {
    KavachRepository.updateRandomTextLength(length)
  }

  // --- Helper Methods ---
  fun isBlockerEffectivelyActive(context: Context): Boolean {
    return KavachRepository.isBlockingEffectivelyActive()
  }

  fun clearLockState(context: Context, forceDisable: Boolean = false) {
    if (forceDisable) {
      KavachRepository.updateLockState(0, "NONE")
      KavachRepository.updateDelayUnlockRequestTime(0)
      KavachRepository.updateLastCelebratedMilestoneIndex(-1)
      KavachRepository.updateStreakStartTime(0)
    } else {
      // Switch to "No Lock" mode (Active but no timer/challenge)
      val currentEnd = getLockEndTime(context)
      val newEnd = if (currentEnd == 0L) System.currentTimeMillis() else currentEnd

      // Should probably check logic here again. Original logic:
      // if currentEnd was 0, it set it to NOW.

      if (currentEnd == 0L) {
        KavachRepository.updateLockState(newEnd, "NONE")
      } else {
        KavachRepository.updateLockState(currentEnd, "NONE")
      }
      KavachRepository.updateDelayUnlockRequestTime(0)
    }
  }

  // --- UI Helpers (SharedPreferences Direct) ---
  private const val PREFS_NAME = "kavach_ui_prefs"
  private const val KEY_TIMER_HELPER_SHOWN_COUNT = "timer_helper_shown_count"

  fun getTimerHelperShownCount(context: Context): Int {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getInt(KEY_TIMER_HELPER_SHOWN_COUNT, 0)
  }

  fun incrementTimerHelperShownCount(context: Context) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val current = prefs.getInt(KEY_TIMER_HELPER_SHOWN_COUNT, 0)
    prefs.edit().putInt(KEY_TIMER_HELPER_SHOWN_COUNT, current + 1).apply()
  }

  private const val KEY_HAS_SEEN_BATTERY_DIALOG = "has_seen_battery_dialog"

  fun getHasSeenBatteryDialog(context: Context): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getBoolean(KEY_HAS_SEEN_BATTERY_DIALOG, false)
  }

  fun setHasSeenBatteryDialog(context: Context, hasSeen: Boolean) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putBoolean(KEY_HAS_SEEN_BATTERY_DIALOG, hasSeen).apply()
  }

  private const val KEY_HAS_SEEN_ACCESSIBILITY_DIALOG = "has_seen_accessibility_dialog"

  fun getHasSeenAccessibilityDialog(context: Context): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getBoolean(KEY_HAS_SEEN_ACCESSIBILITY_DIALOG, false)
  }

  fun setHasSeenAccessibilityDialog(context: Context, hasSeen: Boolean) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putBoolean(KEY_HAS_SEEN_ACCESSIBILITY_DIALOG, hasSeen).apply()
  }

  private const val KEY_HAS_COMPLETED_ONBOARDING = "has_completed_onboarding"

  fun hasCompletedOnboarding(context: Context): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getBoolean(KEY_HAS_COMPLETED_ONBOARDING, false)
  }

  fun setOnboardingCompleted(context: Context) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putBoolean(KEY_HAS_COMPLETED_ONBOARDING, true).apply()
  }
}
