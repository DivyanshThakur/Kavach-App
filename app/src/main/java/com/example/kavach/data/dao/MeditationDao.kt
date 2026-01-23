package com.example.kavach.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.kavach.data.entities.MeditationSession
import kotlinx.coroutines.flow.Flow

@Dao
interface MeditationDao {
  @Query("SELECT * FROM meditation_sessions ORDER BY startTime DESC")
  fun getAllSessions(): Flow<List<MeditationSession>>

  @Insert suspend fun insertSession(session: MeditationSession)

  @Query("DELETE FROM meditation_sessions") suspend fun clear()
}
