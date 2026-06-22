package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeocodingResponse(
    val results: List<GeocodingResult>?
)

@JsonClass(generateAdapter = true)
data class GeocodingResult(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val admin1: String? = null
)

@JsonClass(generateAdapter = true)
data class ForecastResponse(
    val latitude: Double,
    val longitude: Double,
    val timezone: String? = null,
    val current: CurrentForecast? = null
)

@JsonClass(generateAdapter = true)
data class CurrentForecast(
    val time: String,
    val temperature_2m: Double,
    val relative_humidity_2m: Double,
    val weather_code: Int,
    val wind_speed_10m: Double
)
