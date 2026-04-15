package com.example.weatherapp.model

/**
 * Clase base Weather - Define atributos generales del clima.
 * Las clases hijas heredan estos atributos y pueden sobrescribir métodos (polimorfismo).
 */
open class Weather(
    open val cityName: String,
    open val temperature: Double,
    open val humidity: Int,
    open val description: String,
    open val icon: String
) {
    /**
     * Método polimórfico - será sobrescrito por subclases.
     * Retorna una representación formateada del clima.
     */
    open fun getWeatherSummary(): String {
        return "Ciudad: $cityName\nTemperatura: ${formatTemperature()}\nHumedad: $humidity%"
    }

    /**
     * Función para formatear la temperatura con un decimal.
     */
    fun formatTemperature(): String {
        return String.format("%.1f°C", temperature)
    }

    /**
     * Función para obtener la URL del ícono del clima desde OpenWeatherMap.
     */
    fun getIconUrl(): String {
        return "https://openweathermap.org/img/wn/${icon}@2x.png"
    }
}

/**
 * Clase hija CurrentWeather - Representa el clima actual.
 * Hereda de Weather y agrega propiedades específicas del clima en tiempo real.
 */
class CurrentWeather(
    override val cityName: String,
    override val temperature: Double,
    override val humidity: Int,
    override val description: String,
    override val icon: String,
    val feelsLike: Double,
    val windSpeed: Double,
    val pressure: Int,
    val weatherConditionId: Int
) : Weather(cityName, temperature, humidity, description, icon) {

    /**
     * Polimorfismo: sobrescribe getWeatherSummary() para incluir datos del clima actual.
     */
    override fun getWeatherSummary(): String {
        return buildString {
            appendLine("🌍 Ciudad: $cityName")
            appendLine("🌡️ Temperatura: ${formatTemperature()}")
            appendLine("🤔 Sensación térmica: ${String.format("%.1f°C", feelsLike)}")
            appendLine("💧 Humedad: $humidity%")
            appendLine("💨 Viento: ${String.format("%.1f m/s", windSpeed)}")
            appendLine("🔵 Presión: $pressure hPa")
            append("☁️ Condición: ${description.replaceFirstChar { it.uppercase() }}")
        }
    }

    /**
     * Determina el tipo de clima según el ID de condición de OpenWeatherMap.
     * Usa when (estructura condicional) para clasificar el clima.
     */
    fun getWeatherType(): WeatherType {
        return when (weatherConditionId) {
            in 200..299 -> WeatherType.THUNDERSTORM
            in 300..399 -> WeatherType.DRIZZLE
            in 500..599 -> WeatherType.RAIN
            in 600..699 -> WeatherType.SNOW
            in 700..799 -> WeatherType.ATMOSPHERE
            800 -> WeatherType.CLEAR
            in 801..899 -> WeatherType.CLOUDS
            else -> WeatherType.UNKNOWN
        }
    }
}

/**
 * Clase hija ForecastWeather - Representa un pronóstico extendido.
 * Hereda de Weather y agrega una lista de pronósticos por días.
 */
class ForecastWeather(
    override val cityName: String,
    override val temperature: Double,
    override val humidity: Int,
    override val description: String,
    override val icon: String,
    val forecastDate: String,
    val minTemperature: Double,
    val maxTemperature: Double
) : Weather(cityName, temperature, humidity, description, icon) {

    /**
     * Polimorfismo: sobrescribe getWeatherSummary() para mostrar datos del pronóstico.
     */
    override fun getWeatherSummary(): String {
        return buildString {
            appendLine("📅 Fecha: $forecastDate")
            appendLine("🌡️ Temperatura: ${formatTemperature()}")
            appendLine("⬇️ Mínima: ${String.format("%.1f°C", minTemperature)}")
            appendLine("⬆️ Máxima: ${String.format("%.1f°C", maxTemperature)}")
            appendLine("💧 Humedad: $humidity%")
            append("☁️ Condición: ${description.replaceFirstChar { it.uppercase() }}")
        }
    }
}

/**
 * Enum para clasificar los tipos de clima.
 */
enum class WeatherType {
    THUNDERSTORM, DRIZZLE, RAIN, SNOW, ATMOSPHERE, CLEAR, CLOUDS, UNKNOWN
}

/**
 * Data class para mapear la respuesta JSON de la API.
 * Representa el modelo de datos del clima.
 */
data class WeatherData(
    val cityName: String,
    val temperature: Double,
    val description: String,
    val humidity: Int,
    val icon: String,
    val feelsLike: Double,
    val windSpeed: Double,
    val pressure: Int,
    val weatherConditionId: Int
)
