package com.example.mobile_dev_project.ui.screens

import android.content.ActivityNotFoundException
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Attraction
import com.example.mobile_dev_project.data.model.AttractionPreview
import com.example.mobile_dev_project.data.model.Coordinates
import com.example.mobile_dev_project.data.model.Itinerary
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.data.model.Task
import com.example.mobile_dev_project.ui.DestinationUiState
import com.example.mobile_dev_project.ui.util.AsyncImageHelper
import com.example.mobile_dev_project.util.buildMapIntent

@Composable
fun ApiAttractionDetailScreen(
    attraction: AttractionPreview?,
    itineraries: List<Itinerary>,
    onAddAttraction: (String,String) -> Unit,
    destinationName: String,
    destinationCountry: String,
    modifier: Modifier = Modifier ,
    isFav: Boolean,
    toggleFav: () -> Unit,
    toggleStatus : Status,
    imageLoader: ImageLoader,
    uiState: DestinationUiState,
    fetchAttractionDetails: (String) -> Unit,
) {
    val context = LocalContext.current
    var mapLaunchFailed by rememberSaveable{mutableStateOf(false)}
    val onOpenMaps = { coordinates: Coordinates ->
        mapLaunchFailed = false
        try {
            context.startActivity(buildMapIntent(coordinates))
        } catch (_: ActivityNotFoundException) {
            mapLaunchFailed = true
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val status = uiState.loadings[Task.FETCH_ATTRACTION_DETAILS]!!
        //if error, show retry button
        if (status == Status.ERROR)
        {
            Button({ fetchAttractionDetails(uiState.selectedApiAttractionXid!!) }) {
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
        else if(attraction != null){
            AsyncImageHelper(
                attraction.image,
                R.string.attraction_image_content_desc,
                imageLoader,
                height = 90.dp
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = attraction.name, style = MaterialTheme.typography.displayLarge)
                Text(
                    text = stringResource(
                        R.string.categories,
                        attraction.category
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(text = attraction.description, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.located_in, destinationName, destinationCountry),
                    style = MaterialTheme.typography.labelLarge
                )
                if(attraction.lat != null && attraction.lon != null){
                    Text(
                        text = stringResource(
                            R.string.coordinates,
                            attraction.lat,
                            attraction.lon
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {onOpenMaps(Coordinates(attraction.lat,attraction.lon))},
                    ) {
                        Text(stringResource(R.string.view_in_maps_button_text))
                    }
                    if (mapLaunchFailed){
                        Text(stringResource(R.string.open_maps_error))
                    }
                }else{
                    Text(stringResource(R.string.coordinates_unavailable))
                }
                ItinerariesDropdownMenu(
                    attractionId = attraction.xid,
                    itineraries = itineraries,
                    onAddAttraction = onAddAttraction
                )
                FavToggleButton(
                    isFav = isFav,
                    toggleFav = toggleFav,
                    toggleStatus = toggleStatus
                )
            }
        }
    }
}