# Weather Application

[![CI](https://github.com/halilozel1903/WeatherApplication/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/WeatherApplication/actions/workflows/ci.yml)

Current weather and a five day forecast for any city, from the [OpenWeatherMap](https://openweathermap.org/api) API, in Jetpack Compose.

| Cities | Without an API key |
| :---: | :---: |
| <img src="docs/screenshots/cities.png" width="220" alt="Cities"> | <img src="docs/screenshots/missing-key.png" width="220" alt="Without an API key"> |

The screenshots come from CI, which has no API key, so they do not show a forecast.

## Set up the API key

1. Create a free key at [OpenWeatherMap](https://home.openweathermap.org/api_keys). A new key can take a few hours to become active.
2. Add it to `local.properties` in the root of the project. Git ignores this file, so the key stays on your computer:

   ```properties
   OPENWEATHER_API_KEY=your_key
   ```

An environment variable with the same name works too. A key inside an app can always be read from the APK, so an app in production should call the weather service through its own server.

## How it is built

- `WeatherService` and `ApiClient`: Retrofit, with an interceptor that adds the key to every request
- `WeatherRepository`: loads the current weather and the forecast at the same time
- `ForecastViewModel`: one state for loading, loaded and failed, with a clear reason for each failure
- `ui/screens`: the city list with a search field, and the forecast with weather icons from Coil

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/WeatherApplication.git
cd WeatherApplication
./gradlew installDebug
```

The app needs Android 8.0 (API 26) or newer. `./gradlew testDebugUnitTest` runs the unit tests.
