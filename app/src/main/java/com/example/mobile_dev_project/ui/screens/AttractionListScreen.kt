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
import com.example.mobile_dev_project.data.model.*
import com.example.mobile_dev_project.ui.tts.SpeechToggle
import com.example.mobile_dev_project.ui.tts.TtsViewModel

@Composable
fun AttractionListScreen(
    title: String,
    attractions: List<Attraction>,
    selectedId: String?,
    onAttractionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    status: Status, //the loading status (e.g. for if the attractions have not been loaded yet)
    setup: () -> Unit,
    ttsViewModel : TtsViewModel,
    favoriteAttractionIds: Set<String>,
    showCategories: Boolean = true,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.attractions_in, title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        SpeechToggle(
            ttsViewModel,
            text = stringResource(R.string.attractions_in, title),
        )
        if (status != Status.DONE_OR_NOT_LOADING)
            Text(stringResource(status.textId),
                style = MaterialTheme.typography.headlineSmall)
        else if (attractions.isEmpty())
            Text(stringResource(R.string.empty_attractions_list),
                style = MaterialTheme.typography.headlineSmall)
        if (status == Status.ERROR)
            Button(setup) {
                Text(stringResource(R.string.try_again),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center)
            }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(attractions, key = Attraction::id) { attraction ->
                val isSelected = attraction.id == selectedId
                Surface(
                    onClick = {
                        onAttractionClick(attraction.id)
                              },
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth().semantics { selected = isSelected },
                    tonalElevation = 1.dp,
                ) {
                    Column(
                        Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(attraction.name, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                        SpeechToggle(
                            ttsViewModel,
                            text = attraction.name,
                        )
                        Text(
                            text = stringResource(
                                if (attraction.id in favoriteAttractionIds)
                                    R.string.favorited
                                else
                                    R.string.not_favorited
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                        if (showCategories) {


                            val category = attraction.remoteCategory ?: attraction.categories.joinToString { it.name }
                            Text(
                                text = stringResource(
                                    R.string.categories,
                                    category
                                ),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            SpeechToggle(
                                ttsViewModel,
                                stringResource(
                                    R.string.categories,
                                    category
                                ),
                            )
                        }
                        Image(
                            painter = painterResource(attraction.imageRes),
                            contentDescription = null,
                        )
                        if (isSelected) Text(stringResource(R.string.selected_text), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}


