package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.mobile_dev_project.ui.DestinationUiState
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.data.model.Task

@Composable
fun ItinerariesScreen(
    uiState: DestinationUiState,
    onItinerarySelected: (String) -> Unit,
    onCreateItinerary: (String) -> Unit,
    onRenameItinerary: (String,String) -> Unit,
    onDeleteItinerary: (String) -> Unit,
    onRemoveAttraction: (String,String) -> Unit,
    modifier: Modifier = Modifier,
    showManyPanes : Boolean,
    showItineraryDetail : Boolean,
    setShowItineraryDetail: (Boolean) -> Unit
) {
    val status = uiState.loadings.getValue(Task.ITINERARY_LOAD)

    if (status != Status.DONE_OR_NOT_LOADING) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(status.textId))
        }
        return
    }
    Box(modifier = modifier) {
        if (showManyPanes) {
            MultiPaneItinerariesScreen(uiState = uiState,
                onItinerarySelected = onItinerarySelected,
                onCreateItinerary = onCreateItinerary,
                onRenameItinerary = onRenameItinerary,
                onDeleteItinerary = onDeleteItinerary,
                showItineraryDetail = showItineraryDetail,
                onRemoveAttraction = onRemoveAttraction)
        }
        else {
            SinglePaneItinerariesScreen(uiState = uiState,
                onItinerarySelected = onItinerarySelected,
                onCreateItinerary = onCreateItinerary,
                onRenameItinerary = onRenameItinerary,
                onDeleteItinerary = onDeleteItinerary,
                showItineraryDetail = showItineraryDetail,
                setShowItineraryDetail = setShowItineraryDetail,
                onRemoveAttraction = onRemoveAttraction)
        }
    }
}
@Composable
private fun SinglePaneItinerariesScreen(
    uiState: DestinationUiState,
    onItinerarySelected: (String) -> Unit,
    onCreateItinerary: (String) -> Unit,
    onRenameItinerary: (String,String) -> Unit,
    onDeleteItinerary: (String) -> Unit,
    onRemoveAttraction: (String,String) -> Unit,
    modifier: Modifier = Modifier,
    showItineraryDetail : Boolean,
    setShowItineraryDetail: (Boolean) -> Unit
){
    val itineraryDetailsVisible = showItineraryDetail && uiState.selectedItinerary != null

    Scaffold(topBar = {
        BackBar(itineraryDetailsVisible,
            { setShowItineraryDetail(false) })
    }) { padding ->
        ItineraryPanes(
            padding,
            itineraryDetailsVisible,
            uiState = uiState,
            onItinerarySelected = { id ->
                onItinerarySelected(id)
                setShowItineraryDetail(true)
            },
            onCreateItinerary = onCreateItinerary,
            onRenameItinerary = onRenameItinerary,
            onDeleteItinerary = onDeleteItinerary,
            onRemoveAttraction = onRemoveAttraction
        )
    }
}
@Composable
private fun ItineraryPanes(
    padding : PaddingValues,
    itineraryDetailsVisible: Boolean,
    uiState: DestinationUiState,
    onItinerarySelected: (String) -> Unit,
    onCreateItinerary: (String) -> Unit,
    onRenameItinerary: (String, String) -> Unit,
    onDeleteItinerary: (String) -> Unit,
    onRemoveAttraction: (String,String) -> Unit,
) {
    if (itineraryDetailsVisible) {
        ItineraryDetails(
            attractions = uiState.itineraryAttractions,
            itineraryName = uiState.selectedItinerary!!.name,
            selectedId = uiState.selectedItinerary.id,
            onRenameItinerary = onRenameItinerary,
            onRemoveAttraction = onRemoveAttraction,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            showCategories = uiState.settings.showCategories,
        )
    } else {
        ItinerariesList(
            itineraries = uiState.itineraries,
            selectedItineraryId = uiState.selectedItinerary?.id,
            onItinerarySelected = onItinerarySelected,
            onCreateItinerary = onCreateItinerary,
            onDeleteItinerary = onDeleteItinerary,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        )
    }
}
@Composable
private fun MultiPaneItinerariesScreen(
    uiState: DestinationUiState,
    onItinerarySelected: (String) -> Unit,
    onCreateItinerary: (String) -> Unit,
    onRenameItinerary: (String,String) -> Unit,
    onDeleteItinerary: (String) -> Unit,
    onRemoveAttraction: (String,String) -> Unit,
    modifier: Modifier = Modifier,
    showItineraryDetail : Boolean,
){
    Row()
    {
        ItinerariesList(
            itineraries = uiState.itineraries,
            selectedItineraryId = uiState.selectedItinerary?.id,
            onItinerarySelected = onItinerarySelected,
            onCreateItinerary = onCreateItinerary,
            onDeleteItinerary = onDeleteItinerary,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        VerticalDivider(Modifier.fillMaxHeight(), thickness = 5.dp)
        Box(Modifier.weight(1f)) {
            if (uiState.selectedItinerary != null) {
                ItineraryDetails(
                    attractions = uiState.itineraryAttractions,
                    itineraryName = uiState.selectedItinerary.name,
                    selectedId = uiState.selectedItinerary.id,
                    onRenameItinerary = onRenameItinerary,
                    onRemoveAttraction = onRemoveAttraction,
                    showCategories = uiState.settings.showCategories,
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.itinerary_details_empty), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackBar(
    itineraryDetailsVisible: Boolean,
    itineraryDetailBack : () -> Unit,
) {
    TopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        navigationIcon = {
            var onBack : () -> Unit
            if (itineraryDetailsVisible) {
                onBack = itineraryDetailBack
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.arrow_left), contentDescription = stringResource(R.string.back))
                }
            }
        },
    )
}