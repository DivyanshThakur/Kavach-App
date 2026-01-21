package com.example.kavach.domain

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
    const val TYPE_DELAY = "DELAY"
    const val TYPE_RANDOM_TEXT = "RANDOM_TEXT"

    /** Get the type identifier string for a LockType instance. */
    fun getTypeString(lockType: LockType): String =
            when (lockType) {
              is None -> TYPE_NONE
              is Timer -> TYPE_TIMER
              is Delay -> TYPE_DELAY
              is RandomText -> TYPE_RANDOM_TEXT
            }
  }
}
