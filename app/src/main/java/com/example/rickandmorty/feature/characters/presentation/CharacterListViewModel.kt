package com.example.rickandmorty.feature.characters.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickandmorty.feature.characters.domain.repository.IFavoriteRepository
import com.example.rickandmorty.feature.characters.domain.usecase.GetCharactersUseCase
import com.example.rickandmorty.feature.characters.presentation.contract.CharacterListAction
import com.example.rickandmorty.feature.characters.presentation.contract.CharacterListEffect
import com.example.rickandmorty.feature.characters.presentation.contract.CharacterListUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.plus

class CharacterListViewModel (
    private val getCharactersUseCase: GetCharactersUseCase,
    private val favoriteRepository: IFavoriteRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CharacterListUiState())
    val uiState: StateFlow<CharacterListUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<CharacterListEffect>()
    val uiEffect = _uiEffect.receiveAsFlow()

    private var currentPage = 1
    private var searchJob: Job? = null

    init {
        loadCharacters()
        observeFavorites()
    }

    fun onAction(action: CharacterListAction) {
        when (action) {
            is CharacterListAction.Load -> loadCharacters()
            is CharacterListAction.LoadNextPage -> loadNextPage()
            is CharacterListAction.Retry -> loadCharacters()
            is CharacterListAction.SearchChanged -> {
                _uiState.update { it.copy(query = action.query) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(500)
                    currentPage = 1
                    loadCharacters(isSearch = true)
                }
            }
            is CharacterListAction.ToggleFavorite -> {
                viewModelScope.launch {
                    favoriteRepository.toggleFavorite(action.characterId)
                }
            }
            is CharacterListAction.ToggleShowFavoritesOnly -> {
                _uiState.update { it.copy(showOnlyFavorites = action.showOnlyFavorites) }
            }
        }
    }
    private fun observeFavorites() {
        favoriteRepository.getFavoriteIds()
            .onEach { ids ->
                _uiState.update { it.copy(favoriteIds = ids) }
            }
            .launchIn(viewModelScope)
    }
    private fun loadCharacters(isSearch: Boolean = false) {
        viewModelScope.launch {
            if (!isSearch) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            getCharactersUseCase(
                page = currentPage,
                name = _uiState.value.query.takeIf { it.isNotBlank() }
            ).onSuccess { paginatedResult ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        characters = paginatedResult.characters,
                        endReached = paginatedResult.nextUrl == null,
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
                _uiEffect.send(CharacterListEffect.ShowMessage(error.message ?: "Failed to load"))
            }
        }
    }

    private fun loadNextPage() {
        if (_uiState.value.isLoadingNextPage || _uiState.value.endReached) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingNextPage = true) }
            currentPage++

            getCharactersUseCase(
                page = currentPage,
                name = _uiState.value.query.takeIf { it.isNotBlank() }
            ).onSuccess { paginatedResult ->
                _uiState.update {
                    it.copy(
                        isLoadingNextPage = false,
                        characters = it.characters + paginatedResult.characters,
                        endReached = paginatedResult.nextUrl == null
                    )
                }
            }.onFailure { error ->
                _uiState.update { it.copy(isLoadingNextPage = false) }
                currentPage-- // Revert page increment
                _uiEffect.send(CharacterListEffect.ShowMessage(error.message ?: "Failed to load next page"))
            }
        }
    }
}