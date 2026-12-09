package com.example.rickandmorty.feature.characters.data.repository

import com.example.rickandmorty.feature.characters.data.local.IFavoriteLocalDataSource
import com.example.rickandmorty.feature.characters.domain.repository.IFavoriteRepository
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