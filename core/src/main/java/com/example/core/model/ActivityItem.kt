package com.example.core.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "activities")
data class ActivityItem(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val activityName: String = "",
    val place: String = "",
    val duration: String = "",
    val savedRemote: Boolean = false,
    val createdAt: Long = 0
)
