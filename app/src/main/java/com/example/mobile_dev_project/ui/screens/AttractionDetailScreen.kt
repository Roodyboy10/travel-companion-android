package com.example.mobile_dev_project.ui.screens

import android.content.ActivityNotFoundException
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Attraction
import com.example.mobile_dev_project.data.model.Coordinates
import com.example.mobile_dev_project.data.model.Itinerary
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.util.buildMapIntent
import com.example.mobile_dev_project.ui.tts.SpeechToggle
import com.example.mobile_dev_project.ui.tts.TtsViewModel
import kotlin.Boolean

@Composable
fun AttractionDetailScreen(
    attraction: Attraction,
    itineraries: List<Itinerary>,
    onAddAttraction: (String,String) -> Unit,
    destinationName: String,
    destinationCountry: String,
    modifier: Modifier = Modifier ,
    isFav: Boolean,
    toggleFav: () -> Unit,
    toggleStatus : Status,
    ttsViewModel : TtsViewModel,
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
        Image(
            painter = painterResource(id = attraction.imageRes),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            contentScale = ContentScale.Crop
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = attraction.name, style = MaterialTheme.typography.displayLarge)
            Text(
                text = stringResource(
                    R.string.categories,
                    attraction.remoteCategory ?: attraction.categories.joinToString { it.name }
                ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            SpeechToggle(ttsViewModel, attraction.name)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(text = attraction.description, style = MaterialTheme.typography.titleMedium)
            SpeechToggle(ttsViewModel, attraction.description)
            Text(
                text = stringResource(R.string.located_in, destinationName, destinationCountry),
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = stringResource(
                    R.string.coordinates,
                    attraction.coordinates.latitude,
                    attraction.coordinates.longitude
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = {onOpenMaps(attraction.coordinates)},
            ) {
                Text(stringResource(R.string.view_in_maps_button_text))
            }
            if (mapLaunchFailed){
                Text(stringResource(R.string.open_maps_error))
            }
            ItinerariesDropdownMenu(
                attractionId = attraction.id,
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
// DropdownMenu documentation taken from: https://developer.android.com/develop/ui/compose/components/menu
@Composable
fun ItinerariesDropdownMenu(
    attractionId: String,
    itineraries: List<Itinerary>,
    onAddAttraction: (String,String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .padding(16.dp)
    ) {
        TextButton(onClick = {expanded = !expanded}) {
            Text(stringResource(R.string.add_to_itinerary))
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            itineraries.forEach { itinerary ->
                DropdownMenuItem(
                    text = { Text(itinerary.name) },
                    onClick = { onAddAttraction(itinerary.id, attractionId) }
                )
            }
        }
    }
}

@Composable
fun FavToggleButton(
    isFav : Boolean,
    toggleFav : () -> Unit,
    toggleStatus : Status
) {
    if (toggleStatus != Status.LOADING)
    {
        Button(toggleFav) {
            val addRemFavStrId = if (isFav)
                R.string.rem_fav
            else
                R.string.add_fav
            Text(stringResource(addRemFavStrId),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center)
        }
    }
    if (toggleStatus != Status.DONE_OR_NOT_LOADING)
    {
        Text(stringResource(toggleStatus.textId))
    }
}