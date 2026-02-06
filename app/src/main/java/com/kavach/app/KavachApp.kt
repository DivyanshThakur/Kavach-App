package com.kavach.app

import android.app.Application
import com.kavach.app.data.repository.KavachRepository

class KavachApp : Application() {
  override fun onCreate() {
    super.onCreate()
    KavachRepository.initialize(this)
  }
}
