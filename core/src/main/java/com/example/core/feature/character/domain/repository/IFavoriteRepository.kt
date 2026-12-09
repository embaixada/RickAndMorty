package com.example.core.feature.character.domain.repository

import kotlinx.coroutines.flow.Flow

interface IFavoriteRepository {
    fun getFavoriteIds(): Flow<Set<Int>>
    suspend fun toggleFavorite(characterId: Int)
}
