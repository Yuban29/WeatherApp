package com.example.weatherapp.network

import com.example.weatherapp.model.WeatherApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interfaz del servicio API.
 * Define los endpoints de OpenWeatherMap que se van a consumir.
 */
interface WeatherApiService {

    /**
     * Función para obtener el clima actual de una ciudad.
     * @param cityName Nombre de la ciudad ingresada por el usuario.
     * @param apiKey Clave de API de OpenWeatherMap.
     * @param units Unidad de temperatura ("metric" para Celsius).
     * @param lang Idioma de las descripciones.
     */
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String = "es"
    ): Response<WeatherApiResponse>
}
