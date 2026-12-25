package com.halil.ozel.weatherapp

import com.halil.ozel.weatherapp.data.remote.WeatherService
import com.halil.ozel.weatherapp.model.CurrentWeatherResponse
import com.halil.ozel.weatherapp.model.ForecastResponse
import com.halil.ozel.weatherapp.model.Temperature
import com.halil.ozel.weatherapp.model.WeatherDescription
import com.halil.ozel.weatherapp.repository.WeatherRepository
import com.halil.ozel.weatherapp.viewmodel.ForecastUiState
import com.halil.ozel.weatherapp.viewmodel.ForecastViewModel
import com.halil.ozel.weatherapp.viewmodel.WeatherError
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class ForecastViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private class FakeService(private val failure: Exception? = null) : WeatherService {
        override suspend fun getWeatherForecast(cityName: String): ForecastResponse {
            failure?.let { throw it }
            return ForecastResponse(emptyList())
        }

        override suspend fun getCurrentWeather(cityName: String): CurrentWeatherResponse {
            failure?.let { throw it }
            return CurrentWeatherResponse(Temperature(21.4), listOf(WeatherDescription("01d", "clear sky")))
        }
    }

    private fun httpError(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody()))

    private fun stateAfterLoading(failure: Exception? = null, hasApiKey: Boolean = true): ForecastUiState {
        val viewModel = ForecastViewModel(WeatherRepository(FakeService(failure)), hasApiKey)
        viewModel.loadForecast("Ankara")
        dispatcher.scheduler.advanceUntilIdle()
        return viewModel.state.value
    }

    @Test
    fun loadsTheWeather() = runTest(dispatcher) {
        assertTrue(stateAfterLoading() is ForecastUiState.Loaded)
    }

    @Test
    fun namesTheReasonOfAFailure() = runTest(dispatcher) {
        assertEquals(ForecastUiState.Failed(WeatherError.InvalidKey), stateAfterLoading(httpError(401)))
        assertEquals(ForecastUiState.Failed(WeatherError.CityNotFound), stateAfterLoading(httpError(404)))
        assertEquals(ForecastUiState.Failed(WeatherError.Offline), stateAfterLoading(IOException()))
        assertEquals(ForecastUiState.Failed(WeatherError.Unknown), stateAfterLoading(httpError(500)))
        assertEquals(ForecastUiState.Failed(WeatherError.MissingKey), stateAfterLoading(hasApiKey = false))
    }

    @Test
    fun buildsTheIconUrl() {
        assertEquals(
            "https://openweathermap.org/img/wn/01d@2x.png",
            WeatherDescription("01d", "clear sky").iconUrl
        )
    }
}
