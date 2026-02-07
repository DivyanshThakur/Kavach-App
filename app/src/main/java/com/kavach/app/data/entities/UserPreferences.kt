package com.kavach.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_preferences")
data class UserPreferences(
        @PrimaryKey val id: Int = 1, // Singleton row
        val isBlockingEnabled: Boolean = false,
        val isDeveloperOptionsBlockEnabled: Boolean = false,

        // Lock State
        val lockEndTime: Long = 0L,
        val streakStartTime: Long = 0L,
        val lastCelebratedMilestoneIndex: Int = -1,
        val lockType: String = "NONE", // NONE, TIMER, DELAY, RANDOM_TEXT

        // App Specific Blocking
        val isShortsBlockEnabled: Boolean = false,
        val isReelsBlockEnabled: Boolean = false,
        val isInstaSearchBlockEnabled: Boolean = false,
        val isWhatsappChannelBlockEnabled: Boolean = false,

        // Battery Optimization
        val batteryProtectionEnabled: Boolean = false,
        val batteryProtectionConfig: String = "20:NONE|15:NONE|10:NOTIFY|5:WARN",
        val isExperimentalModeEnabled: Boolean = false,

        // Uninstall Protection
        val isUninstallProtectionEnabled: Boolean = false,

        // Delay Lock Config
        val delayDuration: Long = 30 * 60 * 1000L, // 30 min default
        val delayUnlockRequestTime: Long = 0L,

        // Random Text Lock Config
        val randomTextLength: Int = 100
)
