package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Coordinates
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.data.model.Task
import com.example.mobile_dev_project.data.model.TimeStampedWeather
import com.example.mobile_dev_project.data.model.Weather
import com.example.mobile_dev_project.data.repo.AppSettings
import com.example.mobile_dev_project.ui.DestinationUiState
import com.example.mobile_dev_project.ui.tts.TextWithSpeechToggle
import com.example.mobile_dev_project.ui.util.AsyncImageHelper
import com.example.mobile_dev_project.util.formatLongDate
import com.example.mobile_dev_project.ui.tts.TtsViewModel
import java.util.Locale


@Composable
fun WeatherScreen(
    destName : String,
    coords : Coordinates,
    uiState: DestinationUiState,
    findWeather : (Coordinates) -> Unit,
    findForecast : (Coordinates) -> Unit,
    imageLoader: ImageLoader,
    ttsViewModel : TtsViewModel,
) {
    Column(
        modifier = Modifier
    ) {
        CurrentWeather(
            destName,
            coords,
            uiState,
            findWeather,
            imageLoader,
            ttsViewModel = ttsViewModel
        )
        Forecast(
            destName,
            coords,
            uiState,
            findForecast,
            imageLoader,
            ttsViewModel = ttsViewModel
        )
    }
}


@Composable
private fun CurrentWeather(
    destName : String,
    coords : Coordinates,
    uiState: DestinationUiState,
    findWeather : (Coordinates) -> Unit,
    imageLoader: ImageLoader,
    ttsViewModel : TtsViewModel,
) {
    TextWithSpeechToggle(
        ttsViewModel,
        stringResource(R.string.weather_header,
            destName),
        MaterialTheme.typography.titleMedium
    )


    val status = uiState.loadings[Task.FETCH_WEATHER]!!
    LaunchedEffect(coords) {
        //run if coords changes, async
        findWeather(coords)
    }
    //if error, display retry button
    if (status == Status.ERROR)
    {
        Button({ findWeather(coords) }) {
            Text(stringResource(R.string.try_again),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center)
        }
    }
    //if loading or error, display a message
    if (status != Status.DONE_OR_NOT_LOADING)
    {
        Text(stringResource(status.textId),
            style = MaterialTheme.typography.headlineSmall)
    }
    //if the weather has been loaded
    else if (uiState.currentWeather != null) {
        WeatherInfo(
            uiState.currentWeather,
            imageLoader,
            ttsViewModel = ttsViewModel,
            settings = uiState.settings,
        )
    }
}

@Composable
private fun WeatherInfo(
    weather: Weather,
    imageLoader: ImageLoader,
    ttsViewModel : TtsViewModel,
    settings: AppSettings,
) {
    if (weather.temp != null) {
        TextWithSpeechToggle(
            ttsViewModel,
            stringResource(
                R.string.weather_temperature,
                settings.displayTemperature(weather.temp),
                settings.temperatureUnit()
            ),
            textStyle = MaterialTheme.typography.bodyMedium
        )
    }
    if (weather.description != null) {
        TextWithSpeechToggle(
            ttsViewModel,
            stringResource(R.string.weather_description, weather.description),
            MaterialTheme.typography.bodyMedium
        )
    }
    if (weather.humidity != null) {
        TextWithSpeechToggle(
            ttsViewModel,
            stringResource(R.string.weather_humidity, weather.humidity),
            MaterialTheme.typography.bodyMedium
        )
    }
    if (weather.iconUrl != null) {
        AsyncImageHelper(
            weather.iconUrl,
            R.string.weather_image_content_desc,
            imageLoader,
            height = 90.dp
        )
    }
}


@Composable
private fun Forecast(
    destName : String,
    coords : Coordinates,
    uiState: DestinationUiState,
    findForecast : (Coordinates) -> Unit,
    imageLoader: ImageLoader,
    ttsViewModel : TtsViewModel,
) {
    TextWithSpeechToggle(
        ttsViewModel,
        stringResource(R.string.forecast_header, destName),
        MaterialTheme.typography.titleMedium
    )

    val status = uiState.loadings[Task.FETCH_FORECAST]!!
    LaunchedEffect(coords) {
        //run if coords changes, async
        findForecast(coords)
    }
    //if error, show retry button
    if (status == Status.ERROR)
    {
        Button({ findForecast(coords) }) {
            Text(stringResource(R.string.try_again),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center)
        }
    }
    //if loading or error, show message
    if (status != Status.DONE_OR_NOT_LOADING)
    {
        Text(stringResource(status.textId),
            style = MaterialTheme.typography.headlineSmall)

    }
    //if the weather has been loaded
    else if (uiState.forecast != null) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val locale = Locale.getDefault()
            items(uiState.forecast.timeStampedWeathers, key = TimeStampedWeather::time) { timeStampedWeather ->
                val formattedTime = formatLongDate(timeStampedWeather.time, locale, uiState.forecast.timeZone)
                TextWithSpeechToggle(
                    ttsViewModel,
                    stringResource(R.string.weather_time, formattedTime),
                    MaterialTheme.typography.bodyMedium
                )
                WeatherInfo(
                    timeStampedWeather.weather,
                    imageLoader,
                    ttsViewModel = ttsViewModel,
                    settings = uiState.settings,
                )
            }
        }
    }
}