package com.example.rickandmorty.feature.characters.presentation.contract

import com.example.rickandmorty.feature.characters.domain.model.CharacterModel

data class CharacterDetailUiState(
    val isLoading: Boolean = false,
    val character: CharacterModel? = null,
    val errorMessage: String? = null
)

sealed interface CharacterDetailAction {
    data class Load(val id: Int) : CharacterDetailAction
    data class Retry(val id: Int) : CharacterDetailAction
}