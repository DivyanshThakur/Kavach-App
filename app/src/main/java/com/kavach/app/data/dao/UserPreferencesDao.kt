package com.kavach.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kavach.app.data.entities.UserPreferences
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPreferencesDao {
  @Query("SELECT * FROM user_preferences WHERE id = 1")
  fun getUserPreferences(): Flow<UserPreferences?>

  @Query("SELECT * FROM user_preferences WHERE id = 1")
  suspend fun getUserPreferencesSync(): UserPreferences?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdate(preferences: UserPreferences)

  // Individual field updates for efficiency/convenience

  @Query("UPDATE user_preferences SET isBlockingEnabled = :enabled WHERE id = 1")
  suspend fun updateBlockingEnabled(enabled: Boolean)

  @Query("UPDATE user_preferences SET isDeveloperOptionsBlockEnabled = :enabled WHERE id = 1")
  suspend fun updateDeveloperOptionsBlockEnabled(enabled: Boolean)

  @Query("UPDATE user_preferences SET lockEndTime = :timestamp, lockType = :type WHERE id = 1")
  suspend fun updateLockState(timestamp: Long, type: String)

  @Query("UPDATE user_preferences SET streakStartTime = :timestamp WHERE id = 1")
  suspend fun updateStreakStartTime(timestamp: Long)

  @Query("UPDATE user_preferences SET lastCelebratedMilestoneIndex = :index WHERE id = 1")
  suspend fun updateLastCelebratedMilestoneIndex(index: Int)

  @Query("UPDATE user_preferences SET isShortsBlockEnabled = :enabled WHERE id = 1")
  suspend fun updateShortsBlockEnabled(enabled: Boolean)

  @Query("UPDATE user_preferences SET isReelsBlockEnabled = :enabled WHERE id = 1")
  suspend fun updateReelsBlockEnabled(enabled: Boolean)

  @Query("UPDATE user_preferences SET isInstaSearchBlockEnabled = :enabled WHERE id = 1")
  suspend fun updateInstaSearchBlockEnabled(enabled: Boolean)

  @Query("UPDATE user_preferences SET isWhatsappChannelBlockEnabled = :enabled WHERE id = 1")
  suspend fun updateWhatsappChannelBlockEnabled(enabled: Boolean)

  @Query("UPDATE user_preferences SET batteryProtectionEnabled = :enabled WHERE id = 1")
  suspend fun updateBatteryProtectionEnabled(enabled: Boolean)

  @Query("UPDATE user_preferences SET batteryProtectionConfig = :config WHERE id = 1")
  suspend fun updateBatteryProtectionConfig(config: String)

  @Query("UPDATE user_preferences SET isExperimentalModeEnabled = :enabled WHERE id = 1")
  suspend fun updateExperimentalModeEnabled(enabled: Boolean)

  @Query("UPDATE user_preferences SET isUninstallProtectionEnabled = :enabled WHERE id = 1")
  suspend fun updateUninstallProtectionEnabled(enabled: Boolean)

  @Query("UPDATE user_preferences SET delayDuration = :duration WHERE id = 1")
  suspend fun updateDelayDuration(duration: Long)

  @Query("UPDATE user_preferences SET delayUnlockRequestTime = :timestamp WHERE id = 1")
  suspend fun updateDelayUnlockRequestTime(timestamp: Long)

  @Query("UPDATE user_preferences SET randomTextLength = :length WHERE id = 1")
  suspend fun updateRandomTextLength(length: Int)
}
