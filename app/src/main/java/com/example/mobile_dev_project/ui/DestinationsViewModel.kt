package com.example.mobile_dev_project.ui

import androidx.lifecycle.ViewModel
import com.example.mobile_dev_project.data.repo.DestinationRepository
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.BuildConfig
import com.example.mobile_dev_project.data.model.Weather
import com.example.mobile_dev_project.data.model.Attraction
import com.example.mobile_dev_project.data.model.AttractionPreview
import com.example.mobile_dev_project.data.model.Coordinates
import com.example.mobile_dev_project.data.model.Destination
import com.example.mobile_dev_project.data.model.Forecast
import com.example.mobile_dev_project.data.model.Itinerary
import com.example.mobile_dev_project.data.model.ResolvedPlace
import com.example.mobile_dev_project.data.repo.ItineraryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.data.model.Task
import com.example.mobile_dev_project.data.remote.PlacesApi
import com.example.mobile_dev_project.data.remote.WeatherApi
import com.example.mobile_dev_project.data.remote.toEntity
import com.example.mobile_dev_project.data.remote.toModel
import com.example.mobile_dev_project.data.remote.toPreview
import com.example.mobile_dev_project.data.repo.FavoritesRepository
import com.example.mobile_dev_project.data.repo.SavedPlacesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class DestinationsViewModel @Inject constructor(
    private val destRepo: DestinationRepository,
    private val favRepo: FavoritesRepository,
    private val itineraryRepo: ItineraryRepository,
    private val savedPlacesRepo: SavedPlacesRepository,
    private val weatherApi: WeatherApi,
    private val placesApi: PlacesApi,
) : ViewModel() {
    private val destinations = destRepo.getDestinations()
    private var loadings: MutableMap<Task, Status> = mutableMapOf(
        Task.SETUP to Status.DONE_OR_NOT_LOADING,
        Task.TOGGLE_FAV to Status.DONE_OR_NOT_LOADING,
        Task.ITINERARY_LOAD to Status.LOADING,
        Task.FETCH_WEATHER to Status.DONE_OR_NOT_LOADING,
        Task.FETCH_FORECAST to Status.DONE_OR_NOT_LOADING,
        Task.SEARCH_DESTINATION to Status.DONE_OR_NOT_LOADING,
        Task.FETCH_ATTRACTION_DETAILS to Status.DONE_OR_NOT_LOADING,
        Task.SEARCH_ATTRACTIONS to Status.DONE_OR_NOT_LOADING,
    )
    var currentWeather : Weather? = null
    var forecast : Forecast? = null
    var foundDestination : ResolvedPlace? = null
    var foundAttractions : List<AttractionPreview> = emptyList()
    var foundAttractionXid : String? = null
    var foundAttractionDetails : AttractionPreview? = null
    private var favoriteAttractionIds : Set<String> = setOf()
    private var selectedDestination : Destination? = null
    private var destinationAttractions: List<Attraction> = listOf()
    private var selectedAttraction : Attraction? = null
    private var setupJob: Job? = null
    private var toggleFavJob: Job? = null
    private var itineraries : List<Itinerary> = emptyList()
    private var selectedItineraryId : String? = null
    private var fetchJob: Job? = null
    private var fetchWeatherJob: Job? = null
    private var fetchForecastJob: Job? = null
    private var searchDestinationJob: Job? = null
    private var searchAttractionsJob: Job? = null
    private var fetchAttractionDetailsJob: Job? = null
    private var createItineraryJob: Job? = null
    private var renameItineraryJob: Job? = null
    private var deleteItineraryJob: Job? = null
    private var addItineraryAttractionJob: Job? = null
    private var removeItineraryAttractionJob: Job? = null
    private var savedAttractions: List<Attraction> = emptyList()
    private var savedDestinations: List<Destination> = emptyList()
    private val _uiState = MutableStateFlow(produceUiState())
    private var weatherKey : String? = null
    private var placesKey : String? = null
    private var invalidDestinationName = false
    private var destinationNotFound = false
    private var invalidRadiusCoordinates = false

    val uiState: StateFlow<DestinationUiState> get() = _uiState.asStateFlow()


    init {
        setup()
        fetchItineraries()
        observeSavedPlaces()
    }

    private fun setWeatherKey() {
        if (weatherKey == null) {
            weatherKey = BuildConfig.OPENWEATHERMAP_API_KEY
            require(weatherKey?.isNotBlank() == true) {
                "Configure keys in local.properties."
            }
        }
    }

    private fun setPlacesKey() {
        if (placesKey == null) {
            placesKey = BuildConfig.OPENTRIPMAP_API_KEY
            require(placesKey?.isNotBlank() == true) {
                "Configure keys in local.properties."
            }
        }
    }

    //when the db is implemented, I believe this will be susceptible to throw db errors
    private suspend fun setFavorites() {
        favRepo.observeFavoriteAttractionIds().collect {
            favoriteAttractionIds = it
            setLoadings(Task.SETUP, Status.DONE_OR_NOT_LOADING)
        }
    }

    fun getFavoriteAttractions() : List<Attraction> = savedAttractions.filter { it.id in favoriteAttractionIds }

    fun setup() {
        setupJob = viewModelScope.launch {
            try {
                setLoadings(Task.SETUP, Status.LOADING)
                setFavorites()
            } catch (cancelled: CancellationException) {
                setLoadings(Task.SETUP, Status.DONE_OR_NOT_LOADING)
                throw cancelled
            } catch (_: Exception) {
                setLoadings(Task.SETUP, Status.ERROR)
            }
        }
    }

    fun onDestinationSelected(id: String) {
        if (destinations.any { it.id == id }) {
            selectedDestination = destinations.find { it.id == id }
            destinationAttractions = destRepo.getAttractions(id)
            setLoadings(Task.SEARCH_ATTRACTIONS, Status.DONE_OR_NOT_LOADING)
            selectedAttraction = null
            foundAttractions = emptyList()
            foundAttractionXid = null
            foundAttractionDetails = null
            currentWeather = null
            forecast = null
            _uiState.value = produceUiState()
        }
    }
    fun isFav(id: String) : Boolean = favoriteAttractionIds.any { it == id }

    fun findWeather(coords: Coordinates)  {
        fetchWeatherJob = viewModelScope.launch {
            try {
                setLoadings(Task.FETCH_WEATHER, Status.LOADING)
                setWeatherKey()
                currentWeather = weatherApi.current(coords.latitude, coords.longitude, weatherKey!!).toEntity()
                setLoadings(Task.FETCH_WEATHER, Status.DONE_OR_NOT_LOADING)
            } catch (cancelled: CancellationException) {
                setLoadings(Task.FETCH_WEATHER, Status.DONE_OR_NOT_LOADING)
                throw cancelled
            } catch (_: Exception) {
                setLoadings(Task.FETCH_WEATHER, Status.ERROR)
            }
        }
    }

    fun findForecast(coords: Coordinates)  {
        fetchForecastJob = viewModelScope.launch {
            try {
                setLoadings(Task.FETCH_FORECAST, Status.LOADING)
                setWeatherKey()
                forecast = weatherApi.forecast(coords.latitude, coords.longitude, weatherKey!!).toEntity()
                setLoadings(Task.FETCH_FORECAST, Status.DONE_OR_NOT_LOADING)
            } catch (cancelled: CancellationException) {
                setLoadings(Task.FETCH_FORECAST, Status.DONE_OR_NOT_LOADING)
                throw cancelled
            } catch (_: Exception) {
                setLoadings(Task.FETCH_FORECAST, Status.ERROR)
            }
        }
    }
    fun searchDestination(name: String, country: String? = null)  {
        invalidDestinationName = false
        destinationNotFound = false
        var code = country
        if(country == ""){
            code = null
        }
        searchDestinationJob = viewModelScope.launch {
            if(name != "") {
                try {
                    resetSelections()
                    setLoadings(Task.SEARCH_DESTINATION, Status.LOADING)
                    setPlacesKey()
                    foundDestination = placesApi.resolveName(name, placesKey!!, code).toModel()
                    setLoadings(Task.SEARCH_DESTINATION, Status.DONE_OR_NOT_LOADING)
                } catch (cancelled: CancellationException) {
                    setLoadings(Task.SEARCH_DESTINATION, Status.DONE_OR_NOT_LOADING)
                    throw cancelled
                } catch (_: Exception) {
                    destinationNotFound = true
                    setLoadings(Task.SEARCH_DESTINATION, Status.ERROR)
                }
            }
            else{
                invalidDestinationName = true
                produceUiState()
            }
        }
    }
    fun searchAttractions(lat: Double, lon: Double)  {
        invalidRadiusCoordinates = false
        searchAttractionsJob = viewModelScope.launch {
            if ((lat > -90 && lat < 90) && (lon > -180 && lon < 180)) {
                try {
                    selectedDestination = null
                    destinationAttractions = emptyList()
                    currentWeather = null
                    forecast = null
                    selectedAttraction = null
                    setLoadings(Task.SEARCH_ATTRACTIONS, Status.LOADING)
                    setPlacesKey()
                    foundAttractions =
                        placesApi.getAttractionsAround(lat, lon, placesKey!!).map { it.toPreview() }
                    setLoadings(Task.SEARCH_ATTRACTIONS, Status.DONE_OR_NOT_LOADING)
                } catch (cancelled: CancellationException) {
                    setLoadings(Task.SEARCH_ATTRACTIONS, Status.DONE_OR_NOT_LOADING)
                    throw cancelled
                } catch (_: Exception) {
                    setLoadings(Task.SEARCH_ATTRACTIONS, Status.ERROR)
                }
            }else {
                invalidRadiusCoordinates = true
                produceUiState()
            }
        }
    }
    fun fetchAttractionDetails(xid: String)  {
        fetchAttractionDetailsJob = viewModelScope.launch {
            try {
                clearAttractionSelection()

                setLoadings(Task.FETCH_ATTRACTION_DETAILS, Status.LOADING)

                // track the destination linked to the attraction
                val place = requireNotNull(foundDestination)
                // track of the requested attraction's id
                foundAttractionXid = xid

                setPlacesKey()

                val attractionDetails = placesApi.getAttractionByXID(xid, placesKey!!).toPreview()

                if (foundDestination == place && foundAttractionXid == xid) {

                    // Check we have the right attraction
                    require(attractionDetails.xid == xid)

                    // Store in repo to give access to favRepo and itinerearyRepo
                    destRepo.registerRemoteAttraction(place, attractionDetails)

                    foundAttractionDetails = attractionDetails
                    selectedAttraction = null

                    setLoadings(Task.FETCH_ATTRACTION_DETAILS, Status.DONE_OR_NOT_LOADING)
                }
            }
            catch (cancelled: CancellationException) {
                setLoadings(Task.FETCH_ATTRACTION_DETAILS, Status.DONE_OR_NOT_LOADING)
                throw cancelled
            }
            catch (_: Exception) {
                setLoadings(Task.FETCH_ATTRACTION_DETAILS, Status.ERROR)
            }
        }
    }
    fun setLoadings(task: Task, status: Status) {
        loadings = loadings.toMutableMap()
        loadings[task] = status
        _uiState.value = produceUiState()
    }

    fun toggleFav(id: String) {
        // If it's saved: remove, if itt isn't: add
        val isFavorite = !isFav(id)

        toggleFavJob = viewModelScope.launch {
            try {
                setLoadings(Task.TOGGLE_FAV, Status.LOADING)
                favRepo.setFavorite(id, isFavorite)
                setLoadings(Task.TOGGLE_FAV, Status.DONE_OR_NOT_LOADING)
            } catch (cancelled: CancellationException) {
                setLoadings(Task.TOGGLE_FAV, Status.DONE_OR_NOT_LOADING)
                throw cancelled
            } catch (_: Exception) {
                setLoadings(Task.TOGGLE_FAV, Status.ERROR)
            }
        }
    }

    fun onAttractionSelected(id: String) {
        foundAttractionXid = null
        foundAttractionDetails = null
        foundDestination = null
        foundAttractions = emptyList()

        selectedAttraction = savedAttractions.find { it.id == id } ?: destRepo.getAttraction(id)

        val destId = selectedAttraction?.destinationId

        if (destId != null) {

            selectedDestination = savedDestinations.find { it.id == destId } ?: destRepo.getDestination(destId)

            if (selectedAttraction?.xid != null) {
                destinationAttractions = savedAttractions.filter {
                    it.destinationId == destId
                }
            }

            else {
                destinationAttractions = destRepo.getAttractions(destId)
            }
        }
        else {
            selectedDestination = null
            destinationAttractions = emptyList()
        }

        currentWeather = null
        forecast = null

        _uiState.value = produceUiState()
    }

    fun resetSelections(){
        selectedDestination = null
        foundDestination = null
        foundAttractions = emptyList()
        destinationAttractions = listOf()
        selectedAttraction = null
        foundAttractionDetails = null
        _uiState.value = produceUiState()
    }

    fun clearAttractionSelection() {
        selectedAttraction = null
        foundAttractionXid = null
        foundAttractionDetails = null
        _uiState.value = produceUiState()
    }

    fun fetchItineraries(){
        fetchJob = viewModelScope.launch {
            try {
                setLoadings(Task.ITINERARY_LOAD, Status.LOADING)
                itineraryRepo.observeItineraries().collect { list ->
                    itineraries = list
                    setLoadings(Task.ITINERARY_LOAD, Status.DONE_OR_NOT_LOADING)
                }
            } catch (cancelled: CancellationException) {
                setLoadings(Task.ITINERARY_LOAD, Status.DONE_OR_NOT_LOADING)
                throw cancelled
            } catch (_: Exception) {
                setLoadings(Task.ITINERARY_LOAD, Status.ERROR)
            }
        }
    }
    fun onSelectItinerary(id:String){
        selectedItineraryId = itineraries.find { it.id == id }?.id
        _uiState.value = produceUiState()
    }
    fun onCreateItinerary(name: String){
        createItineraryJob = viewModelScope.launch {
            try {
                itineraryRepo.create(name)
                _uiState.value = produceUiState()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
            }
        }
    }
    fun onRenameItinerary(id: String, name: String){
        renameItineraryJob = viewModelScope.launch {
            try {
                itineraryRepo.rename(id,name)
                _uiState.value = produceUiState()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
            }
        }
    }
    fun onDeleteItinerary(id: String){
        deleteItineraryJob = viewModelScope.launch {
            try {
                itineraryRepo.delete(id)
                if(id == selectedItineraryId){
                    selectedItineraryId = null
                }
                _uiState.value = produceUiState()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
            }
        }
    }
    fun onAddAttraction(id: String, attractionId: String){
        addItineraryAttractionJob = viewModelScope.launch {
            try {
                itineraryRepo.addAttraction(id, attractionId)
                _uiState.value = produceUiState()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
            }
        }
    }
    fun onRemoveAttraction(id: String, attractionId: String){
        removeItineraryAttractionJob = viewModelScope.launch {
            try {
                itineraryRepo.removeAttraction(id, attractionId)
                _uiState.value = produceUiState()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
            }
        }
    }
    private fun getItineraryAttractions(): List<Attraction> {
        val itinerary = itineraries.find { it.id == selectedItineraryId } ?: return emptyList()

        return savedAttractions.filter { it.id in itinerary.attractionIds }
    }

    private fun observeSavedPlaces() {
        viewModelScope.launch {
            try {
                savedPlacesRepo.observeSavedAttractions().collect {
                    savedAttractions = it
                    _uiState.value = produceUiState()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                setLoadings(Task.SETUP, Status.ERROR)
            }
        }

        viewModelScope.launch {
            try {
                savedPlacesRepo.observeSavedDestinations().collect {
                    savedDestinations = it
                    _uiState.value = produceUiState()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                setLoadings(Task.SETUP, Status.ERROR)
            }
        }
    }

    private fun produceUiState(): DestinationUiState {
        return DestinationUiState(
            destinations = destinations,
            selectedDestination = selectedDestination,
            selectedDestinationId = selectedDestination?.id,
            destinationAttractions = destinationAttractions,
            selectedAttraction = selectedAttraction,
            selectedAttractionId = selectedAttraction?.id,
            itineraries = itineraries,
            itineraryAttractions = getItineraryAttractions(),
            selectedItinerary = itineraries.find { it.id == selectedItineraryId },
            favoriteAttractionIds = favoriteAttractionIds,
            loadings = loadings,
            currentWeather = currentWeather,
            forecast = forecast,
            foundDestination = foundDestination,
            selectedApiAttractionXid = foundAttractionXid,
            foundAttractions = foundAttractions,
            selectedApiAttraction = foundAttractionDetails,
            destinationNotFound = destinationNotFound,
            invalidDestinationName = invalidDestinationName,
            invalidRadiusCoordinates = invalidRadiusCoordinates,
            favoriteAttractions = getFavoriteAttractions(),
        )
    }
}
