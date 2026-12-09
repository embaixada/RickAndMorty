package com.example.core.feature.character.data.local

import kotlinx.coroutines.flow.Flow

interface IFavoriteLocalDataSource {
    fun getFavoriteIds(): Flow<Set<Int>>
    suspend fun toggleFavorite(characterId: Int)
}