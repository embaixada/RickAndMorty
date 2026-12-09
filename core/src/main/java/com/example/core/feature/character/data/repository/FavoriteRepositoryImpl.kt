package com.example.core.feature.character.data.repository

import com.example.core.feature.character.data.local.IFavoriteLocalDataSource
import com.example.core.feature.character.domain.repository.IFavoriteRepository
import kotlinx.coroutines.flow.Flow

class FavoriteRepositoryImpl(
    private val localDataSource: IFavoriteLocalDataSource
) : IFavoriteRepository {

    override fun getFavoriteIds(): Flow<Set<Int>> {
        return localDataSource.getFavoriteIds()
    }

    override suspend fun toggleFavorite(characterId: Int) {
        localDataSource.toggleFavorite(characterId)
    }
}