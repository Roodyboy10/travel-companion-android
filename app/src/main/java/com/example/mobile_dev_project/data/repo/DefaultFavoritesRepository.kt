package com.example.mobile_dev_project.data.repo

import com.example.mobile_dev_project.data.local.entity.FavoriteEntity
import com.example.mobile_dev_project.data.local.toEntity
import com.example.mobile_dev_project.data.source.PlanningDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DefaultFavoritesRepository @Inject constructor(
    private val database: PlanningDataSource,
    private val destinationRepository: DestinationRepository,
) : FavoritesRepository {

    private val favoriteDao = database.favoriteDao()
    private val attractionDao = database.attractionDao()
    private val destinationDao = database.destinationDao()

    //when the db is implemented, I believe this will be susceptible to throw db errors
    override fun observeFavoriteAttractionIds(): Flow<Set<String>> =
        favoriteDao.observeFavoriteAttractionIds().map { it.toSet() }

    //when the db is implemented, I believe this will be susceptible to throw db errors
    override suspend fun setFavorite(attractionId: String, favorite: Boolean) {
        database.withTransaction {
            if (attractionDao.getAttraction(attractionId) == null) {
                val attraction = destinationRepository.getAttraction(attractionId)
                    ?: throw IllegalArgumentException("Invalid attraction ID")

                if (favorite) {
                    val destination = destinationRepository.getDestination(attraction.destinationId)
                        ?: throw IllegalArgumentException("Invalid destination ID")

                    destinationDao.insert(destination.toEntity())
                    attractionDao.insert(attraction.toEntity())
                }
            }

            if (favorite) {
                favoriteDao.insert(FavoriteEntity(attractionId))
            }

            else {
                favoriteDao.delete(attractionId)
            }
        }
    }
}