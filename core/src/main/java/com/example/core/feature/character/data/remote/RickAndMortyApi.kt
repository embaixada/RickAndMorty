package com.example.core.feature.character.data.remote

import com.example.core.feature.character.data.remote.dto.CharacterDto
import com.example.core.feature.character.data.remote.dto.PaginatedResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApi {
    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int = 1,
        @Query("name") name: String? = null
    ): PaginatedResponseDto<CharacterDto>

    @GET("character/{id}")
    suspend fun getCharacterById(
        @Path("id") id: Int
    ): CharacterDto
}