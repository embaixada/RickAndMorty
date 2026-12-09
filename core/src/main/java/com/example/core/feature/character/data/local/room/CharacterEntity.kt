package com.example.core.feature.character.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.core.feature.character.domain.model.CharacterModel

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val image: String,
    val locationName: String,
    val page: Int = 1
)

fun CharacterEntity.toDomain(isFavorite: Boolean = false): CharacterModel = CharacterModel(
    id = id,
    name = name,
    status = status,
    species = species,
    image = image,
    locationName = locationName,
    isFavorite = isFavorite
)

fun CharacterModel.toEntity(page: Int = 1): CharacterEntity = CharacterEntity(
    id = id,
    name = name,
    status = status,
    species = species,
    image = image,
    locationName = locationName,
    page = page
)
