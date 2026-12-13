package com.example.mobile_dev_project

import com.example.mobile_dev_project.data.model.Itinerary
import com.example.mobile_dev_project.data.repo.*
import com.example.mobile_dev_project.data.source.InMemoryDataSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultItineraryRepositoryTest {

    private val destinationRepository: DestinationRepository =
        DefaultDestinationRepository(InMemoryDataSource())

    // Recreate the initial itinerary used in the M2 tests.
    private suspend fun createInitialItinerary(repository: DefaultItineraryRepository): String {
        val id = repository.create("Europe Trip")
        repository.addAttraction(id, "1")
        repository.addAttraction(id, "2")
        repository.addAttraction(id, "3")
        return id
    }

    @Test
    fun create_AddsItineraryToDataSource() = runTest {
        // Arrange: Reset Datasource and repo
        val dataSource = FakePlanningDataSource()
        val repository = DefaultItineraryRepository(dataSource, destinationRepository)
        val id = createInitialItinerary(repository)
        var itineraries : List<Itinerary> = emptyList()

        //Collect the initial state
        val collector = launch {
            repository.observeItineraries().collect { list ->
                itineraries = list
            }
        }
        runCurrent()
        assertEquals(listOf(Itinerary(id, "Europe Trip", listOf("1", "2", "3"))), itineraries)

        val newItineraryName = "test itinerary"

        // Act
        val newId = repository.create(newItineraryName)
        runCurrent()

        // Assert:
        assertEquals(listOf(Itinerary(id, "Europe Trip", listOf("1", "2", "3")),
            Itinerary(newId, "test itinerary", emptyList())), itineraries)
        collector.cancel()
    }

    @Test
    fun rename_renamesItineraryWithoutChangingOtherFields() = runTest {
        // Arrange: Reset Datasource and repo
        val dataSource = FakePlanningDataSource()
        val repository = DefaultItineraryRepository(dataSource, destinationRepository)
        val id = createInitialItinerary(repository)
        var itineraries : List<Itinerary> = emptyList()

        //Collect the initial state
        val collector = launch {
            repository.observeItineraries().collect { list ->
                itineraries = list
            }
        }
        runCurrent()
        assertEquals(listOf(Itinerary(id, "Europe Trip", listOf("1", "2", "3"))), itineraries)

        val newItineraryName = "test itinerary"

        // Act
        repository.rename(id, newItineraryName)
        runCurrent()

        // Assert
        assertEquals(listOf(Itinerary(id, "test itinerary", listOf("1", "2", "3"))), itineraries)
        collector.cancel()
    }

    @Test
    fun delete_removesItinerary() = runTest {
        // Arrange: Reset Datasource and repo
        val dataSource = FakePlanningDataSource()
        val repository = DefaultItineraryRepository(dataSource, destinationRepository)
        val id = createInitialItinerary(repository)
        var itineraries : List<Itinerary> = emptyList()

        //Collect the initial state
        val collector = launch {
            repository.observeItineraries().collect { list ->
                itineraries = list
            }
        }
        runCurrent()
        assertEquals(listOf(Itinerary(id, "Europe Trip", listOf("1", "2", "3"))), itineraries)

        // Act
        repository.delete(id)
        runCurrent()

        // Assert
        assertEquals(emptyList<Itinerary>(), itineraries)
        collector.cancel()
    }

    @Test
    fun addAttraction_AddsAttractionToTheList() = runTest {
        // Arrange: Reset Datasource and repo
        val dataSource = FakePlanningDataSource()
        val repository = DefaultItineraryRepository(dataSource, destinationRepository)
        val id = createInitialItinerary(repository)
        var itineraries : List<Itinerary> = emptyList()

        //Collect the initial state
        val collector = launch {
            repository.observeItineraries().collect { list ->
                itineraries = list
            }
        }
        runCurrent()
        assertEquals(listOf(Itinerary(id, "Europe Trip", listOf("1", "2", "3"))), itineraries)

        // Act
        repository.addAttraction(id, "5")
        runCurrent()

        // Assert
        assertEquals(setOf("1", "2", "3", "5"), itineraries.first().attractionIds.toSet())
        assertEquals(4, itineraries.first().attractionIds.size)
        collector.cancel()
    }

    @Test
    fun removeAttraction_doesNothingIfAttractionIsNotInList() = runTest {
        // Arrange: Reset Datasource and repo
        val dataSource = FakePlanningDataSource()
        val repository = DefaultItineraryRepository(dataSource, destinationRepository)
        val id = createInitialItinerary(repository)
        var itineraries : List<Itinerary> = emptyList()

        //Collect the initial state
        val collector = launch {
            repository.observeItineraries().collect { list ->
                itineraries = list
            }
        }
        runCurrent()
        assertEquals(listOf(Itinerary(id, "Europe Trip", listOf("1", "2", "3"))), itineraries)

        // Act
        repository.removeAttraction(id, "5")
        runCurrent()

        // Assert
        assertEquals(listOf(Itinerary(id, "Europe Trip", listOf("1", "2", "3"))), itineraries)
        collector.cancel()
    }

    @Test
    fun create_WithBlankNameFails() = runTest {
        // Arrange: Reset Datasource and repo
        val dataSource = FakePlanningDataSource()
        val repository = DefaultItineraryRepository(dataSource, destinationRepository)
        val id = createInitialItinerary(repository)
        var itineraries : List<Itinerary> = emptyList()

        //Collect the initial state
        val collector = launch {
            repository.observeItineraries().collect { list ->
                itineraries = list
            }
        }
        runCurrent()
        assertEquals(listOf(Itinerary(id, "Europe Trip", listOf("1", "2", "3"))), itineraries)

        // Act
        try {
            repository.create("")
            fail()
        } catch (_: IllegalArgumentException) {

        } finally {
            collector.cancel()
        }
    }

    @Test
    fun emptyItinerary_CreateRenameAndDelete() = runTest {
        val dataSource = FakePlanningDataSource()
        val repository = DefaultItineraryRepository(dataSource, destinationRepository)
        var itineraries: List<Itinerary> = emptyList()

        val collector = launch {
            repository.observeItineraries().collect {
                itineraries = it
            }
        }

        try {
            runCurrent()
            assertTrue(itineraries.isEmpty())

            // Create an itinerary and verify trimming works
            val id = repository.create("  Europe Trip  ")
            runCurrent()
            assertEquals(listOf(Itinerary(id, "Europe Trip", emptyList())), itineraries)

            // Rename the itinerary without changing its ID
            repository.rename(id, "  Summer Trip  ")
            runCurrent()
            assertEquals(listOf(Itinerary(id, "Summer Trip", emptyList())), itineraries)

            // Delete the itinerary
            repository.delete(id)
            runCurrent()
            assertTrue(itineraries.isEmpty())
        }

        finally {
            collector.cancel()
        }
    }

    @Test
    fun itineraryAttractions_AddRemoveAndValidate() = runTest {
        val dataSource = FakePlanningDataSource()
        val repository = DefaultItineraryRepository(dataSource, destinationRepository)

        val id1 = repository.create("Trip A")
        val id2 = repository.create("Trip B")

        // Verify the attractions are from different destinations
        assertNotEquals(
            destinationRepository.getAttraction("1")?.destinationId,
            destinationRepository.getAttraction("5")?.destinationId
        )

        // Add attractions from different destinations
        repository.addAttraction(id1, "1")
        repository.addAttraction(id1, "5")

        // Add the same attraction to another itinerary
        repository.addAttraction(id2, "1")

        var itineraries = repository.observeItineraries().first()
        assertEquals(setOf("1", "5"), itineraries.first { it.id == id1 }.attractionIds.toSet())
        assertEquals(listOf("1"), itineraries.first { it.id == id2 }.attractionIds)

        // Adding a duplicate or removing a non-existing attraction changes nothing
        val initialState = itineraries

        repository.addAttraction(id1, "1")
        assertEquals(initialState, repository.observeItineraries().first())

        repository.removeAttraction(id1, "3")
        assertEquals(initialState, repository.observeItineraries().first())

        // Invalid operations fail without changing existing data (helper method)
        suspend fun expectInvalid(action: suspend () -> Unit) {
            try {
                action()
                fail("Expected IllegalArgumentException")
            } catch (_: IllegalArgumentException) {
                assertEquals(initialState, repository.observeItineraries().first())
            }
        }

        expectInvalid { repository.create(" ") }
        expectInvalid { repository.rename(id1, "") }
        expectInvalid { repository.rename("99999", "New name") }
        expectInvalid { repository.delete("99999") }
        expectInvalid { repository.addAttraction(id1, "invalid") }
        expectInvalid { repository.addAttraction("99999", "1") }
        expectInvalid { repository.removeAttraction(id1, "invalid") }
        expectInvalid { repository.removeAttraction("99999", "1") }

        // Remove every attraction from the first itinerary
        repository.removeAttraction(id1, "1")
        repository.removeAttraction(id1, "5")

        itineraries = repository.observeItineraries().first()

        // Both itineraries still exist
        assertEquals(2, itineraries.size)
        assertTrue(itineraries.first { it.id == id1 }.attractionIds.isEmpty())

        // The second itinerary stays unchanged
        assertEquals(listOf("1"), itineraries.first { it.id == id2 }.attractionIds)
    }

    @Test
    fun observeItineraries_EmitsUpdatedState() = runTest {
        val dataSource = FakePlanningDataSource()
        val repository = DefaultItineraryRepository(dataSource, destinationRepository)
        var itineraries: List<Itinerary> = emptyList()

        val collector = launch {
            repository.observeItineraries().collect {
                itineraries = it
            }
        }

        try {
            runCurrent()
            assertEquals(emptyList<Itinerary>(), itineraries)

            val id = repository.create("Europe Trip")
            runCurrent()
            assertEquals(
                listOf(Itinerary(id, "Europe Trip", emptyList())),
                itineraries
            )

            repository.addAttraction(id, "1")
            runCurrent()
            assertEquals(
                listOf(Itinerary(id, "Europe Trip", listOf("1"))),
                itineraries
            )

            repository.removeAttraction(id, "1")
            runCurrent()
            assertEquals(
                listOf(Itinerary(id, "Europe Trip", emptyList())),
                itineraries
            )
        } finally {
            collector.cancel()
        }
    }
}