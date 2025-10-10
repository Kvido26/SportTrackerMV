package com.example.domain.repo

import com.example.core.model.ActivityItem
import kotlinx.coroutines.flow.Flow

interface LocalActivityRepository {
    fun observeActivityItems(): Flow<List<ActivityItem>>
    suspend fun upsert(activity: ActivityItem)
    suspend fun deleteById(id: String)
}
