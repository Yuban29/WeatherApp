package com.example.weatherapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.model.CurrentWeather
import com.example.weatherapp.repository.WeatherRepository
import com.example.weatherapp.repository.WeatherResult
import kotlinx.coroutines.launch

/**
 * WeatherViewModel - Intermediario entre el repositorio y la UI.
 * Gestiona el estado de la UI y sobrevive a cambios de configuración (rotaciones de pantalla).
 */
class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository()

    // LiveData privado mutable (solo modificable dentro del ViewModel)
    private val _weatherState = MutableLiveData<WeatherResult>()

    // LiveData público inmutable (solo observable desde la UI)
    val weatherState: LiveData<WeatherResult> = _weatherState

    // Lista de ciudades populares
    private val _popularCities = MutableLiveData<List<String>>()
    val popularCities: LiveData<List<String>> = _popularCities

    init {
        loadPopularCities()
    }

    /**
     * Función principal: solicita el clima para una ciudad.
     * Usa coroutines para operaciones asíncronas sin bloquear el hilo principal.
     */
    fun fetchWeather(cityName: String) {
        // Validación con estructura condicional
        if (cityName.isBlank()) {
            _weatherState.value = WeatherResult.Error("El nombre de la ciudad no puede estar vacío.")
            return
        }

        // Mostrar estado de carga
        _weatherState.value = WeatherResult.Loading

        // Lanzar coroutine en el scope del ViewModel
        viewModelScope.launch {
            val result = repository.getWeatherByCity(cityName)
            _weatherState.postValue(result)
        }
    }

    /**
     * Carga las ciudades populares del repositorio.
     */
    private fun loadPopularCities() {
        _popularCities.value = repository.getPopularCities()
    }

    /**
     * Retorna el fondo según el tipo de clima (polimorfismo aplicado en UI).
     */
    fun getBackgroundResource(weather: CurrentWeather): Int {
        return when (weather.getWeatherType()) {
            com.example.weatherapp.model.WeatherType.CLEAR ->
                com.example.weatherapp.R.drawable.bg_sunny
            com.example.weatherapp.model.WeatherType.CLOUDS ->
                com.example.weatherapp.R.drawable.bg_cloudy
            com.example.weatherapp.model.WeatherType.RAIN,
            com.example.weatherapp.model.WeatherType.DRIZZLE ->
                com.example.weatherapp.R.drawable.bg_rainy
            com.example.weatherapp.model.WeatherType.THUNDERSTORM ->
                com.example.weatherapp.R.drawable.bg_storm
            com.example.weatherapp.model.WeatherType.SNOW ->
                com.example.weatherapp.R.drawable.bg_snow
            else -> com.example.weatherapp.R.drawable.bg_default
        }
    }
}
