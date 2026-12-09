package com.example.core.feature.character.data.repository

import com.example.core.feature.character.data.local.room.CharacterDao
import com.example.core.feature.character.data.local.room.toDomain
import com.example.core.feature.character.data.local.room.toEntity
import com.example.core.feature.character.data.mapper.toDomain
import com.example.core.feature.character.data.remote.RickAndMortyApi
import com.example.core.feature.character.domain.model.CharacterModel
import com.example.core.feature.character.domain.model.PaginatedCharacters
import com.example.core.feature.character.domain.repository.ICharacterRepository

class CharacterRepositoryImpl(
    private val api: RickAndMortyApi,
    private val characterDao: CharacterDao? = null,
) : ICharacterRepository {

    override suspend fun getCharacters(page: Int, name: String?): Result<PaginatedCharacters> {
        return try {
            // Tenta buscar da API
            val response = api.getCharacters(page, name)
            val domainData = response.toDomain()

            // Salva no banco de dados interno
            characterDao?.let { dao ->
                val entities = domainData.characters.map { it.toEntity(page = page) }
                dao.insertCharacters(entities)

                // Obtém os dados a partir do banco de dados interno para exibir
                val cachedEntities = if (!name.isNullOrBlank()) {
                    dao.searchCharactersByName(name)
                } else {
                    dao.getCharactersByPage(page)
                }

                val charactersFromDb = if (cachedEntities.isNotEmpty()) {
                    cachedEntities.map { it.toDomain() }
                } else {
                    domainData.characters
                }

                Result.success(domainData.copy(characters = charactersFromDb))
            } ?: Result.success(domainData)
        } catch (e: Exception) {
            // Se falhar a rede (offline), recupera do banco de dados interno
            val fallbackFromDb = characterDao?.let { dao ->
                if (!name.isNullOrBlank()) {
                    dao.searchCharactersByName(name)
                } else {
                    dao.getCharactersByPage(page)
                }
            }?.map { it.toDomain() }

            if (!fallbackFromDb.isNullOrEmpty()) {
                Result.success(
                    PaginatedCharacters(
                        characters = fallbackFromDb,
                        nextUrl = null,
                    )
                )
            } else {
                Result.failure(e)
            }
        }
    }

    override suspend fun getCharacterById(id: Int): Result<CharacterModel> {
        return try {
            val response = api.getCharacterById(id)
            val characterDomain = response.toDomain()
            characterDao?.insertCharacters(listOf(characterDomain.toEntity()))
            Result.success(characterDomain)
        } catch (e: Exception) {
            val cached = characterDao?.getCharacterById(id)?.toDomain()
            if (cached != null) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        }
    }
}
