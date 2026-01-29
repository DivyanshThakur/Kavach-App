package com.kavach.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kavach.app.data.entities.RuleConfig
import kotlinx.coroutines.flow.Flow

@Dao
interface RuleConfigDao {
  @Query("SELECT * FROM rule_configs WHERE ruleId = :ruleId")
  fun getRuleConfig(ruleId: String): Flow<RuleConfig?>

  @Query("SELECT * FROM rule_configs WHERE ruleId = :ruleId")
  suspend fun getRuleConfigSync(ruleId: String): RuleConfig?

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertOrUpdate(config: RuleConfig)

  @Query(
          "UPDATE rule_configs SET usedTimeMinutes = :minutes, lastUsedDate = :date WHERE ruleId = :ruleId"
  )
  suspend fun updateUsage(ruleId: String, minutes: Int, date: Long)

  @Query("UPDATE rule_configs SET isBlockedForToday = :blocked WHERE ruleId = :ruleId")
  suspend fun updateBlockedForToday(ruleId: String, blocked: Boolean)
}
