package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import coil3.ImageLoader
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.*
import com.example.mobile_dev_project.ui.DestinationUiState
import com.example.mobile_dev_project.ui.tts.TtsViewModel

@Composable
fun DestinationDetailScreen(
    name: String,
    attractions: List<Attraction>,
    apiAttractions: List<AttractionPreview>,
    selectedId: String?,
    selectedXid: String?,
    onAttractionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    status: Status, //the loading status (e.g. for if the attractions have not been loaded yet)
    setup: () -> Unit,
    uiState: DestinationUiState,
    findWeather : (Coordinates) -> Unit,
    imageLoader: ImageLoader,
    findForecast : (Coordinates) -> Unit,
    fetchAttractionDetails: (String) -> Unit,
    onConfirmDestination: (Double,Double) -> Unit,
    ttsViewModel : TtsViewModel,
    ) {
    var showWeather by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier
    ) {
        val fetchStatus = uiState.loadings[Task.SEARCH_ATTRACTIONS]
        if (fetchStatus == Status.ERROR) {
            val dest = uiState.foundDestination
            Button(
                onClick = { onConfirmDestination(dest!!.lat, dest.lon) },
                enabled = dest != null
            ) {
                Text(
                    stringResource(R.string.try_again),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
        //if loading or error, show message
        if (fetchStatus != Status.DONE_OR_NOT_LOADING) {
            Text(
                stringResource(fetchStatus!!.textId),
                style = MaterialTheme.typography.headlineSmall
            )
        }
        else if (attractions.isNotEmpty() || apiAttractions.isNotEmpty()) {
            Button({ showWeather = !showWeather }) {
                Text(
                    stringResource(R.string.weather_toggle),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            if (showWeather) {
                if (uiState.selectedDestination != null) {
                    WeatherScreen(
                        name,
                        uiState.selectedDestination.coordinates,
                        uiState,
                        findWeather,
                        imageLoader = imageLoader,
                        findForecast = findForecast,
                        ttsViewModel = ttsViewModel
                    )
                } else if (uiState.foundDestination != null) {
                    WeatherScreen(
                        name,
                        Coordinates(uiState.foundDestination.lat, uiState.foundDestination.lon),
                        uiState,
                        findWeather,
                        imageLoader = imageLoader,
                        findForecast = findForecast,
                        ttsViewModel = ttsViewModel
                    )
                }
            }
            if (apiAttractions.isNotEmpty()) {
                AttractionPreviewList(
                    title = name,
                    attractions = apiAttractions,
                    selectedXid = selectedXid,
                    onAttractionClick = fetchAttractionDetails,
                    setup = setup,
                    uiState = uiState,
                    onConfirmDestination = onConfirmDestination,
                    showCategories = uiState.settings.showCategories,
                )
            }
            else {
                AttractionListScreen(
                    name,
                    attractions,
                    selectedId,
                    onAttractionClick,
                    modifier,
                    status,
                    setup,
                    favoriteAttractionIds = uiState.favoriteAttractionIds,
                    ttsViewModel = ttsViewModel,
                    showCategories = uiState.settings.showCategories,
                )
            }
        }
    }
}


