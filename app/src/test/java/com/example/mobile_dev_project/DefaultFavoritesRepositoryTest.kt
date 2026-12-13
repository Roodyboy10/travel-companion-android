package com.example.mobile_dev_project

import com.example.mobile_dev_project.data.repo.DefaultDestinationRepository
import com.example.mobile_dev_project.data.repo.DefaultFavoritesRepository
import com.example.mobile_dev_project.data.source.InMemoryDataSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultFavoritesRepositoryTest {

    private val destinationRepository =
        DefaultDestinationRepository(InMemoryDataSource())

    @Test
    fun toggleFav_NotFavYet_AddsAndRemoveFavToDataSource() = runTest {
        // Arrange
        //Set initial state of data
        val dataSource = FakePlanningDataSource()
        val repository = DefaultFavoritesRepository(dataSource, destinationRepository)
        val id = "3"

        repository.setFavorite("1", true)
        repository.setFavorite("2", true)

        //Check the initial state
        var ids = dataSource.favoriteDao().observeFavoriteAttractionIds().first().toSet()
        assertEquals(setOf("1", "2"), ids)

        // Act
        repository.setFavorite(id, true)

        // Assert
        ids = dataSource.favoriteDao().observeFavoriteAttractionIds().first().toSet()
        assertEquals(setOf("1", "2", "3"), ids)

        repository.setFavorite(id, false)
        ids = dataSource.favoriteDao().observeFavoriteAttractionIds().first().toSet()
        assertEquals(setOf("1", "2"), ids)
    }

    @Test
    fun toggleFav_NotFavYet_ObservedFlowIncludesNewFav() = runTest {
        // Arrange
        //Set initial state of data
        val dataSource = FakePlanningDataSource()
        val repository = DefaultFavoritesRepository(dataSource, destinationRepository)
        val id = "3"

        repository.setFavorite("1", true)
        repository.setFavorite("2", true)

        var resultIds: Set<String>? = null

        val collector = launch {
            repository.observeFavoriteAttractionIds().collect { it ->
                resultIds = it
            }
        }

        runCurrent()
        assertEquals(setOf("1", "2"), resultIds)

        repository.setFavorite(id, true)

        runCurrent()
        assertEquals(setOf("1", "2", "3"), resultIds)

        collector.cancel()
    }

    @Test
    fun setFavorite_RepeatedInsertsDoNotCreateDuplicates() = runTest {
        val dataSource = FakePlanningDataSource()
        val repository = DefaultFavoritesRepository(dataSource, destinationRepository)
        val id = "3"
        var resultIds: Set<String>? = null

        val collector = launch {
            repository.observeFavoriteAttractionIds().collect {
                resultIds = it
            }
        }

        try {
            runCurrent()
            assertEquals(emptySet<String>(), resultIds)

            // Add a favorite.
            repository.setFavorite(id, true)
            runCurrent()
            assertEquals(setOf(id), resultIds)

            // Add the same favorite again.
            repository.setFavorite(id, true)
            runCurrent()
            assertEquals(setOf(id), resultIds)
            assertEquals(listOf(id), dataSource.favoriteDao().observeFavoriteAttractionIds().first())

            // Remove the favorite.
            repository.setFavorite(id, false)
            runCurrent()
            assertEquals(emptySet<String>(), resultIds)

            // Remove the same favorite again.
            repository.setFavorite(id, false)
            runCurrent()
            assertEquals(emptySet<String>(), resultIds)
        }

        finally {
            collector.cancel()
        }
    }

    @Test
    fun setFavorite_UnknownIdFails() = runTest {
        val dataSource = FakePlanningDataSource()
        val repository = DefaultFavoritesRepository(dataSource, destinationRepository)

        repository.setFavorite("1", true)

        try {
            repository.setFavorite("invalid", true)
            fail()
        } catch (_: IllegalArgumentException) {
            assertEquals(setOf("1"), repository.observeFavoriteAttractionIds().first())
        }

        try {
            repository.setFavorite("invalid", false)
            fail()
        } catch (_: IllegalArgumentException) {
            assertEquals(setOf("1"), repository.observeFavoriteAttractionIds().first())
        }
    }
}