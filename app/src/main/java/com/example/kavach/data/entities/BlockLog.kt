package com.example.kavach.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class BlockType {
  APP_LAUNCH,
  REEL,
  REBOOT_ATTEMPT,
  UNINSTALL_ATTEMPT,
  SETTINGS_ACCESS,
  INSTA_SEARCH,
  WEBSITE_BLOCK,
  KEYWORD_DETECTED
}

@Entity(tableName = "block_logs")
data class BlockLog(
        @PrimaryKey(autoGenerate = true) val id: Long = 0,
        val timestamp: Long = System.currentTimeMillis(),
        val blockType: BlockType,
        val packageName: String? = null // Null if generalized block (e.g. system settings)
)
