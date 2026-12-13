package com.example.mobile_dev_project

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.AndroidJUnitRunner
import androidx.test.espresso.Espresso
import com.example.mobile_dev_project.data.local.AppDatabase
import com.example.mobile_dev_project.data.remote.*
import com.example.mobile_dev_project.data.repo.*
import com.example.mobile_dev_project.data.source.*
import com.example.mobile_dev_project.di.*
import dagger.hilt.android.testing.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.*
import org.junit.Assert.*
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

// Adapted from the teacher's networking-storage example
// with ChatGPT assistance.
class SettingsRepositoryTest {

    @get:Rule val folder = TemporaryFolder()

    @Test
    fun settingsPersistence() = runTest {
        val file = File(folder.root, "test.preferences_pb")
        var job = SupervisorJob()
        var scope = CoroutineScope(job + Dispatchers.IO)

        try {
            var repository = SettingsRepository(
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = { file }
                )
            )

            assertEquals(AppSettings(), repository.settings.first())

            repository.setSetCelsius(false)
            repository.setShowCategories(false)

            val expected = AppSettings(false, false)

            assertEquals(expected, repository.settings.first())

            job.cancelAndJoin()
            job = SupervisorJob()
            scope = CoroutineScope(job + Dispatchers.IO)

            repository = SettingsRepository(
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = { file }
                )
            )

            assertEquals(expected, repository.settings.first())
        } finally {
            job.cancelAndJoin()
        }
    }
}

class HiltTestRunner : AndroidJUnitRunner() {
    override fun newApplication(
        cl: ClassLoader?,
        className: String?,
        context: Context?
    ): Application {
        return super.newApplication(
            cl,
            HiltTestApplication::class.java.name,
            context
        )
    }
}

// Controlled responses for testing without live API calls.
class FakePlacesApi : PlacesApi {

    private val attraction = AttractionDto(
        xid = "museum",
        name = "Lisbon Museum",
        point = PointDto(38.72, -9.14),
        wikipedia_extracts = ExtractDto("A museum in Lisbon"),
        kinds = "museums"
    )

    override suspend fun resolveName(
        name: String,
        key: String,
        country: String?
    ): PlaceDto {
        return PlaceDto("Lisbon", "Portugal", 38.72, -9.14)
    }

    override suspend fun getAttractionsAround(
        lat: Double,
        lon: Double,
        key: String,
        radius: Int,
        limit: Int,
        format: String
    ): List<AttractionDto> {
        return listOf(attraction)
    }

    override suspend fun getAttractionByXID(
        xid: String,
        key: String
    ): AttractionDto {
        require(xid == attraction.xid)
        return attraction
    }
}

class FakeWeatherApi : WeatherApi {

    override suspend fun current(
        lat: Double,
        lon: Double,
        key: String,
        units: String
    ): CurrentDto {
        return CurrentDto(MainDto(20.0, 60.0))
    }

    override suspend fun forecast(
        lat: Double,
        lon: Double,
        key: String,
        units: String
    ): ForecastDto {
        return ForecastDto(emptyList(), CityDto(0))
    }
}

// Adapted from our M2 Compose tests with ChatGPT assistance.
@HiltAndroidTest
@UninstallModules(
    PlacesApiModule::class,
    WeatherApiModule::class,
    PlanningDataSourceModule::class,
    DataStoreModule::class
)
@RunWith(AndroidJUnit4::class)
class ComposeNavigationTest {

    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    private val context =
        InstrumentationRegistry.getInstrumentation().targetContext

    private val database = Room.inMemoryDatabaseBuilder(
        context,
        AppDatabase::class.java
    ).build()

    @BindValue
    @JvmField
    val source: PlanningDataSource = RoomPlanningDataSource(database)

    @BindValue
    @JvmField
    val placesApi: PlacesApi = FakePlacesApi()

    @BindValue
    @JvmField
    val weatherApi: WeatherApi = FakeWeatherApi()

    private val job = SupervisorJob()

    private val file = File(
        context.cacheDir,
        "${UUID.randomUUID()}.preferences_pb"
    )

    @BindValue
    @JvmField
    val store: DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            scope = CoroutineScope(job + Dispatchers.IO),
            produceFile = { file }
        )

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hilt.inject()
    }

    @After
    fun cleanup() {
        compose.activityRule.scenario.close()
        database.close()
        runBlocking { job.cancelAndJoin() }
        file.delete()
    }

    private fun waitForText(text: String) {
        compose.waitUntil(timeoutMillis = 10000) {
            compose.onAllNodesWithText(text)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun searchLisbon() {
        compose.onNodeWithText("Search for a destination")
            .performTextInput("Lisbon")

        Espresso.closeSoftKeyboard()

        compose.onNodeWithText("Search").performClick()

        waitForText("Portugal")

        compose.onNodeWithText("Portugal").assertIsDisplayed()

        compose.onNodeWithText("Confirm").performClick()

        waitForText("Lisbon Museum")

        compose.onNodeWithText("Lisbon Museum").performClick()

        waitForText("A museum in Lisbon")
    }

    // Checks that a remote attraction can be saved
    // and reopened from Favorites.
    @Test
    fun remoteFavoriteWorkflow() {
        searchLisbon()

        compose.onNodeWithText("Add Favorite")
            .performScrollTo()
            .performClick()

        waitForText("Remove Favorite")

        compose.onNodeWithText("Remove Favorite")
            .assertIsDisplayed()

        compose.onNodeWithText("Favorites", substring = true)
            .performClick()

        waitForText("Lisbon Museum")

        compose.onNodeWithText("Lisbon Museum").performClick()

        waitForText("A museum in Lisbon")

        compose.onNodeWithText("A museum in Lisbon")
            .performScrollTo()
            .assertIsDisplayed()

        compose.onNodeWithText("Remove Favorite")
            .performScrollTo()
            .assertIsDisplayed()
    }

    // Checks itinerary creation and attraction membership.
    @Test
    fun createItineraryAndModifyMembership() {
        compose.onNodeWithText("Itineraries").performClick()

        waitForText("Itinerary name")

        compose.onNodeWithText("Itinerary name")
            .performTextInput("Test Trip")

        Espresso.closeSoftKeyboard()

        compose.onNode(
            hasText("Create Itinerary") and hasClickAction()
        ).performClick()

        waitForText("Delete Itinerary")

        compose.onNode(
            hasText("Test Trip") and !hasSetTextAction()
        ).assertIsDisplayed()

        compose.onNodeWithText("Catalog").performClick()

        searchLisbon()

        compose.onNodeWithText("Add to Itinerary")
            .performScrollTo()
            .performClick()

        compose.onNode(
            hasText("Test Trip") and !hasSetTextAction()
        ).performClick()

        Espresso.pressBack()

        compose.onNodeWithText("Itineraries").performClick()

        compose.onNode(
            hasText("Test Trip") and !hasSetTextAction()
        ).performClick()

        waitForText("Lisbon Museum")

        compose.onNodeWithText("Lisbon Museum")
            .assertIsDisplayed()

        compose.onNodeWithText("Remove").performClick()

        waitForText("No Attractions Here")

        compose.onNodeWithText("No Attractions Here")
            .assertIsDisplayed()
    }
}