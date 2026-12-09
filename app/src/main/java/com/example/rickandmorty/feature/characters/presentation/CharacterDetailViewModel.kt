package com.example.rickandmorty.feature.characters.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickandmorty.feature.characters.domain.repository.IFavoriteRepository
import com.example.rickandmorty.feature.characters.domain.usecase.GetCharacterByIdUseCase
import com.example.rickandmorty.feature.characters.presentation.contract.CharacterDetailAction
import com.example.rickandmorty.feature.characters.presentation.contract.CharacterDetailUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CharacterDetailViewModel(
    private val getCharacterByIdUseCase: GetCharacterByIdUseCase,
    private val favoriteRepository: IFavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharacterDetailUiState())
    val uiState: StateFlow<CharacterDetailUiState> = _uiState.asStateFlow()

    fun onAction(action: CharacterDetailAction) {
        when (action) {
            is CharacterDetailAction.Load -> loadCharacter(action.id)
            is CharacterDetailAction.Retry -> loadCharacter(action.id)
        }
    }

    private fun loadCharacter(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            getCharacterByIdUseCase(id).onSuccess { character ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        character = character,
                        errorMessage = null
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Unknown error"
                    )
                }
            }
        }
    }
}
