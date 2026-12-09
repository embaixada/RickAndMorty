package com.example.rickandmorty.feature.characters.data.local

import kotlinx.coroutines.flow.Flow

interface IFavoriteLocalDataSource {
    fun getFavoriteIds(): Flow<Set<Int>>
    suspend fun toggleFavorite(characterId: Int)
}