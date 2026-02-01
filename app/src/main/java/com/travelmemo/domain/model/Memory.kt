package com.travelmemo.domain.model

data class Memory(
    val id: Long = 0,
    val photoPath: String,
    val latitude: Double,
    val longitude: Double,
    val locationName: String?,
    val weather: String?,
    val temperature: Double?,
    val timestamp: Long = System.currentTimeMillis(),
    val description: String = ""
)
