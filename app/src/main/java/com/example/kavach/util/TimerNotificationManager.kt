package com.example.kavach.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.kavach.MainActivity
import com.example.kavach.R
import com.example.kavach.service.NotificationActionReceiver

object TimerNotificationManager {
  private const val CHANNEL_ID = "timer_alerts"
  private const val CHANNEL_NAME = "Timer Alerts"
  private const val NOTIFICATION_ID = 1001

  const val ACTION_EXTEND = "com.example.kavach.ACTION_EXTEND"
  const val ACTION_DISMISS = "com.example.kavach.ACTION_DISMISS"
  const val EXTRA_SHOW_EXTEND_DIALOG = "show_extend_dialog"

  /** Creates notification channel for timer alerts (required for Android O+) */
  private fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel =
              NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH)
                      .apply {
                        description = "Notifications for timer warnings and alerts"
                        enableVibration(true)
                        enableLights(true)
                      }

      val notificationManager =
              context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      notificationManager.createNotificationChannel(channel)
    }
  }

  /** Shows a timer warning notification when 10% time remains */
  fun showTimerWarning(context: Context, remainingTimeMs: Long) {
    createNotificationChannel(context)

    // Format remaining time for display
    val minutes = (remainingTimeMs / 60000).toInt()
    val seconds = ((remainingTimeMs % 60000) / 1000).toInt()
    val timeText =
            when {
              minutes > 0 -> "$minutes min remaining"
              else -> "$seconds sec remaining"
            }

    // Create intent to open app
    val openAppIntent =
            Intent(context, MainActivity::class.java).apply {
              flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
    val openAppPendingIntent =
            PendingIntent.getActivity(
                    context,
                    0,
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

    // Create intent for Extend action
    val extendIntent =
            Intent(context, NotificationActionReceiver::class.java).apply { action = ACTION_EXTEND }
    val extendPendingIntent =
            PendingIntent.getBroadcast(
                    context,
                    1,
                    extendIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

    // Create intent for Dismiss action
    val dismissIntent =
            Intent(context, NotificationActionReceiver::class.java).apply {
              action = ACTION_DISMISS
            }
    val dismissPendingIntent =
            PendingIntent.getBroadcast(
                    context,
                    2,
                    dismissIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

    // Build notification
    val notification =
            NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_launcher_foreground) // Using default launcher icon
                    .setContentTitle("⏰ Timer Almost Finished")
                    .setContentText(timeText)
                    .setStyle(
                            NotificationCompat.BigTextStyle()
                                    .bigText(
                                            "Your protection timer is almost finished. Would you like to extend it?"
                                    )
                    )
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setAutoCancel(true)
                    .setContentIntent(openAppPendingIntent)
                    .addAction(R.drawable.ic_launcher_foreground, "Extend", extendPendingIntent)
                    .addAction(R.drawable.ic_launcher_foreground, "Dismiss", dismissPendingIntent)
                    .build()

    // Show notification
    val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    notificationManager.notify(NOTIFICATION_ID, notification)
  }

  /** Dismisses the timer warning notification */
  fun dismissTimerWarning(context: Context) {
    val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    notificationManager.cancel(NOTIFICATION_ID)
  }
}
