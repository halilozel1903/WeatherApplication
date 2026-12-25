package com.halil.ozel.weatherapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.halil.ozel.weatherapp.R
import com.halil.ozel.weatherapp.model.Temperature
import com.halil.ozel.weatherapp.model.WeatherDescription
import com.halil.ozel.weatherapp.repository.CityWeather
import com.halil.ozel.weatherapp.viewmodel.ForecastUiState
import com.halil.ozel.weatherapp.viewmodel.ForecastViewModel
import com.halil.ozel.weatherapp.viewmodel.WeatherError
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private val timeFormat = DateTimeFormatter.ofPattern("dd MMM HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastScreen(
    cityName: String,
    onBack: () -> Unit,
    viewModel: ForecastViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(cityName) { viewModel.loadForecast(cityName) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(cityName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val current = state) {
            ForecastUiState.Loading -> Centered(innerPadding) { CircularProgressIndicator() }
            is ForecastUiState.Loaded -> ForecastContent(current.weather, innerPadding)
            is ForecastUiState.Failed -> Centered(innerPadding) {
                ErrorMessage(current.error, onRetry = { viewModel.reload(cityName) })
            }
        }
    }
}

@Composable
private fun Centered(padding: PaddingValues, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun ErrorMessage(error: WeatherError, onRetry: () -> Unit) {
    val message = when (error) {
        WeatherError.MissingKey -> R.string.error_missing_key
        WeatherError.InvalidKey -> R.string.error_invalid_key
        WeatherError.CityNotFound -> R.string.error_city_not_found
        WeatherError.Offline -> R.string.error_offline
        WeatherError.Unknown -> R.string.error_unknown
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(message), textAlign = TextAlign.Center)
        if (error == WeatherError.Offline || error == WeatherError.Unknown) {
            Button(onClick = onRetry) { Text(stringResource(R.string.try_again)) }
        }
    }
}

@Composable
private fun ForecastContent(weather: CityWeather, padding: PaddingValues) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = padding) {
        item {
            WeatherRow(
                label = stringResource(R.string.now),
                temperature = weather.current.main,
                description = weather.current.weather.firstOrNull()
            )
        }
        items(weather.forecast.list, key = { it.dt }) { item ->
            WeatherRow(
                label = timeFormat.format(Instant.ofEpochSecond(item.dt).atZone(ZoneId.systemDefault())),
                temperature = item.main,
                description = item.weather.firstOrNull()
            )
        }
    }
}

@Composable
private fun WeatherRow(label: String, temperature: Temperature, description: WeatherDescription?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(text = label, modifier = Modifier.weight(1f))
        AsyncImage(
            model = description?.iconUrl,
            contentDescription = description?.description,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = stringResource(R.string.degrees, temperature.temp.roundToInt()),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
