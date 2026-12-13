package com.example.mobile_dev_project.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Attraction
import com.example.mobile_dev_project.data.model.AttractionPreview
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.data.model.Task
import com.example.mobile_dev_project.ui.DestinationUiState

@Composable
fun AttractionPreviewList(
    uiState: DestinationUiState,
    title: String,
    attractions: List<AttractionPreview>,
    selectedXid: String?,
    onAttractionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    setup: () -> Unit,
    onConfirmDestination: (Double,Double) -> Unit,
    showCategories: Boolean = true,
) {
    Column(modifier = modifier) {
        if(attractions.isNotEmpty()) {
            Text(
                text = stringResource(R.string.attractions_in, title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(attractions, key = AttractionPreview::xid) { attraction ->
                    val isSelected = attraction.xid == selectedXid
                    Surface(
                        onClick = {
                            onAttractionClick(attraction.xid)
                        },
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth().semantics { selected = isSelected },
                        tonalElevation = 1.dp,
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
                                        attraction.category
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            // The API request for attractions in a destination does not return a preview image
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