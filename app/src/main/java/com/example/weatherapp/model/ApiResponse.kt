package com.example.weatherapp.model

import com.google.gson.annotations.SerializedName

/**
 * Clases de respuesta JSON de OpenWeatherMap API.
 * Estas clases mapean directamente la estructura del JSON retornado.
 */

data class WeatherApiResponse(
    @SerializedName("name") val cityName: String,
    @SerializedName("main") val main: MainData,
    @SerializedName("weather") val weather: List<WeatherCondition>,
    @SerializedName("wind") val wind: WindData,
    @SerializedName("sys") val sys: SysData,
    @SerializedName("cod") val cod: Int
)

data class MainData(
    @SerializedName("temp") val temp: Double,
    @SerializedName("feels_like") val feelsLike: Double,
    @SerializedName("temp_min") val tempMin: Double,
    @SerializedName("temp_max") val tempMax: Double,
    @SerializedName("pressure") val pressure: Int,
    @SerializedName("humidity") val humidity: Int
)

data class WeatherCondition(
    @SerializedName("id") val id: Int,
    @SerializedName("main") val main: String,
    @SerializedName("description") val description: String,
    @SerializedName("icon") val icon: String
)

data class WindData(
    @SerializedName("speed") val speed: Double
)

data class SysData(
    @SerializedName("country") val country: String
)
