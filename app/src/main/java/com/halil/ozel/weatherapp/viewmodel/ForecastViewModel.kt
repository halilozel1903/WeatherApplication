package com.halil.ozel.weatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.halil.ozel.weatherapp.data.remote.ApiClient
import com.halil.ozel.weatherapp.repository.CityWeather
import com.halil.ozel.weatherapp.repository.WeatherRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

enum class WeatherError { MissingKey, InvalidKey, CityNotFound, Offline, Unknown }

sealed interface ForecastUiState {
    data object Loading : ForecastUiState
    data class Loaded(val weather: CityWeather) : ForecastUiState
    data class Failed(val error: WeatherError) : ForecastUiState
}

class ForecastViewModel(
    private val repository: WeatherRepository = WeatherRepository(),
    private val hasApiKey: Boolean = ApiClient.hasApiKey
) : ViewModel() {

    private val _state = MutableStateFlow<ForecastUiState>(ForecastUiState.Loading)
    val state: StateFlow<ForecastUiState> = _state.asStateFlow()

    private var job: Job? = null
    private var city: String? = null

    /** Loads a city once. A rotation keeps the result, and a new city cancels the previous request. */
    fun loadForecast(cityName: String) {
        if (cityName != city || _state.value is ForecastUiState.Failed) reload(cityName)
    }

    fun reload(cityName: String) {
        city = cityName
        job?.cancel()
        _state.value = ForecastUiState.Loading
        job = viewModelScope.launch {
            _state.value = when {
                !hasApiKey -> ForecastUiState.Failed(WeatherError.MissingKey)
                else -> try {
                    ForecastUiState.Loaded(repository.getWeather(cityName))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    ForecastUiState.Failed(e.toWeatherError())
                }
            }
        }
    }
}

private fun Exception.toWeatherError(): WeatherError = when {
    this is HttpException && code() == 401 -> WeatherError.InvalidKey
    this is HttpException && code() == 404 -> WeatherError.CityNotFound
    this is IOException -> WeatherError.Offline
    else -> WeatherError.Unknown
}
