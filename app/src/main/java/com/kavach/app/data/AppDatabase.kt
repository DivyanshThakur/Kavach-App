package com.kavach.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.kavach.app.data.converters.Converters
import com.kavach.app.data.dao.BlockedAppDao
import com.kavach.app.data.dao.StatsDao
import com.kavach.app.data.dao.WebKeywordDao
import com.kavach.app.data.entities.BlockLog
import com.kavach.app.data.entities.BlockedApp
import com.kavach.app.data.entities.FocusSession
import com.kavach.app.data.entities.UserPreferences
import com.kavach.app.data.entities.WebKeywordItem

@Database(
        entities =
                [
                        UserPreferences::class,
                        BlockedApp::class,
                        BlockLog::class,
                        FocusSession::class,
                        WebKeywordItem::class,
                        com.kavach.app.data.entities.RuleConfig::class],
        version = 8, // Increment version
        exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
  abstract fun userPreferencesDao(): com.kavach.app.data.dao.UserPreferencesDao
  abstract fun blockedAppDao(): BlockedAppDao
  abstract fun statsDao(): StatsDao
  abstract fun webKeywordDao(): WebKeywordDao
  abstract fun ruleConfigDao(): com.kavach.app.data.dao.RuleConfigDao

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
