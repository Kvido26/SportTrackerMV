package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.core.model.ActivityItem

@Database(entities = [ActivityItem::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun activityItemDao(): ActivityItemDao
}