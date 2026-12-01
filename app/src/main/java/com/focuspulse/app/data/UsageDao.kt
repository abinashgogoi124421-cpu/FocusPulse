package com.focuspulse.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageDao {
    @Query("SELECT * FROM app_usage WHERE dayEpoch = :day ORDER BY totalForegroundMs DESC")
    fun observeForDay(day: Long): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage WHERE dayEpoch = :day ORDER BY totalForegroundMs DESC")
    suspend fun getForDay(day: Long): List<AppUsageEntity>

    @Query("SELECT * FROM app_usage WHERE dayEpoch = :day AND packageName = :pkg LIMIT 1")
    suspend fun find(day: Long, pkg: String): AppUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AppUsageEntity)

    @Query("DELETE FROM app_usage WHERE dayEpoch < :cutoff")
    suspend fun deleteOlderThan(cutoff: Long)
}
