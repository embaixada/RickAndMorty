package com.example.core.feature.character.domain.usecase

import com.example.core.feature.character.domain.model.CharacterModel
import com.example.core.feature.character.domain.repository.ICharacterRepository

class GetCharacterByIdUseCase(
    private val repository: ICharacterRepository
) {
    suspend operator fun invoke(id: Int): Result<CharacterModel> {
        return repository.getCharacterById(id)
    }
}
