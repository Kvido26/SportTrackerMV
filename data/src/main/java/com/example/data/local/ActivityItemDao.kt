package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.core.model.ActivityItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityItemDao {
    @Query("SELECT * FROM activities ORDER BY id DESC")
    fun observeAll(): Flow<List<ActivityItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ActivityItem)

    @Query("DELETE FROM activities WHERE id = :id")
    suspend fun deleteById(id: String)
}
