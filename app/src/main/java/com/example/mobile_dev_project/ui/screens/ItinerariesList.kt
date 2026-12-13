package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Destination
import com.example.mobile_dev_project.data.model.Itinerary

@Composable
fun ItinerariesList(
    itineraries: List<Itinerary>,
    selectedItineraryId: String?,
    onItinerarySelected: (String) -> Unit,
    onCreateItinerary: (String) -> Unit,
    onDeleteItinerary: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf("") }
    var creationAttempted by rememberSaveable { mutableStateOf(false) }
    val nameHasError = creationAttempted && !isNameValid(name)
    if(itineraries.isEmpty()){
        Column(
            modifier,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(stringResource(R.string.itinerary_list_empty), style = MaterialTheme.typography.bodyLarge)
            NameInput(name = name,
                onNameChange = {newName -> name = newName},
                nameHasError = nameHasError,
                onCreateItinerary = onCreateItinerary,
                setCreationAttempted = {value -> creationAttempted = value})
        }

    }
    else{
        LazyColumn(
            modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(itineraries, key = Itinerary::id) { itinerary ->
                val isSelected = itinerary.id == selectedItineraryId
                Surface(
                    onClick = { onItinerarySelected(itinerary.id) },
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { selected = isSelected },
                    tonalElevation = 1.dp,
                ) {
                    Box(
                        Modifier.padding(16.dp),
                        contentAlignment = Alignment.CenterStart
                    ){
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(itinerary.name, style = MaterialTheme.typography.headlineMedium)
                            if (isSelected) Text(stringResource(R.string.selected_text), style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = {onDeleteItinerary(itinerary.id)},
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Text(stringResource(R.string.delete_itinerary))
                        }
                    }

                }
            }
            item {
                NameInput(name = name,
                    onNameChange = {newName -> name = newName},
                    nameHasError = nameHasError,
                    onCreateItinerary = onCreateItinerary,
                    setCreationAttempted = {value -> creationAttempted = value})
            }
        }
    }
}
@Composable
fun NameInput(
    name: String,
    onNameChange: (String) -> Unit,
    nameHasError: Boolean,
    onCreateItinerary: (String) -> Unit,
    setCreationAttempted: (Boolean) -> Unit
){
    // Button and text input to create Itinerary
    Text(stringResource(R.string.create_itinerary), style = MaterialTheme.typography.bodyLarge)
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.create_input_label)) },
        isError = nameHasError,
        supportingText = {
            if (nameHasError) Text(stringResource(R.string.name_input_empty_error))
        },
    )
    Button(
        enabled = isNameValid(name),
        onClick = {onCreateItinerary(name)
                  setCreationAttempted(true)},
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.create_itinerary))
    }
}