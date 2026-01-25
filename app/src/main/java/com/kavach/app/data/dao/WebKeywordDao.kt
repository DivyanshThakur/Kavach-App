package com.kavach.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kavach.app.data.entities.WebKeywordItem
import kotlinx.coroutines.flow.Flow

@Dao
interface WebKeywordDao {
  @Query("SELECT * FROM web_keyword_items") fun getAllItems(): Flow<List<WebKeywordItem>>

  @Query("SELECT * FROM web_keyword_items WHERE type = :type")
  fun getItemsByType(type: String): Flow<List<WebKeywordItem>>

  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertItem(item: WebKeywordItem)

  @Query("DELETE FROM web_keyword_items WHERE type = :type AND value = :value")
  suspend fun deleteItem(type: String, value: String)
}
