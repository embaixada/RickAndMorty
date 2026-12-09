package com.example.rickandmorty.feature.characters.domain.usecase

import com.example.rickandmorty.feature.characters.domain.model.PaginatedCharacters
import com.example.rickandmorty.feature.characters.domain.repository.ICharacterRepository

class GetCharactersUseCase (
    private val repository: ICharacterRepository
) {
    suspend operator fun invoke(page: Int, name: String? = null): Result<PaginatedCharacters> {
        return repository.getCharacters(page, name)
    }
}