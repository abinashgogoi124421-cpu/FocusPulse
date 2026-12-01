package com.focuspulse.app.data

import kotlinx.coroutines.flow.Flow

class UsageRepository(private val dao: UsageDao) {
    fun observeDay(day: Long): Flow<List<AppUsageEntity>> = dao.observeForDay(day)
    suspend fun dayList(day: Long): List<AppUsageEntity> = dao.getForDay(day)
    suspend fun upsert(entity: AppUsageEntity) = dao.upsert(entity)
    suspend fun cleanup(cutoffDay: Long) = dao.deleteOlderThan(cutoffDay)
}
