package com.example.mobile_dev_project.ui.screens

import android.content.ActivityNotFoundException
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import com.example.mobile_dev_project.data.model.Destination
import com.example.mobile_dev_project.data.model.ResolvedPlace
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.data.model.Task
import com.example.mobile_dev_project.ui.DestinationUiState
import com.example.mobile_dev_project.data.model.Coordinates
import com.example.mobile_dev_project.util.buildMapIntent
import java.util.Locale

@Composable
fun DestinationsScreen(
    uiState: DestinationUiState,
    destinations: List<Destination>,
    selectedDestId: String?,
    onDestSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSearchDestination: (String, String?) -> Unit,
    resolvedPlace: ResolvedPlace?,
    onConfirmResolvedPlace: (Double, Double) -> Unit,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            var searchTerm by rememberSaveable { mutableStateOf("") }
            var countryCode by rememberSaveable { mutableStateOf("") }
            val codeHasError = !validateCountryCode(countryCode)
            DestinationSearchInput(
                searchTerm = searchTerm,
                countryCode = countryCode,
                onCountryCodeChange = {newCode -> countryCode = newCode},
                onSearchTermChange = {newTerm -> searchTerm = newTerm},
                termHasError = false,
                codeHasError = codeHasError,
                onSearchDestination = onSearchDestination
            )
            val status = uiState.loadings[Task.SEARCH_DESTINATION]!!
            //if error, show retry button
            if(uiState.destinationNotFound){
                Text(stringResource(R.string.destination_not_found),
                    style = MaterialTheme.typography.headlineSmall)
            }
            if (status == Status.ERROR)
            {
                Button({ onSearchDestination(searchTerm,null) }) {
                    Text(stringResource(R.string.try_again),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center)
                }
            }
            //if loading or error, show message
            if (status != Status.DONE_OR_NOT_LOADING && status != Status.ERROR)
            {
                Text(stringResource(status.textId),
                    style = MaterialTheme.typography.headlineSmall)
            }
            else if(resolvedPlace != null){
                ResolvedPlaceScreen(resolvedPlace,onConfirmResolvedPlace)
            }
        }
        items(destinations, key = Destination::id) { dest ->
            val isSelected = dest.id == selectedDestId
            Surface(
                onClick = { onDestSelected(dest.id) },
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { selected = isSelected },
                tonalElevation = 1.dp,
            ) {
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
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(dest.name, style = MaterialTheme.typography.headlineMedium)
                    Text(dest.description, style = MaterialTheme.typography.bodyLarge)
                    Image(
                        painter = painterResource(
                            dest.imageRes,
                        ),
                        contentDescription = null,
                    )
                    if (isSelected) Text(stringResource(R.string.selected_text), style = MaterialTheme.typography.labelLarge)
                    Button(
                        onClick = {onOpenMaps(dest.coordinates)},
                    ) {
                        Text(stringResource(R.string.view_in_maps_button_text))
                    }
                    if (mapLaunchFailed){
                        Text(stringResource(R.string.open_maps_error))
                    }
                }
            }
        }
    }
}

@Composable
fun DestinationSearchInput(
    searchTerm: String,
    countryCode: String,
    onCountryCodeChange: (String) -> Unit,
    onSearchTermChange: (String) -> Unit,
    termHasError: Boolean,
    codeHasError: Boolean,
    onSearchDestination: (String, String?) -> Unit,
    modifier: Modifier = Modifier
){
    Column{
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ){
            OutlinedTextField(
                value = searchTerm,
                onValueChange = onSearchTermChange,
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(R.string.search_for_a_destination)) },
                isError = termHasError,

                )
            Button(
                enabled = searchTerm != "" && validateCountryCode(countryCode),
                onClick = {onSearchDestination(searchTerm, countryCode)},
            ) {
                Text(stringResource(R.string.search_button))
            }
        }
        OutlinedTextField(
            value = countryCode,
            onValueChange = onCountryCodeChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            label = { Text(stringResource(R.string.country_code_optional)) },
            isError = codeHasError,
            supportingText = {
                if (codeHasError) Text(stringResource(R.string.code_input_error_message))
            },
            )
    }
}
private fun validateCountryCode(code: String): Boolean{
    return code == "" || code.length == 2
}
