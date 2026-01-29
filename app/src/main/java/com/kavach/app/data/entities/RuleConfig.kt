package com.kavach.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rule_configs")
data class RuleConfig(
        @PrimaryKey val ruleId: String, // e.g. "shorts", "reels", "insta_search"
        val timeLimitMinutes: Int = 0, // 0 means no limit (or disabled access time)
        val selectedDays: String = "0000000", // S M T W T F S, 1=Selected
        val usedTimeMinutes: Int = 0,
        val lastUsedDate: Long = 0L, // To reset usedTimeMinutes
        val isBlockedForToday: Boolean = false
)
