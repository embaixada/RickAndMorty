package com.example.core.feature.character.data.repository

import com.example.core.feature.character.data.mapper.toDomain
import com.example.core.feature.character.data.remote.RickAndMortyApi
import com.example.core.feature.character.domain.model.CharacterModel
import com.example.core.feature.character.domain.model.PaginatedCharacters
import com.example.core.feature.character.domain.repository.ICharacterRepository
import kotlin.Result.Companion.success

class CharacterRepositoryImpl (
    private val api: RickAndMortyApi
) : ICharacterRepository {

    override suspend fun getCharacters(page: Int, name: String?): Result<PaginatedCharacters> {
        return try {
            val response = api.getCharacters(page, name)
            success(response.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterById(id: Int): Result<CharacterModel> {
        return try {
            val response = api.getCharacterById(id)
            success(response.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}