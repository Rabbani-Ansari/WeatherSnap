package com.weathersnap.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("current") val current: CurrentWeatherDto
)

data class CurrentWeatherDto(
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("weathercode") val weatherCode: Int,
    @SerializedName("relativehumidity_2m") val humidity: Int,
    @SerializedName("windspeed_10m") val windSpeed: Double,
    @SerializedName("surface_pressure") val pressure: Double
)
