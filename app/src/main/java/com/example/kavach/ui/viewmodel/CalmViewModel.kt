package com.example.kavach.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kavach.util.KavachPreferences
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

  var history by mutableStateOf(KavachPreferences.getMeditationHistory(application))
    private set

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
      KavachPreferences.addMeditationSession(getApplication(), meditationStartTime, elapsedTime)
      refreshHistory()
    }
  }

  // For when the session completes naturally
  fun completeMeditation() {
    stopTimer()
    KavachPreferences.addMeditationSession(getApplication(), meditationStartTime, elapsedTime)
    refreshHistory()
    isMeditating = false
    elapsedTime = 0L
  }

  fun refreshHistory() {
    history = KavachPreferences.getMeditationHistory(getApplication())
  }

  fun clearHistory() {
    KavachPreferences.clearMeditationHistory(getApplication())
    refreshHistory()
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

  // Expose a way to notify transient events like "Session too short" if needed,
  // but for now the UI can handle the check or we can add a SharedFlow/Channel for events.
  fun isSessionLongEnough(): Boolean {
    return elapsedTime > 60000
  }
}
