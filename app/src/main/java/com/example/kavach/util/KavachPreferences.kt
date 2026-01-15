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
    return getPrefs(context).getBoolean(KEY_BLOCKING_ENABLED, false)
  }

  fun setBlockingEnabled(context: Context, enabled: Boolean) {
    getPrefs(context).edit(commit = true) { putBoolean(KEY_BLOCKING_ENABLED, enabled) }
  }
}
