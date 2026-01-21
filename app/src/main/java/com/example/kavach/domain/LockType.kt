package com.example.kavach.domain

import java.util.Calendar

/**
 * Sealed class representing different lock types for the Kavach blocker. Each type determines
 * how/when the blocker can be unlocked.
 */
sealed class LockType {
  /** No lock protection - user can turn off blocker anytime. */
  data object None : LockType()

  /**
   * Timer-based lock - blocker disabled automatically when timer ends.
   * @param endTimeMillis The timestamp when the lock expires
   * @param autoDisableOnUnlock If true, disable blocker completely when unlocked
   */
  data class Timer(val endTimeMillis: Long, val autoDisableOnUnlock: Boolean = true) : LockType()

  /**
   * Time range lock - active only during configured window on selected days.
   * @param startHour Start hour (0-23)
   * @param startMinute Start minute (0-59)
   * @param endHour End hour (0-23)
   * @param endMinute End minute (0-59)
   * @param activeDays Set of days when lock is active (1=Sunday, 7=Saturday)
   */
  data class TimeRange(
          val startHour: Int,
          val startMinute: Int,
          val endHour: Int,
          val endMinute: Int,
          val activeDays: Set<Int> // Calendar.SUNDAY(1) to Calendar.SATURDAY(7)
  ) : LockType() {

    /** Check if current time falls within the active time range. */
    fun isCurrentlyActive(): Boolean {
      val now = Calendar.getInstance()
      val currentDay = now.get(Calendar.DAY_OF_WEEK)

      // Check if today is an active day
      if (currentDay !in activeDays) return false

      val currentHour = now.get(Calendar.HOUR_OF_DAY)
      val currentMinute = now.get(Calendar.MINUTE)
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

  /**
   * Delay-based lock - always locked, but user can unlock after waiting period.
   * @param delayMillis The delay duration before unlock is allowed
   */
  data class Delay(val delayMillis: Long) : LockType()

  /**
   * Random text lock - user must type a random string correctly to unlock.
   * @param textLength Number of characters in the random text
   */
  data class RandomText(val textLength: Int = 100) : LockType()

  companion object {
    const val TYPE_NONE = "NONE"
    const val TYPE_TIMER = "TIMER"
    const val TYPE_TIME_RANGE = "TIME_RANGE"
    const val TYPE_DELAY = "DELAY"
    const val TYPE_RANDOM_TEXT = "RANDOM_TEXT"

    /** Get the type identifier string for a LockType instance. */
    fun getTypeString(lockType: LockType): String =
            when (lockType) {
              is None -> TYPE_NONE
              is Timer -> TYPE_TIMER
              is TimeRange -> TYPE_TIME_RANGE
              is Delay -> TYPE_DELAY
              is RandomText -> TYPE_RANDOM_TEXT
            }
  }
}
