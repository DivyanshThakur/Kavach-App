package com.example.kavach.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_apps")
data class BlockedApp(
        @PrimaryKey val packageName: String,
        val addedTimestamp: Long = System.currentTimeMillis(),
        val isActive: Boolean = true // Allows soft-disabling generic blocks if needed
)
