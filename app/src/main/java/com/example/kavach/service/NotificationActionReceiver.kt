package com.example.kavach.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.kavach.MainActivity
import com.example.kavach.util.TimerNotificationManager

class NotificationActionReceiver : BroadcastReceiver() {
  companion object {
    private const val TAG = "NotificationAction"
  }

  override fun onReceive(context: Context, intent: Intent) {
    when (intent.action) {
      TimerNotificationManager.ACTION_EXTEND -> {
        Log.d(TAG, "Extend action triggered")

        // Dismiss the notification
        TimerNotificationManager.dismissTimerWarning(context)

        // Launch MainActivity with flag to show extend dialog
        val openAppIntent =
                Intent(context, MainActivity::class.java).apply {
                  flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                  putExtra(TimerNotificationManager.EXTRA_SHOW_EXTEND_DIALOG, true)
                }
        context.startActivity(openAppIntent)
      }
      TimerNotificationManager.ACTION_DISMISS -> {
        Log.d(TAG, "Dismiss action triggered")

        // Just dismiss the notification
        TimerNotificationManager.dismissTimerWarning(context)
      }
    }
  }
}
