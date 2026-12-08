package com.example.rickandmorty.feature.characters.data.remote.dto

import kotlinx.serialization.Serializable


@Serializable
data class PaginatedResponseDto<T>(
    val info: InfoDto,
    val results: List<T>
)

@Serializable
data class InfoDto(
    val count: Int,
    val pages: Int,
    val next: String?,
    val prev: String?
)

@Serializable
data class CharacterDto(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val image: String,
    val location: LocationReferenceDto
)

@Serializable
data class LocationReferenceDto(
    val name: String,
    val url: String
)
