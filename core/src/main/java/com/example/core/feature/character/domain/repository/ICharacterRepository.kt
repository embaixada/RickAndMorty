package com.example.core.feature.character.domain.repository

import com.example.core.feature.character.domain.model.CharacterModel
import com.example.core.feature.character.domain.model.PaginatedCharacters

interface ICharacterRepository {
    suspend fun getCharacters(page: Int, name: String?): Result<PaginatedCharacters>
    suspend fun getCharacterById(id: Int): Result<CharacterModel>
}