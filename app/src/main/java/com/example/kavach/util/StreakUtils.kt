package com.example.kavach.util

data class StreakState(
        val currentMilestoneLabel: String,
        val nextMilestoneLabel: String?,
        val nextMilestoneLabelFull: String?,
        val progress: Float, // Cumulative progress to next milestone (0f to 1f)
        val currentMilestoneIndex: Int,
        val elapsedSeconds: Long,
        val days: Long,
        val hours: Long,
        val minutes: Long,
        val seconds: Long,
        val timeRemainingLabel: String?
)

object StreakUtils {
  // Milestones in seconds
  private val MILESTONES =
          listOf(
                  60L, // 1 min
                  5 * 60L, // 5 min
                  10 * 60L, // 10 min
                  15 * 60L,
                  30 * 60L,
                  60 * 60L, // 1 hour
                  3 * 60 * 60L,
                  6 * 60 * 60L,
                  12 * 60 * 60L,
                  24 * 60 * 60L, // 1 day
                  3 * 24 * 60 * 60L, // 3 days
                  5 * 24 * 60 * 60L,
                  7 * 24 * 60 * 60L, // 1 week
                  10 * 24 * 60 * 60L,
                  14 * 24 * 60 * 60L, // 2 weeks
                  21 * 24 * 60 * 60L,
                  30 * 24 * 60 * 60L, // 1 month
                  60 * 24 * 60 * 60L, // 2 months
                  90 * 24 * 60 * 60L, // 3 months
                  180 * 24 * 60 * 60L, // 6 months
                  365 * 24 * 60 * 60L // 1 year
          )

  fun getStreakState(startTimeMillis: Long): StreakState {
    if (startTimeMillis == 0L) {
      return StreakState(
              currentMilestoneLabel = "No Shield",
              nextMilestoneLabel = formatDuration(MILESTONES[0]),
              nextMilestoneLabelFull = formatDurationFull(MILESTONES[0]),
              progress = 0f,
              currentMilestoneIndex = -1,
              elapsedSeconds = 0,
              days = 0,
              hours = 0,
              minutes = 0,
              seconds = 0,
              timeRemainingLabel = null
      )
    }

    val currentTimeMillis = System.currentTimeMillis()
    val elapsedSeconds = (currentTimeMillis - startTimeMillis) / 1000

    // Find next milestone
    val nextIndex = MILESTONES.indexOfFirst { it > elapsedSeconds }
    val nextMilestone = if (nextIndex != -1) MILESTONES[nextIndex] else null
    val currentMilestoneIndex = if (nextIndex == -1) MILESTONES.lastIndex else nextIndex - 1
    val currentMilestone = if (currentMilestoneIndex >= 0) MILESTONES[currentMilestoneIndex] else 0L

    // Progress Calculation: Cumulative (Elapsed / Next Target)
    // The user wants 5min/10min to be 50%.
    val progress =
            if (nextMilestone != null) {
              (elapsedSeconds.toFloat() / nextMilestone.toFloat()).coerceIn(0f, 1f)
            } else {
              1f // Legend status
            }

    // Breakdown for clock
    val days = elapsedSeconds / 86400
    val hours = (elapsedSeconds % 86400) / 3600
    val minutes = (elapsedSeconds % 3600) / 60
    val seconds = elapsedSeconds % 60

    // Time Remaining
    val timeRemainingLabel =
            nextMilestone?.let {
              val remaining = it - elapsedSeconds
              "${formatDurationHighRes(remaining)} REMAINING"
            }

    val currentLabel =
            if (currentMilestoneIndex == -1) "Just Started" else formatDuration(currentMilestone)
    val nextLabel = nextMilestone?.let { formatDuration(it) }
    val nextLabelFull = nextMilestone?.let { formatDurationFull(it) }

    return StreakState(
            currentMilestoneLabel = currentLabel,
            nextMilestoneLabel = nextLabel,
            nextMilestoneLabelFull = nextLabelFull,
            progress = progress,
            currentMilestoneIndex = currentMilestoneIndex,
            elapsedSeconds = elapsedSeconds,
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            timeRemainingLabel = timeRemainingLabel
    )
  }

  fun formatDuration(seconds: Long): String {
    return when {
      seconds < 60 -> "${seconds}s"
      seconds < 3600 -> "${seconds / 60}m"
      seconds < 86400 -> "${seconds / 3600}h"
      else -> "${seconds / 86400}d"
    }
  }

  fun formatDurationFull(seconds: Long): String {
    return when {
      seconds < 60 -> if (seconds == 1L) "1 Second" else "$seconds Seconds"
      seconds < 3600 -> {
        val mins = seconds / 60
        if (mins == 1L) "1 Minute" else "$mins Minutes"
      }
      seconds < 86400 -> {
        val hours = seconds / 3600
        if (hours == 1L) "1 Hour" else "$hours Hours"
      }
      else -> {
        val days = seconds / 86400
        if (days == 1L) "1 Day" else "$days Days"
      }
    }
  }

  fun formatDurationHighRes(seconds: Long): String {
    val d = seconds / 86400
    val h = (seconds % 86400) / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60

    val parts = mutableListOf<String>()
    if (d > 0) parts.add("${d}d")
    if (h > 0) parts.add("${h}h")
    if (m > 0) parts.add("${m}m")
    parts.add("${s}s")

    return parts.joinToString(" ")
  }

  fun formatOrdinal(number: Int): String {
    val suffix =
            when {
              number % 100 in 11..13 -> "th"
              number % 10 == 1 -> "st"
              number % 10 == 2 -> "nd"
              number % 10 == 3 -> "rd"
              else -> "th"
            }
    return "$number$suffix"
  }
}
