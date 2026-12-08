package com.example.rickandmorty.feature.characters.data.mapper

import com.example.rickandmorty.feature.characters.data.remote.dto.CharacterDto
import com.example.rickandmorty.feature.characters.data.remote.dto.PaginatedResponseDto
import com.example.rickandmorty.feature.characters.domain.model.CharacterModel
import com.example.rickandmorty.feature.characters.domain.model.PaginatedCharacters

fun CharacterDto.toDomain(): CharacterModel {
    return CharacterModel(
        id = id,
        name = name,
        status = status,
        species = species,
        image = image,
        locationName = location.name
    )
}

fun PaginatedResponseDto<CharacterDto>.toDomain(): PaginatedCharacters {
    return PaginatedCharacters(
        characters = results.map { it.toDomain() },
        nextUrl = info.next
    )
}
