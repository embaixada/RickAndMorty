package com.example.rickandmorty.feature.characters.domain.repository

import kotlinx.coroutines.flow.Flow

interface IFavoriteRepository {
    fun getFavoriteIds(): Flow<Set<Int>>
    suspend fun toggleFavorite(characterId: Int)
}
