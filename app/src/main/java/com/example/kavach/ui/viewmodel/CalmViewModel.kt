package com.example.kavach.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kavach.util.KavachRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CalmViewModel(application: Application) : AndroidViewModel(application) {

  // Meditation state
  var isMeditating by mutableStateOf(false)
    private set

  var meditationStartTime by mutableLongStateOf(0L)
    private set

  var elapsedTime by mutableLongStateOf(0L)
    private set

  var targetDuration by mutableLongStateOf(10 * 60 * 1000L) // Default 10 min
    private set

  // History is now reactive
  val history = KavachRepository.meditationHistory

  // Timer job
  private var timerJob: Job? = null

  fun setDuration(duration: Long) {
    if (!isMeditating) {
      targetDuration = duration
    }
  }

  fun startMeditation() {
    meditationStartTime = System.currentTimeMillis()
    elapsedTime = 0L
    isMeditating = true
    startTimer()
  }

  fun stopMeditation() {
    stopTimer()
    isMeditating = false

    // Save session if > 1 minute
    if (elapsedTime > 60000) {
      KavachRepository.addMeditationSession(elapsedTime)
    }
  }

  // For when the session completes naturally
  fun completeMeditation() {
    stopTimer()
    KavachRepository.addMeditationSession(elapsedTime)
    isMeditating = false
    elapsedTime = 0L
  }

  fun clearHistory() {
    KavachRepository.clearMeditationHistory()
  }

  private fun startTimer() {
    timerJob?.cancel()
    timerJob =
            viewModelScope.launch {
              while (isMeditating) {
                elapsedTime = System.currentTimeMillis() - meditationStartTime
                delay(100) // Update frequency
              }
            }
  }

  private fun stopTimer() {
    timerJob?.cancel()
    timerJob = null
  }

  fun isSessionLongEnough(): Boolean {
    return elapsedTime > 60000
  }
}
