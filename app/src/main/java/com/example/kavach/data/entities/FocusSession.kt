package com.example.kavach.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSession(
        @PrimaryKey(autoGenerate = true) val id: Long = 0,
        val startTime: Long = System.currentTimeMillis(),
        val endTime: Long? = null, // Null indicates currently active
        val totalDuration: Long = 0L // Calculated when session ends
)
