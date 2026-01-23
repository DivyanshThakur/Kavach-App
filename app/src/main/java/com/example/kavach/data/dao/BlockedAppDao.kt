package com.example.kavach.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.kavach.data.entities.BlockedApp
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedAppDao {
  @Query("SELECT * FROM blocked_apps ORDER BY addedTimestamp DESC")
  fun getAllBlockedApps(): Flow<List<BlockedApp>>

  @Query("SELECT packageName FROM blocked_apps") fun getAllBlockedPackages(): Flow<List<String>>

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertBlockedApp(app: BlockedApp)

  @Query("DELETE FROM blocked_apps WHERE packageName = :packageName")
  suspend fun deleteBlockedApp(packageName: String)

  @Query("SELECT EXISTS(SELECT 1 FROM blocked_apps WHERE packageName = :packageName)")
  suspend fun isAppBlocked(packageName: String): Boolean
}
