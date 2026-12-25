package com.halil.ozel.weatherapp.data.remote

import com.halil.ozel.weatherapp.model.CurrentWeatherResponse
import com.halil.ozel.weatherapp.model.ForecastResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherService {
    /** The next five days in steps of three hours. */
    @GET("forecast")
    suspend fun getWeatherForecast(@Query("q") cityName: String): ForecastResponse

    @GET("weather")
    suspend fun getCurrentWeather(@Query("q") cityName: String): CurrentWeatherResponse
}
