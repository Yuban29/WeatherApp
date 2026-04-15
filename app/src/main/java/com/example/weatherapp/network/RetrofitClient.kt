package com.example.weatherapp.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente Retrofit - Configura y provee la instancia del servicio HTTP.
 * Implementado como objeto singleton para una sola instancia en toda la app.
 */
object RetrofitClient {

    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"

    // Interceptor para ver logs de las peticiones HTTP en Logcat
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Cliente OkHttp con timeouts configurados
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    // Instancia de Retrofit
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    /**
     * Provee el servicio de la API para hacer las peticiones HTTP.
     */
    val weatherApiService: WeatherApiService = retrofit.create(WeatherApiService::class.java)
}
