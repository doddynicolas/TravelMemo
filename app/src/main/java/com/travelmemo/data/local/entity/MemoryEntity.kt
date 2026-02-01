package com.travelmemo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val photoPath: String,
    val latitude: Double,
    val longitude: Double,
    val locationName: String?,
    val weather: String?,
    val temperature: Double?,
    val timestamp: Long,
    val description: String
)
