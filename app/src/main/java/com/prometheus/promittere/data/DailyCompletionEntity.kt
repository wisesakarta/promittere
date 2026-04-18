package com.prometheus.promittere.data

import androidx.room.*

@Entity(tableName = "daily_completions")
data class DailyCompletionEntity(
    @PrimaryKey val date: String, // Format: YYYY-MM-DD
    val count: Int = 0
)

@Dao
interface DailyCompletionDao {
    @Query("SELECT * FROM daily_completions ORDER BY date ASC")
    fun getAllHistoryFlow(): kotlinx.coroutines.flow.Flow<List<DailyCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(completion: DailyCompletionEntity)

    @Query("SELECT * FROM daily_completions WHERE date = :date")
    suspend fun getByDate(date: String): DailyCompletionEntity?

    @Query("UPDATE daily_completions SET count = MAX(0, count + :delta) WHERE date = :date")
    suspend fun incrementCount(date: String, delta: Int)

    @Query("DELETE FROM daily_completions WHERE date = :date")
    suspend fun deleteByDate(date: String)
}
