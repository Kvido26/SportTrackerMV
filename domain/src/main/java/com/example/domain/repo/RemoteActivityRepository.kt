package com.example.domain.repo

import com.example.core.model.ActivityItem
import kotlinx.coroutines.flow.Flow

interface RemoteActivityRepository {
    fun observeActivityItems(): Flow<List<ActivityItem>>
    suspend fun put(activity: ActivityItem)
    suspend fun deleteById(id: String)
}
