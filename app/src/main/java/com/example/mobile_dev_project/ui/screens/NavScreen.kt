package com.example.mobile_dev_project.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import coil3.ImageLoader
import com.example.mobile_dev_project.R
import com.example.mobile_dev_project.data.model.Attraction
import com.example.mobile_dev_project.data.model.Coordinates
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.data.model.Task
import com.example.mobile_dev_project.data.repo.AppSettings
import com.example.mobile_dev_project.ui.DestinationUiState
import com.example.mobile_dev_project.ui.tts.TtsUiState
import com.example.mobile_dev_project.ui.tts.TtsViewModel

private enum class NavDest(val label: Int, val icon: Int) {
    Catalogue(R.string.catalogue, R.drawable.list_box),
    About(R.string.about, R.drawable.information),
    Itineraries(R.string.itineraries_label, R.drawable.route_24px),
    Favorites(R.string.favorites, R.drawable.star_circle),
    Settings(R.string.settings, R.drawable.gear)
}

@Composable
fun NavScreen(
    uiState: DestinationUiState,
    ttsViewModel: TtsViewModel,
    ttsUiState: TtsUiState,
    onDestSelected: (String) -> Unit,
    onAttractionSelected: (String) -> Unit,
    onClearAttractionSelection: () -> Unit,
    onClearDestinationSelection: () -> Unit,
    onItinerarySelected: (String) -> Unit,
    onCreateItinerary: (String) -> Unit,
    onRenameItinerary: (String, String) -> Unit,
    onDeleteItinerary: (String) -> Unit,
    onRemoveAttraction: (String,String) -> Unit,
    onAddAttraction: (String,String) -> Unit,
    modifier: Modifier = Modifier,
    isFav: (String) -> Boolean,
    toggleFav: (String) -> Unit,
    setup: () -> Unit,
    findWeather : (Coordinates) -> Unit,
    imageLoader: ImageLoader,
    findForecast : (Coordinates) -> Unit,
    onSearchDestination: (String, String?) -> Unit,
    onConfirmResolvedPLace: (Double,Double) -> Unit,
    fetchAttractionDetails: (String) -> Unit,
    settings: AppSettings?,
    settingsError: Int?,
    setCelsius: (Boolean) -> Unit,
    showCategories: (Boolean) -> Unit,
) {
    var destination by rememberSaveable { mutableStateOf(NavDest.Catalogue) }
    val showManyPanes = currentWindowAdaptiveInfoV2().windowSizeClass.isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)
    var showDestDetail by rememberSaveable { mutableStateOf(false) }
    var showAttractionDetail by rememberSaveable { mutableStateOf(false) }
    var showItineraryDetail by rememberSaveable { mutableStateOf(false) }

    // Check which detail screens are currently visible in compact mode.
    val compactAttractionVisible = !showManyPanes &&
        showAttractionDetail &&
            (uiState.selectedAttraction != null || uiState.selectedApiAttractionXid != null)

    val compactDestinationVisible = !showManyPanes &&
        showDestDetail &&
            (uiState.selectedDestination != null || uiState.foundDestination != null)

    //stop text to speech when navigating
    LaunchedEffect(compactAttractionVisible, compactDestinationVisible, destination)
    {
        ttsViewModel.stop()
    }

    BackHandler(
        enabled = destination != NavDest.Catalogue ||
            compactAttractionVisible ||
            compactDestinationVisible ||
            (showManyPanes && (uiState.selectedAttraction != null || uiState.selectedApiAttractionXid != null)) ||
            (showManyPanes && (uiState.selectedDestination != null || uiState.foundDestination != null))
    ) {
        if (destination != NavDest.Catalogue) {
            destination = NavDest.Catalogue
        } else if (showManyPanes) {
            // In expanded mode, clear the current selection one level at a time.
            if (uiState.selectedAttraction != null) {
                onClearAttractionSelection()
                showAttractionDetail = false
            } else if (uiState.selectedDestination != null) {
                onClearDestinationSelection()
                showDestDetail = false
                showAttractionDetail = false
            }
        } else if (compactAttractionVisible) {
            // Return from attraction details to the attraction list.
            showAttractionDetail = false
        } else if (compactDestinationVisible) {
            // Return from the attraction list to destinations.
            showDestDetail = false
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            NavDest.entries
                .forEach { entry ->
                    item(
                        icon = { Icon(painterResource(entry.icon), contentDescription = null) },
                        label = { Text(stringResource(entry.label)) },
                        selected = destination == entry,
                        onClick = { destination = entry },
                    )
                }
        },
    ) {
        Column(Modifier.fillMaxSize().padding(0.dp, 40.dp)) {
            Errors(ttsUiState)
            when (destination) {
                NavDest.Catalogue -> {
                    NavPanes(
                        uiState = uiState,
                        onDestSelected = { id ->
                            onDestSelected(id)
                            showDestDetail = true
                            showAttractionDetail = false
                        },
                        onAttractionSelected = { id ->
                            onAttractionSelected(id)
                            showDestDetail = true
                            showAttractionDetail = true
                        },
                        modifier = modifier,
                        showManyPanes = showManyPanes,
                        showDestDetail = showDestDetail,
                        showAttractionDetail = showAttractionDetail,
                        setShowDestDetail = { value -> showDestDetail = value},
                        setShowAttractionDetail = { value -> showAttractionDetail = value},
                        onAddAttraction = onAddAttraction,
                        isFav = isFav,
                        toggleFav = toggleFav,
                        setup = setup,
                        findWeather = findWeather,
                        imageLoader = imageLoader,
                        findForecast = findForecast,
                        ttsViewModel = ttsViewModel,
                        onSearchDestination = onSearchDestination,
                        onConfirmResolvedPLace = { lat, lon ->
                            showDestDetail = true
                            showAttractionDetail = false
                            onConfirmResolvedPLace(lat,lon) },
                        fetchAttractionDetails = { xid ->
                            showDestDetail = true
                            showAttractionDetail = true
                            fetchAttractionDetails(xid)}
                        )
                }
                NavDest.About -> Scaffold { padding ->
                    Column(Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.about), style = MaterialTheme.typography.headlineMedium)
                        Text(stringResource(R.string.about_text), style = MaterialTheme.typography.bodyLarge)
                    }
                }
                NavDest.Itineraries -> ItinerariesScreen(
                    uiState = uiState,
                    onItinerarySelected = onItinerarySelected,
                    onCreateItinerary = onCreateItinerary,
                    onRenameItinerary = onRenameItinerary,
                    onDeleteItinerary = onDeleteItinerary,
                    onRemoveAttraction = onRemoveAttraction,
                    showManyPanes = showManyPanes,
                    showItineraryDetail = showItineraryDetail,
                    setShowItineraryDetail = { value -> showItineraryDetail = value},
                )
                NavDest.Favorites -> Scaffold { padding ->
                    FavoritesScreen(
                        attractions = uiState.favoriteAttractions,
                        selectedId = uiState.selectedAttractionId,
                        onAttractionClick = { id ->
                            onAttractionSelected(id)
                            showAttractionDetail = true
                            showDestDetail = true
                            destination = NavDest.Catalogue
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(24.dp),
                        status = uiState.loadings[Task.SETUP]!!,
                        setup = setup,
                        ttsViewModel = ttsViewModel,
                        showCategories = uiState.settings.showCategories,
                    )
                }
                NavDest.Settings -> SettingsScreen(
                    settings = settings,
                    error = settingsError,
                    setCelsius = setCelsius,
                    showCategories = showCategories,
                    back = { destination = NavDest.Catalogue }
                )
            }
        }
    }
}

@Composable
fun NavPanes(
    uiState: DestinationUiState,
    onDestSelected: (String) -> Unit,
    onAttractionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    showManyPanes : Boolean,
    showDestDetail : Boolean,
    showAttractionDetail : Boolean,
    setShowDestDetail: (Boolean) -> Unit,
    setShowAttractionDetail: (Boolean) -> Unit,
    onAddAttraction: (String,String) -> Unit,
    isFav: (String) -> Boolean,
    toggleFav: (String) -> Unit,
    setup : () -> Unit,
    findWeather : (Coordinates) -> Unit,
    imageLoader: ImageLoader,
    findForecast : (Coordinates) -> Unit,
    ttsViewModel : TtsViewModel,
    onSearchDestination: (String, String?) -> Unit,
    onConfirmResolvedPLace: (Double, Double) -> Unit,
    fetchAttractionDetails: (String) -> Unit
    ) {
    Box(modifier = modifier) {
        if (showManyPanes) {
            MultiPaneNavScreen(
                uiState = uiState,
                onDestSelected = onDestSelected,
                onAttractionSelected = onAttractionSelected,
                onAddAttraction = onAddAttraction,
                isFav = isFav,
                toggleFav = toggleFav,
                setup = setup,
                findWeather = findWeather,
                imageLoader = imageLoader,
                findForecast = findForecast,
                onSearchDestination = onSearchDestination,
                onConfirmResolvedPLace = onConfirmResolvedPLace,
                fetchAttractionDetails = fetchAttractionDetails,
                ttsViewModel = ttsViewModel,
                )
        }
        else {
            SinglePaneNavScreen(
                uiState = uiState,
                onDestSelected = onDestSelected,
                onAttractionSelected = onAttractionSelected,
                onAddAttraction = onAddAttraction,
                setShowDestDetail = setShowDestDetail,
                setShowAttractionDetail = setShowAttractionDetail,
                showDestDetail = showDestDetail,
                showAttractionDetail = showAttractionDetail,
                isFav = isFav,
                toggleFav = toggleFav,
                setup = setup,
                findWeather = findWeather,
                imageLoader = imageLoader,
                findForecast = findForecast,
                onSearchDestination = onSearchDestination,
                onConfirmResolvedPLace = onConfirmResolvedPLace,
                fetchAttractionDetails = fetchAttractionDetails,
                ttsViewModel = ttsViewModel,
                )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackBar(
    attractionDetailVisible : Boolean,
    destDetailVisible : Boolean,
    attractionDetailBack : () -> Unit,
    destDetailBack : () -> Unit,
) {
    TopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        navigationIcon = {
            var onBack : () -> Unit = {}
            if (attractionDetailVisible) onBack = attractionDetailBack
            else if (destDetailVisible) onBack = destDetailBack

            if (attractionDetailVisible || destDetailVisible) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.arrow_left), contentDescription = stringResource(R.string.back))
                }
            }
        },
    )
}

@Composable
private fun SinglePaneNavScreen(
    uiState: DestinationUiState,
    onDestSelected: (String) -> Unit,
    onAttractionSelected: (String) -> Unit,
    setShowDestDetail: (Boolean) -> Unit,
    setShowAttractionDetail: (Boolean) -> Unit,
    showDestDetail : Boolean,
    showAttractionDetail : Boolean,
    onAddAttraction: (String,String) -> Unit,
    isFav: (String) -> Boolean,
    toggleFav: (String) -> Unit,
    setup : () -> Unit,
    findWeather : (Coordinates) -> Unit,
    imageLoader: ImageLoader,
    findForecast : (Coordinates) -> Unit,
    onSearchDestination: (String, String?) -> Unit,
    onConfirmResolvedPLace: (Double, Double) -> Unit,
    fetchAttractionDetails: (String) -> Unit,
    ttsViewModel : TtsViewModel,
    ) {
    val destDetailVisible = showDestDetail && (uiState.selectedDestination != null || uiState.foundDestination != null)
    val attractionDetailVisible = showAttractionDetail && (uiState.selectedAttraction != null || uiState.selectedApiAttractionXid != null)

    Scaffold(topBar = {
        BackBar(attractionDetailVisible,
            destDetailVisible,
            { setShowAttractionDetail(false) },
            {  setShowDestDetail(false) })
    }) { padding ->
        Panes(
            padding,
            attractionDetailVisible = attractionDetailVisible,
            destDetailVisible = destDetailVisible,
            uiState = uiState,
            onDestSelected = { id ->
                onDestSelected(id)
                setShowDestDetail(true)
            },
            onAttractionSelected = { id ->
                onAttractionSelected(id)
                setShowAttractionDetail(true)
            },
            onAddAttraction = onAddAttraction,
            isFav = isFav,
            toggleFav = toggleFav,
            setup = setup,
            findWeather = findWeather,
            imageLoader = imageLoader,
            findForecast = findForecast,
            onSearchDestination = onSearchDestination,
            onConfirmResolvedPLace = onConfirmResolvedPLace,
            fetchAttractionDetails = fetchAttractionDetails,
            ttsViewModel = ttsViewModel,
            )
    }
}

@Composable
private fun Panes(
    padding : PaddingValues,
    attractionDetailVisible : Boolean,
    destDetailVisible : Boolean,
    uiState: DestinationUiState,
    onDestSelected: (String) -> Unit,
    onAttractionSelected: (String) -> Unit,
    onAddAttraction: (String,String) -> Unit,
    isFav: (String) -> Boolean,
    toggleFav: (String) -> Unit,
    setup : () -> Unit,
    findWeather : (Coordinates) -> Unit,
    imageLoader: ImageLoader,
    findForecast : (Coordinates) -> Unit,
    onSearchDestination: (String, String?) -> Unit,
    onConfirmResolvedPLace: (Double, Double) -> Unit,
    fetchAttractionDetails: (String) -> Unit,
    ttsViewModel : TtsViewModel,
)
{
    if (attractionDetailVisible) {
        if(uiState.selectedApiAttractionXid != null){
            ApiAttractionDetailScreen(
                uiState.selectedApiAttraction,
                destinationName = uiState.foundDestination?.name ?: stringResource(R.string.destination_unavailable),
                destinationCountry = uiState.foundDestination?.country ?: stringResource(R.string.country_unavailable),
                itineraries = uiState.itineraries,
                onAddAttraction = onAddAttraction,
                modifier = Modifier.fillMaxSize().padding(padding),
                isFav = isFav(uiState.selectedApiAttractionXid),
                toggleFav = { toggleFav(uiState.selectedApiAttractionXid) },
                imageLoader = imageLoader,
                toggleStatus = uiState.loadings[Task.TOGGLE_FAV]!!,
                fetchAttractionDetails = fetchAttractionDetails,
                uiState = uiState,
            )
        }
        else if(uiState.selectedAttraction != null){
            AttractionDetailScreen(
                uiState.selectedAttraction,
                destinationName = uiState.selectedDestination?.name ?: stringResource(R.string.destination_unavailable),
                destinationCountry = uiState.selectedDestination?.country ?: stringResource(R.string.country_unavailable),
                itineraries = uiState.itineraries,
                onAddAttraction = onAddAttraction,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                isFav = isFav(uiState.selectedAttraction.id),
                toggleFav = { toggleFav(uiState.selectedAttraction.id) },
            toggleStatus = uiState.loadings[Task.TOGGLE_FAV]!!,
            ttsViewModel = ttsViewModel,
            )
        }
    } else if (destDetailVisible) {
        val destName = uiState.selectedDestination?.name ?: uiState.foundDestination?.name ?: ""
        DestinationDetailScreen(
            name = destName,
            attractions = uiState.destinationAttractions,
            selectedId = uiState.selectedAttractionId,
            onAttractionClick = onAttractionSelected,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            status = Status.DONE_OR_NOT_LOADING,
            setup = setup,
            uiState = uiState,
            findWeather = findWeather,
            imageLoader = imageLoader,
            findForecast = findForecast,
            apiAttractions = uiState.foundAttractions,
            selectedXid = uiState.selectedApiAttractionXid,
            fetchAttractionDetails = fetchAttractionDetails,
            onConfirmDestination = onConfirmResolvedPLace,
            ttsViewModel = ttsViewModel,
        )
    } else {
        DestinationsScreen(
            uiState = uiState,
            destinations = uiState.destinations,
            selectedDestId = uiState.selectedDestinationId,
            onDestSelected = onDestSelected,
            onSearchDestination = onSearchDestination,
            resolvedPlace = uiState.foundDestination,
            onConfirmResolvedPlace = onConfirmResolvedPLace,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        )
    }
}

@Composable
private fun MultiPaneNavScreen(
    uiState: DestinationUiState,
    onDestSelected: (String) -> Unit,
    onAttractionSelected: (String) -> Unit,
    onAddAttraction: (String,String) -> Unit,
    isFav: (String) -> Boolean,
    toggleFav: (String) -> Unit,
    setup : () -> Unit,
    findWeather : (Coordinates) -> Unit,
    imageLoader: ImageLoader,
    findForecast : (Coordinates) -> Unit,
    onSearchDestination: (String, String?) -> Unit,
    onConfirmResolvedPLace: (Double, Double) -> Unit,
    fetchAttractionDetails: (String) -> Unit,
    ttsViewModel : TtsViewModel,
    ) {
    Row()
    {
        DestinationsScreen(
            uiState = uiState,
            destinations = uiState.destinations,
            selectedDestId = uiState.selectedDestinationId,
            onDestSelected = onDestSelected,
            onSearchDestination = onSearchDestination,
            resolvedPlace = uiState.foundDestination,
            onConfirmResolvedPlace = onConfirmResolvedPLace,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        VerticalDivider(Modifier.fillMaxHeight(), thickness = 5.dp)
        Box(Modifier.weight(1f)) {
            val destName = uiState.selectedDestination?.name ?: uiState.foundDestination?.name ?: ""
            if (uiState.selectedDestination != null || uiState.foundDestination != null || !uiState.foundAttractions.isEmpty()) {
                DestinationDetailScreen(
                    name = destName,
                    attractions = uiState.destinationAttractions,
                    selectedId = uiState.selectedAttractionId,
                    onAttractionClick = onAttractionSelected,
                    modifier = Modifier.fillMaxSize(),
                    status = Status.DONE_OR_NOT_LOADING,
                    setup = setup,
                    findWeather = findWeather,
                    uiState = uiState,
                    imageLoader = imageLoader,
                    findForecast = findForecast,
                    ttsViewModel = ttsViewModel,
                    apiAttractions = uiState.foundAttractions,
                    selectedXid = uiState.selectedApiAttractionXid,
                    fetchAttractionDetails = fetchAttractionDetails,
                    onConfirmDestination = onConfirmResolvedPLace
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.select_a_destination), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        VerticalDivider(Modifier.fillMaxHeight(), thickness = 5.dp)
        Box(Modifier.weight(1f)) {
            if (uiState.selectedAttraction != null) {
                AttractionDetailScreen(
                    uiState.selectedAttraction,
                    destinationName = uiState.selectedDestination?.name ?: stringResource(R.string.destination_unavailable),
                    destinationCountry = uiState.selectedDestination?.country ?: stringResource(R.string.country_unavailable),
                    itineraries = uiState.itineraries,
                    onAddAttraction = onAddAttraction,
                    modifier = Modifier.fillMaxSize(),
                    isFav = isFav(uiState.selectedAttraction.id),
                    toggleFav = { toggleFav(uiState.selectedAttraction.id) },
                    toggleStatus = uiState.loadings[Task.TOGGLE_FAV]!!,
                    ttsViewModel = ttsViewModel,
                )
            }
            else if(uiState.selectedApiAttractionXid != null){
                ApiAttractionDetailScreen(
                    uiState.selectedApiAttraction,
                    destinationName = uiState.foundDestination?.name ?: stringResource(R.string.destination_unavailable),
                    destinationCountry = uiState.foundDestination?.country ?: stringResource(R.string.country_unavailable),
                    itineraries = uiState.itineraries,
                    onAddAttraction = onAddAttraction,
                    modifier = Modifier.fillMaxSize(),
                    isFav = isFav(uiState.selectedApiAttractionXid),
                    toggleFav = { toggleFav(uiState.selectedApiAttractionXid) },
                    imageLoader = imageLoader,
                    toggleStatus = uiState.loadings[Task.TOGGLE_FAV]!!,
                    uiState = uiState,
                    fetchAttractionDetails = fetchAttractionDetails
                )
            }else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.select_an_attraction), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
