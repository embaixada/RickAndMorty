package com.example.rickandmorty.feature.characters.data.repository

import com.example.rickandmorty.feature.characters.data.mapper.toDomain
import com.example.rickandmorty.feature.characters.data.remote.RickAndMortyApi
import com.example.rickandmorty.feature.characters.domain.model.CharacterModel
import com.example.rickandmorty.feature.characters.domain.model.PaginatedCharacters
import com.example.rickandmorty.feature.characters.domain.repository.ICharacterRepository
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