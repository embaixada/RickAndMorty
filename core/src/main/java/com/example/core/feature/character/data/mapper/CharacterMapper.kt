package com.example.core.feature.character.data.mapper

import com.example.core.feature.character.data.remote.dto.CharacterDto
import com.example.core.feature.character.data.remote.dto.PaginatedResponseDto
import com.example.core.feature.character.domain.model.CharacterModel
import com.example.core.feature.character.domain.model.PaginatedCharacters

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
