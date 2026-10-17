package au.edu.jcu.assessment.utilityapp

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

// 1. Model - Record various weather indicators
data class WeatherData(
    val temperature: String = "28°C",
    val condition: String = "Partly Cloudy ⛅",
    val windSpeed: String = "12 km/h",
    val humidity: String = "75%"
)

// 2. Repository
interface WeatherRepository {
    fun getWeather(city: String, isCelsius: Boolean): WeatherData
}

class WeatherRepositoryImpl : WeatherRepository {
    override fun getWeather(city: String, isCelsius: Boolean): WeatherData {
        val temp = if (isCelsius) "28°C" else "82°F"
        return WeatherData(temperature = temp)
    }
}

// 3. UI State - Save all data currently displayed on the interface
data class WeatherUiState(
    val city: String = "Singapore",
    val isCelsius: Boolean = true,
    val weatherData: WeatherData = WeatherData()
)

// 4. ViewModel - Handle click events and update the interface
class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun updateCity(newCity: String) {
        _uiState.update { it.copy(city = newCity) }
        fetchWeather()
    }

    fun toggleUnit(isCelsius: Boolean) {
        _uiState.update { it.copy(isCelsius = isCelsius) }
        fetchWeather()
    }

    private fun fetchWeather() {
        val current = _uiState.value
        val newData = repository.getWeather(current.city, current.isCelsius)
        _uiState.update { it.copy(weatherData = newData) }
    }
}

// 5. Koin DI Module
val appModule = module {
    single<WeatherRepository> { WeatherRepositoryImpl() }
    viewModel { WeatherViewModel(get()) }
}