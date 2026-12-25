package com.halil.ozel.weatherapp.model

/** Response of the 5 day / 3 hour forecast API. */
data class ForecastResponse(
    val list: List<ForecastItem>
)

data class ForecastItem(
    val dt: Long,
    val main: Temperature,
    val weather: List<WeatherDescription>
)

data class Temperature(
    val temp: Double
)

data class WeatherDescription(
    val icon: String,
    val description: String
) {
    val iconUrl: String get() = "https://openweathermap.org/img/wn/$icon@2x.png"
}
