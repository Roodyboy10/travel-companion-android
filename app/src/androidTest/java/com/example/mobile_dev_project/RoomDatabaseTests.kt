package com.example.mobile_dev_project

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobile_dev_project.data.local.AppDatabase
import com.example.mobile_dev_project.data.local.entity.*
import com.example.mobile_dev_project.data.model.AttractionPreview
import com.example.mobile_dev_project.data.model.Coordinates
import com.example.mobile_dev_project.data.model.ResolvedPlace
import com.example.mobile_dev_project.data.repo.DefaultDestinationRepository
import com.example.mobile_dev_project.data.repo.DefaultFavoritesRepository
import com.example.mobile_dev_project.data.repo.DefaultItineraryRepository
import com.example.mobile_dev_project.data.repo.SavedPlacesRepository
import com.example.mobile_dev_project.data.source.InMemoryDataSource
import com.example.mobile_dev_project.data.source.RoomPlanningDataSource
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Before
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Duration.Companion.milliseconds

// Tests generated with assistance from ChatGPT,
// based on Lecture 21 and M3 Task 11.
@RunWith(AndroidJUnit4::class)
class RoomDatabaseTest {

    private val context =
        InstrumentationRegistry.getInstrumentation().targetContext

    private lateinit var database: AppDatabase
    private val databaseName = "room-test.db"

    private val dest1 = DestinationEntity(
        id = "d1",
        name = "Paris",
        country = "France",
        region = "Ile-de-France",
        coordinates = Coordinates(48.85, 2.35)
    )

    private val dest2 = DestinationEntity(
        id = "d2",
        name = "Rome",
        country = "Italy",
        region = "Lazio",
        coordinates = Coordinates(41.90, 12.49)
    )

    private val att1 = AttractionEntity(
        id = "test1",
        destinationId = "d1",
        xid = "xid:test1",
        name = "Eiffel Tower",
        categories = "HISTORIC",
        description = "A tower in Paris",
        coordinates = Coordinates(48.85, 2.29),
        imageUrl = null
    )

    private val att2 = AttractionEntity(
        id = "test2",
        destinationId = "d2",
        xid = "xid:test2",
        name = "Colosseum",
        categories = "HISTORIC",
        description = "An amphitheatre in Rome",
        coordinates = Coordinates(41.89, 12.49),
        imageUrl = null
    )

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).build()
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    private suspend fun insertTestData() {
        database.destinationDao().insert(dest1)
        database.destinationDao().insert(dest2)
        database.attractionDao().insert(att1)
        database.attractionDao().insert(att2)
    }

    private suspend fun getFavoriteIds(): List<String> =
        database.favoriteDao().observeFavoriteAttractionIds().first()

    private suspend fun getAttractionIds(id: Long): List<String> =
        database.itineraryDao().observeItineraries().first()
            .first { it.itinerary.id == id }
            .attractions.map { it.attractionId }

    // Test 1: Favorites and observable updates.
    @Test
    fun favoritesOperations() = runBlocking {
        insertTestData()
        val dao = database.favoriteDao()

        suspend fun expect(
            expected: List<String>,
            action: suspend () -> Unit
        ) {
            val result = async(start = CoroutineStart.UNDISPATCHED) {
                withTimeout(5000.milliseconds) {
                    dao.observeFavoriteAttractionIds().first {
                        it == expected
                    }
                }
            }
            action()
            assertEquals(expected, result.await())
        }

        assertTrue(getFavoriteIds().isEmpty())

        // Add a favorite and observe the change.
        expect(listOf(att1.id)) {
            dao.insert(FavoriteEntity(att1.id))
        }

        // Duplicate insertion.
        dao.insert(FavoriteEntity(att1.id))
        assertEquals(listOf(att1.id), getFavoriteIds())

        // Remove a favorite and observe the change.
        expect(emptyList()) {
            dao.delete(att1.id)
        }

        // Remove an absent favorite.
        dao.delete(att1.id)
        assertTrue(getFavoriteIds().isEmpty())

        assertEquals(att1, database.attractionDao().getAttraction(att1.id))
    }

    // Test 2: Itineraries and their associated attractions.
    @Test
    fun itineraryOperations() = runBlocking {
        insertTestData()
        val dao = database.itineraryDao()
        val favoriteDao = database.favoriteDao()

        // Create two empty itineraries.
        val id1 = dao.insert(ItineraryEntity(name = "Trip A"))
        val id2 = dao.insert(ItineraryEntity(name = "Trip B"))

        assertNotEquals(id1, id2)
        assertEquals(2, dao.observeItineraries().first().size)
        assertTrue(getAttractionIds(id1).isEmpty())
        assertTrue(getAttractionIds(id2).isEmpty())

        // Mixed destinations, shared attractions and duplicates.
        dao.addAttraction(ItineraryAttractionEntity(id1, att1.id))
        dao.addAttraction(ItineraryAttractionEntity(id1, att2.id))
        dao.addAttraction(ItineraryAttractionEntity(id2, att1.id))
        dao.addAttraction(ItineraryAttractionEntity(id1, att1.id))

        assertEquals(setOf(att1.id, att2.id), getAttractionIds(id1).toSet())
        assertEquals(2, dao.countAttractions(id1))
        assertEquals(listOf(att1.id), getAttractionIds(id2))

        // Rename without changing associated attractions.
        dao.rename(id1, "Europe Trip")
        assertEquals("Europe Trip", dao.getItinerary(id1)?.name)
        assertEquals(setOf(att1.id, att2.id), getAttractionIds(id1).toSet())

        // Remove an absent attraction.
        dao.removeAttraction(id2, att2.id)
        assertEquals(listOf(att1.id), getAttractionIds(id2))

        // Removing all attractions must preserve the itinerary.
        dao.removeAttraction(id1, att1.id)
        dao.removeAttraction(id1, att2.id)

        assertNotNull(dao.getItinerary(id1))
        assertTrue(getAttractionIds(id1).isEmpty())

        // Removing a favorite must preserve itinerary relationships.
        dao.addAttraction(ItineraryAttractionEntity(id1, att1.id))
        favoriteDao.insert(FavoriteEntity(att1.id))
        favoriteDao.delete(att1.id)

        assertTrue(getFavoriteIds().isEmpty())
        assertEquals(listOf(att1.id), getAttractionIds(id1))
        assertEquals(listOf(att1.id), getAttractionIds(id2))

        favoriteDao.insert(FavoriteEntity(att1.id))

        // Deleting an itinerary must only delete its own relationships.
        dao.delete(id1)

        assertNull(dao.getItinerary(id1))
        assertEquals(0, dao.countAttractions(id1))
        assertEquals(1, dao.observeItineraries().first().size)
        assertEquals(listOf(att1.id), getAttractionIds(id2))
        assertEquals(listOf(att1.id), getFavoriteIds())

        assertEquals(att1, database.attractionDao().getAttraction(att1.id))
        assertEquals(att2, database.attractionDao().getAttraction(att2.id))
    }

    // Test 3: Persistence after closing and reopening Room.
    @Test
    fun databasePersistence() = runBlocking {
        // Use a file-backed database instead of an in-memory database.
        database.close()
        context.deleteDatabase(databaseName)

        database = Room.databaseBuilder(
            context, AppDatabase::class.java, databaseName
        ).build()

        insertTestData()

        database.favoriteDao().insert(FavoriteEntity(att1.id))

        val dao = database.itineraryDao()
        val emptyId = dao.insert(ItineraryEntity(name = "Empty Trip"))
        val populatedId = dao.insert(ItineraryEntity(name = "Europe Trip"))

        dao.addAttraction(ItineraryAttractionEntity(populatedId, att1.id))
        dao.addAttraction(ItineraryAttractionEntity(populatedId, att2.id))

        // Close and reopen the same database file.
        database.close()

        database = Room.databaseBuilder(
            context, AppDatabase::class.java, databaseName
        ).build()

        val reopenedDao = database.itineraryDao()

        // Verify restored favorites and itineraries.
        assertEquals(listOf(att1.id), getFavoriteIds())
        assertEquals(2, reopenedDao.observeItineraries().first().size)

        assertEquals("Empty Trip", reopenedDao.getItinerary(emptyId)?.name)
        assertTrue(getAttractionIds(emptyId).isEmpty())

        assertEquals("Europe Trip", reopenedDao.getItinerary(populatedId)?.name)
        assertEquals(setOf(att1.id, att2.id), getAttractionIds(populatedId).toSet())
        assertEquals(2, reopenedDao.countAttractions(populatedId))

        // Verify restored attraction details and destinations.
        assertEquals(att1, database.attractionDao().getAttraction(att1.id))
        assertEquals(att2, database.attractionDao().getAttraction(att2.id))
        assertEquals(dest1, database.destinationDao().getDestination(dest1.id))
        assertEquals(dest2, database.destinationDao().getDestination(dest2.id))
    }

    @Test
    fun remoteAttractionPersistence() = runBlocking {
        database.close()
        context.deleteDatabase(databaseName)

        database = Room.databaseBuilder(
            context, AppDatabase::class.java, databaseName
        ).build()

        val place = ResolvedPlace(
            name = "Paris",
            country = "France",
            lat = 48.85,
            lon = 2.35
        )

        val attraction = AttractionPreview(
            xid = "W123456",
            name = "Eiffel Tower",
            description = "A tower in Paris",
            image = "https://example.com/tower.jpg",
            category = "historic",
            lat = 48.858,
            lon = 2.294
        )

        val destRepo = DefaultDestinationRepository(InMemoryDataSource())
        val source = RoomPlanningDataSource(database)
        val favRepo = DefaultFavoritesRepository(source, destRepo)
        val itineraryRepo = DefaultItineraryRepository(source, destRepo)

        // Simulate a fetched remote attraction.
        destRepo.registerRemoteAttraction(place, attraction)

        // Save as a favorite and add to an itinerary.
        favRepo.setFavorite(attraction.xid, true)

        val itineraryId = itineraryRepo.create("Paris Trip")
        itineraryRepo.addAttraction(itineraryId, attraction.xid)

        // Repeated operations should not create duplicates.
        favRepo.setFavorite(attraction.xid, true)
        itineraryRepo.addAttraction(itineraryId, attraction.xid)

        // Close and reopen the same database.
        database.close()

        database = Room.databaseBuilder(
            context, AppDatabase::class.java, databaseName
        ).build()

        // Create a new repository without any fetched API data.
        val newDestRepo = DefaultDestinationRepository(InMemoryDataSource())

        val savedRepo = SavedPlacesRepository(
            RoomPlanningDataSource(database),
            newDestRepo
        )

        val savedAttractions = withTimeout(5000.milliseconds) {
            savedRepo.observeSavedAttractions().first()
        }

        val savedDestinations = withTimeout(5000.milliseconds) {
            savedRepo.observeSavedDestinations().first()
        }

        // Verify that no duplicate records were created.
        assertEquals(1, savedAttractions.size)
        assertEquals(1, savedDestinations.size)

        val savedAttraction = savedAttractions.single()
        val savedDestination = savedDestinations.single()

        // Verify restored attraction information.
        assertEquals(attraction.xid, savedAttraction.id)
        assertEquals(attraction.xid, savedAttraction.xid)
        assertEquals(attraction.name, savedAttraction.name)
        assertEquals(attraction.description, savedAttraction.description)
        assertEquals(attraction.category, savedAttraction.remoteCategory)
        assertEquals(attraction.image, savedAttraction.imageUrl)
        assertEquals(
            Coordinates(48.858, 2.294),
            savedAttraction.coordinates
        )

        // Verify restored destination information.
        assertEquals(place.name, savedDestination.name)
        assertEquals(place.country, savedDestination.country)
        assertEquals(
            Coordinates(place.lat, place.lon),
            savedDestination.coordinates
        )
        assertEquals(savedDestination.id, savedAttraction.destinationId)

        // Verify favorite and itinerary membership.
        assertEquals(listOf(attraction.xid), getFavoriteIds())
        assertEquals(
            listOf(attraction.xid),
            getAttractionIds(itineraryId.toLong())
        )
    }
}