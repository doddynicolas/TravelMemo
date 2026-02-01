package com.travelmemo.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WeatherDto(
    val weather: List<WeatherDescription>,
    val main: MainInfo,
    val name: String
)

data class WeatherDescription(
    val main: String,
    val description: String,
    val icon: String
)

data class MainInfo(
    val temp: Double,
    @SerializedName("feels_like")
    val feelsLike: Double,
    val humidity: Int
)
