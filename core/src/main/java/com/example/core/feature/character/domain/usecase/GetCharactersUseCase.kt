package com.example.core.feature.character.domain.usecase

import com.example.core.feature.character.domain.model.PaginatedCharacters
import com.example.core.feature.character.domain.repository.ICharacterRepository

class GetCharactersUseCase (
    private val repository: ICharacterRepository
) {
    suspend operator fun invoke(page: Int, name: String? = null): Result<PaginatedCharacters> {
        return repository.getCharacters(page, name)
    }
}