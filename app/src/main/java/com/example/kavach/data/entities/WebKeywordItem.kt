package com.example.kavach.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "web_keyword_items")
data class WebKeywordItem(
        @PrimaryKey(autoGenerate = true) val id: Int = 0,
        val type: String, // "WEBSITE" or "KEYWORD"
        val value: String
)
