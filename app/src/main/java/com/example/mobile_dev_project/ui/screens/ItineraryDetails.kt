package com.example.mobile_dev_project.ui.screens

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.*

@Composable
fun ItineraryDetails(
    itineraryName: String,
    attractions: List<Attraction>,
    selectedId: String,
    onRenameItinerary: (String,String) -> Unit,
    onRemoveAttraction: (String,String) -> Unit,
    modifier: Modifier = Modifier,
    showCategories: Boolean = true,
) {
    var name by rememberSaveable { mutableStateOf(itineraryName) }
    var currentSelectedId by rememberSaveable { mutableStateOf("") }
    //If the selected ID differs from the one saved in state var, update current ID and name in the text field
    // Had to add this snippet to reset the value of the name variable when a new itinerary is selected
    if(selectedId != currentSelectedId){
        currentSelectedId = selectedId
        name = itineraryName
    }
    val nameHasError = !isNameValid(name)
    Column(modifier = modifier) {
        RenameInput(id = selectedId, name = name,
            itineraryName = itineraryName,
            onNameChange = {newName -> name = newName},
            nameHasError = nameHasError,
            onRenameItinerary = onRenameItinerary,
        )
        if (attractions.isEmpty()) {
            Text(
                text = stringResource(R.string.empty_attractions_list),
                modifier = Modifier.padding(16.dp)
            )
        }
        else {

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(attractions, key = Attraction::id) { attraction ->
                    val isSelected = attraction.id == selectedId
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { selected = isSelected },
                        tonalElevation = 1.dp,
                    ) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Column(
                                    Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        attraction.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        textAlign = TextAlign.Center
                                    )
                                    if (showCategories) {
                                        Text(
                                            text = stringResource(
                                                R.string.categories,
                                                attraction.remoteCategory
                                                    ?: attraction.categories.joinToString { it.name }
                                            ),
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onRemoveAttraction(selectedId, attraction.id) },
                                    modifier = Modifier.align(Alignment.CenterEnd)
                                ) {
                                    Text(stringResource(R.string.remove_itinerary))
                                }
                            }
                            Image(
                                painter = painterResource(attraction.imageRes),
                                contentDescription = null,
                            )
                            if (isSelected) Text(
                                stringResource(R.string.selected_text),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun RenameInput(
    id:String,
    itineraryName: String,
    name: String,
    onNameChange: (String) -> Unit,
    nameHasError: Boolean,
    onRenameItinerary: (String,String) -> Unit,
    modifier: Modifier = Modifier
){
    Row(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ){
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier.weight(1f),
            label = { Text(stringResource(R.string.rename_input_label)) },
            isError = nameHasError,
            supportingText = {
                if (nameHasError) Text(stringResource(R.string.rename_input_empty_error))
            },

        )
        Button(
            enabled = name != itineraryName,
            onClick = {onRenameItinerary(id,name)},
        ) {
            Text(stringResource(R.string.rename_input_button))
        }
    }
}