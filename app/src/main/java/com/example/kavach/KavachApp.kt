package com.example.kavach

import android.app.Application
import com.example.kavach.util.KavachRepository

class KavachApp : Application() {
  override fun onCreate() {
    super.onCreate()
    KavachRepository.initialize(this)
  }
}
