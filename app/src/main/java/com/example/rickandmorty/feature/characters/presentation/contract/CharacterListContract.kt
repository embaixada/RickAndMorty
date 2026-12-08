package com.example.rickandmorty.feature.characters.presentation.contract

import com.example.rickandmorty.feature.characters.domain.model.CharacterModel

data class CharacterListUiState(
    val isLoading: Boolean = false,
    val isLoadingNextPage: Boolean = false,
    val characters: List<CharacterModel> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val query: String = "",
    val errorMessage: String? = null,
    val endReached: Boolean = false,
    val showOnlyFavorites: Boolean = false
) {
    val displayedCharacters: List<CharacterModel>
        get() = if (showOnlyFavorites) {
            characters.filter { favoriteIds.contains(it.id) }.map { it.copy(isFavorite = true) }
        } else {
            characters.map { it.copy(isFavorite = favoriteIds.contains(it.id)) }
        }
}

sealed interface CharacterListAction {
    data object Load : CharacterListAction
    data class SearchChanged(val query: String) : CharacterListAction
    data object LoadNextPage : CharacterListAction
    data object Retry : CharacterListAction
    data class ToggleFavorite(val characterId: Int) : CharacterListAction
    data class ToggleShowFavoritesOnly(val showOnlyFavorites: Boolean) : CharacterListAction
}

sealed interface CharacterListEffect {
    data class ShowMessage(val message: String) : CharacterListEffect
}