package com.example.rickandmorty.feature.characters.domain.model

data class CharacterModel(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val image: String,
    val locationName: String,
    val isFavorite: Boolean = false
)

data class PaginatedCharacters(
    val characters: List<CharacterModel>,
    val nextUrl: String?
)