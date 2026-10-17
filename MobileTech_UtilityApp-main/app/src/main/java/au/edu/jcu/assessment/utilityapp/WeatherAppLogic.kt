package au.edu.jcu.assessment.utilityapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// ==========================================
// 1. Network Data Model (API Data Transfer Objects)
// ==========================================
data class WeatherApiResponse(
    @SerializedName("current_weather") val currentWeather: CurrentWeatherDto?
)

data class CurrentWeatherDto(
    val temperature: Double = 0.0,
    val windspeed: Double = 0.0,
    val weathercode: Int = 0
)

// ==========================================
// 2. Retrofit API
// ==========================================
interface OpenMeteoApiService {
    @GET("v1/forecast")
    suspend fun getWeatherForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true
    ): WeatherApiResponse
}

// ==========================================
// 3. UI Data Model (Domain Data Model)
// ==========================================
data class WeatherData(
    val temperature: String = "--",
    val condition: String = "Loading...",
    val windSpeed: String = "--",
    val humidity: String = "65%"
)

// ==========================================
// 4. Data Warehouse (Repository Pattern)
// ==========================================
interface WeatherRepository {
    suspend fun fetchRealWeather(city: String, isCelsius: Boolean): WeatherData
}

class WeatherRepositoryImpl(private val apiService: OpenMeteoApiService) : WeatherRepository {

    // City Latitude and Longitude Mapping Table
    private val cityCoordinates = mapOf(
        "Singapore" to Pair(1.3521, 103.8198),
        "Cairns" to Pair(-16.9186, 145.7781),
        "Sydney" to Pair(-33.8688, 151.2093),
        "Tokyo" to Pair(35.6762, 139.6503),
        "London" to Pair(51.5074, -0.1278)
    )

    override suspend fun fetchRealWeather(city: String, isCelsius: Boolean): WeatherData {
        val coords = cityCoordinates[city] ?: Pair(1.3521, 103.8198)
        return try {
            val response = apiService.getWeatherForecast(coords.first, coords.second)
            val current = response.currentWeather

            if (current != null) {
                val tempVal = if (isCelsius) {
                    "${current.temperature.toInt()}°C"
                } else {
                    "${((current.temperature * 9 / 5) + 32).toInt()}°F"
                }

                WeatherData(
                    temperature = tempVal,
                    condition = parseWeatherCode(current.weathercode),
                    windSpeed = "${current.windspeed.toInt()} km/h",
                    humidity = "65%"
                )
            } else {
                WeatherData(condition = "Data Unavailable")
            }
        } catch (e: Exception) {
            WeatherData(condition = "Network Error ⚠️")
        }
    }

    private fun parseWeatherCode(code: Int): String {
        return when (code) {
            0 -> "Clear Sky ☀️"
            1, 2, 3 -> "Partly Cloudy ⛅"
            45, 48 -> "Foggy 🌫️"
            51, 61, 80 -> "Rainy 🌧️"
            95 -> "Thunderstorm 🌩️"
            else -> "Cloudy ☁️"
        }
    }
}

// ==========================================
// 5. Interface status & ViewModel
// ==========================================
data class WeatherUiState(
    val city: String = "Singapore",
    val isCelsius: Boolean = true,
    val weatherData: WeatherData = WeatherData(),
    val isLoading: Boolean = false
)

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        // Loading current city weather
        fetchWeather()
    }

    fun updateCity(newCity: String) {
        _uiState.update { it.copy(city = newCity) }
        fetchWeather()
    }

    fun toggleUnit(isCelsius: Boolean) {
        _uiState.update { it.copy(isCelsius = isCelsius) }
        fetchWeather()
    }

    private fun fetchWeather() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val current = _uiState.value
            val newData = repository.fetchRealWeather(current.city, current.isCelsius)
            _uiState.update { it.copy(weatherData = newData, isLoading = false) }
        }
    }
}

// ==========================================
// 6. Koin Dependency Injection Module (DI Module)
// ==========================================
val appModule = module {
    // Inject Retrofit instance
    single {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoApiService::class.java)
    }

    // Inject Repository and ViewModel
    single<WeatherRepository> { WeatherRepositoryImpl(get()) }
    viewModel { WeatherViewModel(get()) }
}