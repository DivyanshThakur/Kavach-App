package com.example.kavach.admin

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class KavachDeviceAdminReceiver : DeviceAdminReceiver() {

  override fun onEnabled(context: Context, intent: Intent) {
    super.onEnabled(context, intent)
    Toast.makeText(context, "Kavach Device Admin enabled", Toast.LENGTH_SHORT).show()
  }

  override fun onDisabled(context: Context, intent: Intent) {
    super.onDisabled(context, intent)
    Toast.makeText(context, "Kavach Device Admin disabled", Toast.LENGTH_SHORT).show()
  }

  override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
    return "Disabling Kavach admin will remove protection. Are you sure?"
  }
}
