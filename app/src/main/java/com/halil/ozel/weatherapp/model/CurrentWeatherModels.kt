package com.halil.ozel.weatherapp.model

/** Response of the current weather API. */
data class CurrentWeatherResponse(
    val main: Temperature,
    val weather: List<WeatherDescription>
)
