package com.example.kavach.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meditation_sessions")
data class MeditationSession(
        @PrimaryKey(autoGenerate = true) val id: Long = 0,
        val startTime: Long,
        val durationSeconds: Long
)
