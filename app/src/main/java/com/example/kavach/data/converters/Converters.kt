package com.example.kavach.data.converters

import androidx.room.TypeConverter
import com.example.kavach.data.entities.BlockType

class Converters {
  @TypeConverter
  fun fromBlockType(value: BlockType): String {
    return value.name
  }

  @TypeConverter
  fun toBlockType(value: String): BlockType {
    return try {
      BlockType.valueOf(value)
    } catch (e: IllegalArgumentException) {
      BlockType.APP_LAUNCH // Default fallback
    }
  }
}
