package com.example.mobile_dev_project.data.repo
import com.example.mobile_dev_project.data.model.Attraction
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun observeFavoriteAttractionIds(): Flow<Set<String>>
    suspend fun setFavorite(attractionId: String, favorite: Boolean)
}