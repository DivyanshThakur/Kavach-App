package com.example.kavach.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.kavach.data.entities.BlockLog
import com.example.kavach.data.entities.FocusSession
import kotlinx.coroutines.flow.Flow

@Dao
interface StatsDao {
        // --- Block Logs ---
        @Insert suspend fun logBlockEvent(log: BlockLog)

        @Query("SELECT COUNT(*) FROM block_logs") fun getTotalBlocksCount(): Flow<Int>

        @Query("SELECT * FROM block_logs ORDER BY timestamp DESC LIMIT :limit")
        fun getRecentBlockLogs(limit: Int): Flow<List<BlockLog>>

        // --- Focus Sessions ---
        @Insert suspend fun insertFocusSession(session: FocusSession): Long

        @Query(
                "UPDATE focus_sessions SET endTime = :endTime, totalDuration = :endTime - startTime WHERE id = :sessionId"
        )
        suspend fun endFocusSession(sessionId: Long, endTime: Long)

        @Query("SELECT * FROM focus_sessions WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
        suspend fun getCurrentActiveSession(): FocusSession?

        @Query(
                "UPDATE focus_sessions SET endTime = :endTime, totalDuration = :endTime - startTime WHERE endTime IS NULL"
        )
        suspend fun endAllActiveSessions(endTime: Long)

        @Query("SELECT SUM(totalDuration) FROM focus_sessions")
        fun getTotalFocusDuration(): Flow<Long?>

        @Query(
                "SELECT MAX(totalDuration) FROM focus_sessions WHERE totalDuration > 0 AND totalDuration < 86400000"
        )
        fun getBestFocusDuration(): Flow<Long?>

        @Query("SELECT COUNT(*) FROM focus_sessions WHERE totalDuration > 0")
        fun getTotalSessionsCount(): Flow<Int>

        @Query("DELETE FROM focus_sessions WHERE endTime IS NULL")
        suspend fun deleteOrphanedSessions()
}
