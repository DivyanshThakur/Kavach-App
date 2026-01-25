package com.example.kavach.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.kavach.data.converters.Converters
import com.example.kavach.data.dao.BlockedAppDao
import com.example.kavach.data.dao.MeditationDao
import com.example.kavach.data.dao.StatsDao
import com.example.kavach.data.dao.WebKeywordDao
import com.example.kavach.data.entities.BlockLog
import com.example.kavach.data.entities.BlockedApp
import com.example.kavach.data.entities.FocusSession
import com.example.kavach.data.entities.MeditationSession
import com.example.kavach.data.entities.UserPreferences
import com.example.kavach.data.entities.WebKeywordItem

@Database(
        entities =
                [
                        UserPreferences::class,
                        BlockedApp::class,
                        BlockLog::class,
                        FocusSession::class,
                        MeditationSession::class,
                        WebKeywordItem::class],
        version = 6, // Increment version
        exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
  abstract fun userPreferencesDao(): com.example.kavach.data.dao.UserPreferencesDao
  abstract fun blockedAppDao(): BlockedAppDao
  abstract fun statsDao(): StatsDao
  abstract fun meditationDao(): MeditationDao
  abstract fun webKeywordDao(): WebKeywordDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE
              ?: synchronized(this) {
                val instance =
                        Room.databaseBuilder(
                                        context.applicationContext,
                                        AppDatabase::class.java,
                                        "kavach_database"
                                )
                                .fallbackToDestructiveMigration() // For development simplicity as
                                // requested
                                .build()
                INSTANCE = instance
                instance
              }
    }
  }
}
