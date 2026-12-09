package com.example.rickandmorty.feature.characters.domain.repository

import com.example.rickandmorty.feature.characters.domain.model.CharacterModel
import com.example.rickandmorty.feature.characters.domain.model.PaginatedCharacters

interface ICharacterRepository {
    suspend fun getCharacters(page: Int, name: String?): Result<PaginatedCharacters>
    suspend fun getCharacterById(id: Int): Result<CharacterModel>
}