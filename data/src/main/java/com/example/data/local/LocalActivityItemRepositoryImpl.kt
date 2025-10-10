package com.example.data.local

import com.example.core.model.ActivityItem
import com.example.domain.repo.LocalActivityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LocalActivityItemRepositoryImpl @Inject constructor(
    private val activityDao: ActivityItemDao
) : LocalActivityRepository {
    override fun observeActivityItems(): Flow<List<ActivityItem>> = activityDao.observeAll()

    override suspend fun upsert(activity: ActivityItem) = activityDao.upsert(activity)

    override suspend fun deleteById(id: String) = activityDao.deleteById(id)
}
