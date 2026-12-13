package com.example.mobile_dev_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.ImageLoader
import com.example.mobile_dev_project.ui.DestinationsViewModel
import com.example.mobile_dev_project.ui.screens.NavScreen
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.mobile_dev_project.ui.tts.TtsViewModel
import kotlin.getValue
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale
import com.example.mobile_dev_project.data.repo.AppSettings
import com.example.mobile_dev_project.ui.SettingsViewModel


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var imageLoader: ImageLoader
    private val ttsViewModel: TtsViewModel by viewModels()
    private val destinationViewModel: DestinationsViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileDevProjectTheme {
                val state by destinationViewModel.uiState.collectAsStateWithLifecycle()

                val ttsUiState by ttsViewModel.uiState.collectAsStateWithLifecycle()
                LifecycleResumeEffect(ttsViewModel) {
                    onPauseOrDispose { ttsViewModel.stop() }
                }

                val settingsViewModel: SettingsViewModel = viewModel()
                val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
                val settingsError by settingsViewModel.error.collectAsStateWithLifecycle()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavScreen(

                        ttsViewModel = ttsViewModel,
                        uiState = state.copy( settings = settings ?: AppSettings()),
                        onDestSelected = destinationViewModel::onDestinationSelected,
                        onAttractionSelected = destinationViewModel::onAttractionSelected,
                        onClearAttractionSelection = destinationViewModel::clearAttractionSelection,
                        onClearDestinationSelection = destinationViewModel::resetSelections,
                        onItinerarySelected = destinationViewModel::onSelectItinerary,
                        onCreateItinerary = destinationViewModel::onCreateItinerary,
                        onDeleteItinerary = destinationViewModel::onDeleteItinerary,
                        onRenameItinerary = destinationViewModel::onRenameItinerary,
                        onRemoveAttraction = destinationViewModel::onRemoveAttraction,
                        onAddAttraction = destinationViewModel::onAddAttraction,
                        modifier = Modifier.padding(innerPadding),
                        toggleFav = destinationViewModel::toggleFav,
                        isFav = destinationViewModel::isFav,
                        setup = destinationViewModel::setup,
                        findWeather = destinationViewModel::findWeather,
                        imageLoader = imageLoader,
                        findForecast = destinationViewModel::findForecast,
                        onSearchDestination = destinationViewModel::searchDestination,
                        onConfirmResolvedPLace = destinationViewModel::searchAttractions,
                        fetchAttractionDetails = destinationViewModel::fetchAttractionDetails,
                        ttsUiState = ttsUiState,
                        settings = settings,
                        settingsError = settingsError,
                        setCelsius = settingsViewModel::setCels,
                        showCategories = settingsViewModel::showCat,
                    )
                }
            }
        }
    }
}