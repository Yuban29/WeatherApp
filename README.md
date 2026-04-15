# 🌤️ WeatherApp - Android

Aplicación Android para consultar el clima en tiempo real usando la API de OpenWeatherMap.

---

## 📋 Requisitos Previos

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Android SDK 34
- Conexión a Internet
- API Key de OpenWeatherMap (gratuita)

---

## 🔑 Obtener API Key de OpenWeatherMap

1. Ve a https://openweathermap.org/
2. Regístrate con una cuenta gratuita
3. Ve a **My API Keys** en tu perfil
4. Copia tu API Key (puede tardar hasta 2 horas en activarse)

---

## ⚙️ Configuración del Proyecto

1. **Abre el proyecto** en Android Studio:
   - File → Open → selecciona la carpeta `WeatherApp`

2. **Configura tu API Key:**
   - Abre: `app/src/main/java/com/example/weatherapp/repository/WeatherRepository.kt`
   - Busca la línea:
     ```kotlin
     private val API_KEY = "TU_API_KEY_AQUI"
     ```
   - Reemplaza `TU_API_KEY_AQUI` con tu clave real de OpenWeatherMap

3. **Sincroniza Gradle:**
   - Android Studio te pedirá sincronizar automáticamente
   - O ve a: File → Sync Project with Gradle Files

4. **Ejecuta la app:**
   - Conecta un dispositivo Android (API 24+) o usa un emulador
   - Presiona el botón ▶️ Run

---

## 🏗️ Arquitectura del Proyecto

```
WeatherApp/
├── model/
│   ├── Weather.kt          → Clase base + CurrentWeather + ForecastWeather (Herencia)
│   └── ApiResponse.kt      → Data classes para parsear el JSON de la API
├── network/
│   ├── WeatherApiService.kt → Interfaz Retrofit con los endpoints
│   └── RetrofitClient.kt    → Singleton con configuración HTTP
├── repository/
│   └── WeatherRepository.kt → Obtiene datos de la API (Separación de responsabilidades)
├── viewmodel/
│   └── WeatherViewModel.kt  → Intermediario entre repo y UI (MVVM)
└── ui/
    └── MainActivity.kt      → Solo maneja la interfaz de usuario
```

---

## 📐 Conceptos POO Implementados

| Concepto | Dónde se aplica |
|---|---|
| **Herencia** | `CurrentWeather` y `ForecastWeather` heredan de `Weather` |
| **Polimorfismo** | `getWeatherSummary()` se comporta diferente en cada subclase |
| **Encapsulamiento** | `_weatherState` privado en ViewModel, expuesto como LiveData |
| **Ciclo `for`** | Renderizado de chips de ciudades populares en `setupPopularCities()` |
| **Ciclo `while`** | Validación de ciudad en `WeatherRepository.getWeatherByCity()` |
| **`when`** | Clasificación del clima por ID en `getWeatherType()` y `getBackgroundResource()` |
| **Funciones** | `makeApiRequest()`, `processWeatherData()`, `showWeatherData()` |
| **Data class** | `WeatherData`, `WeatherApiResponse`, `MainData`, etc. |

---

## 🌐 API Utilizada

- **OpenWeatherMap Current Weather API**
- Endpoint: `https://api.openweathermap.org/data/2.5/weather`
- Documentación: https://openweathermap.org/current
- Plan gratuito: 60 llamadas/minuto, 1,000,000 llamadas/mes

---

## 🎨 Fondos por Tipo de Clima

| Condición | Color de fondo |
|---|---|
| ☀️ Soleado (Clear) | Naranja/Ámbar |
| ☁️ Nublado (Clouds) | Gris azulado |
| 🌧️ Lluvia/Llovizna | Azul oscuro |
| ⛈️ Tormenta | Gris oscuro/Negro |
| ❄️ Nieve | Azul claro/Celeste |
| 🌫️ Atmósfera/Niebla | Azul predeterminado |

---

## 📦 Dependencias Principales

- **Retrofit 2.9.0** — Peticiones HTTP
- **Gson** — Parseo de JSON
- **OkHttp Logging** — Debug de peticiones
- **Coroutines** — Programación asíncrona
- **Glide 4.16.0** — Carga de íconos del clima
- **ViewModel + LiveData** — Arquitectura MVVM
- **Material Components** — UI moderna
