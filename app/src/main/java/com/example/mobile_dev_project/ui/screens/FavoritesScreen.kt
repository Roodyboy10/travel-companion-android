package com.example.mobile_dev_project.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.*
import com.example.mobile_dev_project.ui.tts.TtsViewModel

@Composable
fun FavoritesScreen(
    attractions: List<Attraction>,
    selectedId: String?,
    onAttractionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    status: Status, //the loading status (e.g. for if the attractions have not been loaded yet)
    setup: () -> Unit,
    ttsViewModel : TtsViewModel,
    showCategories: Boolean = true,
) {
    AttractionListScreen(
        stringResource(R.string.favorites),
        attractions,
        selectedId,
        onAttractionClick,
        modifier,
        status,
        setup,
        ttsViewModel = ttsViewModel,
        favoriteAttractionIds = attractions.map { it.id }.toSet(),
        showCategories = showCategories,
    )
}


