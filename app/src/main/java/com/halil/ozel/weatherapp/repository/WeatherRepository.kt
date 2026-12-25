package com.halil.ozel.weatherapp.repository

import com.halil.ozel.weatherapp.data.remote.ApiClient
import com.halil.ozel.weatherapp.data.remote.WeatherService
import com.halil.ozel.weatherapp.model.CurrentWeatherResponse
import com.halil.ozel.weatherapp.model.ForecastResponse
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

data class CityWeather(
    val current: CurrentWeatherResponse,
    val forecast: ForecastResponse
)

class WeatherRepository(private val service: WeatherService = ApiClient.weatherService) {

    /** Loads the current weather and the forecast at the same time. */
    suspend fun getWeather(cityName: String): CityWeather = coroutineScope {
        val current = async { service.getCurrentWeather(cityName) }
        val forecast = async { service.getWeatherForecast(cityName) }
        CityWeather(current.await(), forecast.await())
    }
}
