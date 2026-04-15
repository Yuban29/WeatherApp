package com.example.weatherapp.ui

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.weatherapp.R
import com.example.weatherapp.databinding.ActivityMainBinding
import com.example.weatherapp.model.CurrentWeather
import com.example.weatherapp.repository.WeatherResult
import com.example.weatherapp.viewmodel.WeatherViewModel

/**
 * MainActivity - Controlador de la UI.
 * Solo maneja la interfaz de usuario, delegando la lógica al ViewModel.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        setupPopularCities()
    }

    /**
     * Configura los listeners y elementos de la interfaz.
     */
    private fun setupUI() {
        // Botón principal de búsqueda
        binding.btnSearch.setOnClickListener {
            val city = binding.etCityName.text.toString()
            searchWeather(city)
        }

        // Búsqueda al presionar "Enter" en el teclado
        binding.etCityName.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val city = binding.etCityName.text.toString()
                searchWeather(city)
                true
            } else false
        }
    }

    /**
     * Función para iniciar búsqueda del clima.
     * Valida la entrada y oculta el teclado.
     */
    private fun searchWeather(city: String) {
        if (city.isBlank()) {
            binding.etCityName.error = "Ingresa el nombre de una ciudad"
            return
        }
        hideKeyboard()
        viewModel.fetchWeather(city)
    }

    /**
     * Observa los cambios del ViewModel y actualiza la UI correspondiente.
     * Función 3: Muestra los resultados en la interfaz de usuario.
     */
    private fun observeViewModel() {
        viewModel.weatherState.observe(this) { result ->
            when (result) {
                is WeatherResult.Loading -> showLoadingState()
                is WeatherResult.Success -> showWeatherData(result.weather)
                is WeatherResult.Error -> showErrorState(result.message)
            }
        }
    }

    /**
     * Muestra el estado de carga mientras se espera la respuesta de la API.
     */
    private fun showLoadingState() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvWeatherInfo.visibility = View.GONE
        binding.layoutWeatherCard.visibility = View.GONE
        binding.tvError.visibility = View.GONE
    }

    /**
     * Muestra los datos del clima en la UI.
     * Usa el método polimórfico getWeatherSummary() del objeto CurrentWeather.
     */
    private fun showWeatherData(weather: CurrentWeather) {
        binding.progressBar.visibility = View.GONE
        binding.tvError.visibility = View.GONE
        binding.layoutWeatherCard.visibility = View.VISIBLE

        // Cambiar fondo según el tipo de clima (estructura condicional en ViewModel)
        val backgroundRes = viewModel.getBackgroundResource(weather)
        binding.rootLayout.setBackgroundResource(backgroundRes)

        // Mostrar datos del clima
        binding.tvCityName.text = weather.cityName
        binding.tvTemperature.text = weather.formatTemperature()
        binding.tvDescription.text = weather.description
        binding.tvHumidity.text = "💧 Humedad: ${weather.humidity}%"
        binding.tvFeelsLike.text = "🤔 Sensación: ${String.format("%.1f°C", weather.feelsLike)}"
        binding.tvWind.text = "💨 Viento: ${String.format("%.1f m/s", weather.windSpeed)}"
        binding.tvPressure.text = "🔵 Presión: ${weather.pressure} hPa"

        // Mostrar ícono del clima usando Glide
        Glide.with(this)
            .load(weather.getIconUrl())
            .into(binding.ivWeatherIcon)

        // Mostrar resumen usando método polimórfico
        binding.tvWeatherInfo.visibility = View.GONE
    }

    /**
     * Muestra el estado de error con un mensaje descriptivo.
     */
    private fun showErrorState(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.layoutWeatherCard.visibility = View.GONE
        binding.tvError.visibility = View.VISIBLE
        binding.tvErrorText.text = "❌ $message"
        binding.rootLayout.setBackgroundResource(R.drawable.bg_default)
    }

    /**
     * Configura la lista de ciudades populares con ciclo for.
     * Al hacer clic en una ciudad, se busca automáticamente su clima.
     */
    private fun setupPopularCities() {
        viewModel.popularCities.observe(this) { cities ->
            val cityChips = binding.chipGroupCities
            cityChips.removeAllViews()

            // Ciclo for: itera sobre la lista de ciudades populares y crea un chip para cada una
            for (city in cities) {
                val chip = com.google.android.material.chip.Chip(this).apply {
                    text = city
                    isClickable = true
                    setChipBackgroundColorResource(R.color.chip_background)
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                    setOnClickListener {
                        binding.etCityName.setText(city)
                        searchWeather(city)
                    }
                }
                cityChips.addView(chip)
            }
        }
    }

    /**
     * Oculta el teclado virtual.
     */
    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etCityName.windowToken, 0)
    }
}
