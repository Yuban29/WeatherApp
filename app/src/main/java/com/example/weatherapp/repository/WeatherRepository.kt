package com.example.weatherapp.repository

import com.example.weatherapp.model.CurrentWeather
import com.example.weatherapp.model.WeatherData
import com.example.weatherapp.network.RetrofitClient

/**
 * Sealed class para manejar los estados del resultado de la API.
 * Permite un manejo claro de éxito, error y carga.
 */
sealed class WeatherResult {
    data class Success(val weather: CurrentWeather) : WeatherResult()
    data class Error(val message: String) : WeatherResult()
    object Loading : WeatherResult()
}

/**
 * WeatherRepository - Responsable de obtener datos de la API.
 * Separa la lógica de negocio de la UI (principio de separación de responsabilidades).
 */
class WeatherRepository {

    // Tu API Key de OpenWeatherMap - reemplaza con tu clave real
    private val API_KEY = "2ca9481d741f6da5a9b8be0c0f524956"

    /**
     * Función principal para solicitar el clima a la API.
     * Realiza la solicitud HTTP y procesa la respuesta.
     * @param cityName Nombre de la ciudad ingresada por el usuario.
     * @return WeatherResult con el estado del resultado.
     */
    suspend fun getWeatherByCity(cityName: String): WeatherResult {
        // Validación: ciclo while simulado - verifica que la ciudad no esté vacía
        var validCity = cityName.trim()
        var attempts = 0

        while (validCity.isEmpty() && attempts < 3) {
            attempts++
            validCity = cityName.trim()
        }

        if (validCity.isEmpty()) {
            return WeatherResult.Error("Por favor ingresa un nombre de ciudad válido.")
        }

        return try {
            // Función 1: Realiza la solicitud a la API
            val response = makeApiRequest(validCity)

            if (response != null) {
                // Función 2: Procesa los datos recibidos (convierte JSON a objetos)
                val weatherData = processWeatherData(response)
                val currentWeather = createCurrentWeather(weatherData)
                WeatherResult.Success(currentWeather)
            } else {
                WeatherResult.Error("No se encontró información para la ciudad: $cityName")
            }
        } catch (e: Exception) {
            when {
                e.message?.contains("Unable to resolve host") == true ->
                    WeatherResult.Error("Sin conexión a internet. Por favor verifica tu red.")
                e.message?.contains("timeout") == true ->
                    WeatherResult.Error("Tiempo de espera agotado. Intenta de nuevo.")
                else ->
                    WeatherResult.Error("Error al obtener el clima: ${e.message ?: "Error desconocido"}")
            }
        }
    }

    /**
     * Función 1: Realiza la solicitud HTTP a la API de OpenWeatherMap.
     * Retorna la respuesta mapeada o null si falla.
     */
    private suspend fun makeApiRequest(cityName: String): WeatherData? {
        val response = RetrofitClient.weatherApiService.getCurrentWeather(
            cityName = cityName,
            apiKey = API_KEY
        )

        return if (response.isSuccessful && response.body() != null) {
            val apiResponse = response.body()!!
            WeatherData(
                cityName = apiResponse.cityName,
                temperature = apiResponse.main.temp,
                description = apiResponse.weather.firstOrNull()?.description ?: "N/A",
                humidity = apiResponse.main.humidity,
                icon = apiResponse.weather.firstOrNull()?.icon ?: "01d",
                feelsLike = apiResponse.main.feelsLike,
                windSpeed = apiResponse.wind.speed,
                pressure = apiResponse.main.pressure,
                weatherConditionId = apiResponse.weather.firstOrNull()?.id ?: 800
            )
        } else {
            // Manejo de errores HTTP específicos
            when (response.code()) {
                404 -> throw Exception("Ciudad no encontrada: $cityName")
                401 -> throw Exception("API Key inválida. Verifica tu clave de OpenWeatherMap.")
                429 -> throw Exception("Límite de solicitudes alcanzado. Intenta más tarde.")
                else -> null
            }
        }
    }

    /**
     * Función 2: Procesa los datos recibidos y convierte de WeatherData a WeatherData validado.
     * Aplica transformaciones y validaciones sobre los datos crudos de la API.
     */
    private fun processWeatherData(data: WeatherData): WeatherData {
        return data.copy(
            cityName = data.cityName.trim(),
            description = data.description.replaceFirstChar { it.uppercase() },
            temperature = Math.round(data.temperature * 10.0) / 10.0,
            feelsLike = Math.round(data.feelsLike * 10.0) / 10.0
        )
    }

    /**
     * Función auxiliar para crear un objeto CurrentWeather a partir de WeatherData.
     */
    private fun createCurrentWeather(data: WeatherData): CurrentWeather {
        return CurrentWeather(
            cityName = data.cityName,
            temperature = data.temperature,
            humidity = data.humidity,
            description = data.description,
            icon = data.icon,
            feelsLike = data.feelsLike,
            windSpeed = data.windSpeed,
            pressure = data.pressure,
            weatherConditionId = data.weatherConditionId
        )
    }

    /**
     * Retorna una lista de ciudades populares para mostrar con ciclo for.
     */
    fun getPopularCities(): List<String> {
        return listOf(
            "Bogotá", "Medellín", "Cali", "Cartagena", "Barranquilla",
            "Madrid", "New York", "London", "Tokyo", "Paris",
            "Buenos Aires", "Ciudad de México", "São Paulo", "Lima"
        )
    }
}
