package com.example.mobile_dev_project.ui.screens

import android.content.ActivityNotFoundException
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Coordinates
import com.example.mobile_dev_project.data.model.Destination
import com.example.mobile_dev_project.data.model.ResolvedPlace
import com.example.mobile_dev_project.util.buildMapIntent

@Composable
fun ResolvedPlaceScreen(
    place: ResolvedPlace,
    onConfirm: (Double,Double) -> Unit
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
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 1.dp,
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(place.name, style = MaterialTheme.typography.headlineMedium)
            Text(place.country, style = MaterialTheme.typography.labelLarge)
            if(place.partialMatch){
                Text(stringResource(R.string.resolved_place_partial_match), style = MaterialTheme.typography.labelMedium)
            }
            Row(
                Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = {onConfirm(place.lat,place.lon)},
                ) {
                    Text(stringResource(R.string.confirm_resolved_place))
                }
                Button(
                    onClick = {onOpenMaps(Coordinates(place.lat, place.lon))},
                ) {
                    Text(stringResource(R.string.view_in_maps_button_text))
                }
            }
            if (mapLaunchFailed){
                Text(stringResource(R.string.open_maps_error))
            }
        }
    }
}