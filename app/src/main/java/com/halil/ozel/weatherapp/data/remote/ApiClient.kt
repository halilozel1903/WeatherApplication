package com.halil.ozel.weatherapp.data.remote

import com.halil.ozel.weatherapp.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"

    /** False when the app was built without OPENWEATHER_API_KEY. */
    val hasApiKey: Boolean get() = BuildConfig.OPENWEATHER_API_KEY.isNotBlank()

    /** Adds the key and the unit system to every request, so the service does not repeat them. */
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.newBuilder()
                    .addQueryParameter("units", "metric")
                    .addQueryParameter("appid", BuildConfig.OPENWEATHER_API_KEY)
                    .build()
                chain.proceed(chain.request().newBuilder().url(url).build())
            }
            .build()
    }

    val weatherService: WeatherService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(WeatherService::class.java)
    }
}
