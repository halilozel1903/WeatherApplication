package com.halil.ozel.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.halil.ozel.weatherapp.ui.screens.CityListScreen
import com.halil.ozel.weatherapp.ui.screens.ForecastScreen
import com.halil.ozel.weatherapp.ui.theme.WeatherAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WeatherAppTheme {
                WeatherApp()
            }
        }
    }
}

@Composable
private fun WeatherApp() {
    var city by rememberSaveable { mutableStateOf<String?>(null) }

    BackHandler(enabled = city != null) { city = null }

    when (val selected = city) {
        null -> CityListScreen(onCitySelected = { city = it })
        else -> ForecastScreen(cityName = selected, onBack = { city = null })
    }
}
