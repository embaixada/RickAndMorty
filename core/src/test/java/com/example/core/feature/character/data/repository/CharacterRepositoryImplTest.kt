package com.example.core.feature.character.data.repository

import com.example.core.feature.character.data.local.room.CharacterDao
import com.example.core.feature.character.data.local.room.CharacterEntity
import com.example.core.feature.character.data.remote.RickAndMortyApi
import com.example.core.feature.character.data.remote.dto.CharacterDto
import com.example.core.feature.character.data.remote.dto.InfoDto
import com.example.core.feature.character.data.remote.dto.LocationReferenceDto
import com.example.core.feature.character.data.remote.dto.PaginatedResponseDto
import com.example.core.feature.character.domain.model.CharacterModel
import com.example.core.feature.character.domain.model.PaginatedCharacters
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class CharacterRepositoryImplTest {
    private lateinit var fakeApi: FakeRickAndMortyApi
    private lateinit var fakeDao: FakeCharacterDao
    private lateinit var repository: CharacterRepositoryImpl

    @Before
    fun setUp() {
        fakeApi = FakeRickAndMortyApi()
        fakeDao = FakeCharacterDao()
        repository = CharacterRepositoryImpl(fakeApi, fakeDao)
    }

    @Test
    fun getCharacters_success_returnsMappedPaginatedCharacters() = runTest {
        val characterDto = createCharacterDto(
            id = 1,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            image = "https://example.com/rick.png",
            locationName = "Citadel of Ricks"
        )
        val paginatedResponseDto = PaginatedResponseDto(
            info = InfoDto(
                count = 1,
                pages = 1,
                next = "https://rickandmortyapi.com/api/character?page=2",
                prev = null
            ),
            results = listOf(characterDto)
        )
        fakeApi.charactersResult = paginatedResponseDto

        val result = repository.getCharacters(page = 1, name = "Rick")

        assertTrue(result.isSuccess)
        val expected = PaginatedCharacters(
            characters = listOf(
                CharacterModel(
                    id = 1,
                    name = "Rick Sanchez",
                    status = "Alive",
                    species = "Human",
                    image = "https://example.com/rick.png",
                    locationName = "Citadel of Ricks"
                )
            ),
            nextUrl = "https://rickandmortyapi.com/api/character?page=2"
        )
        assertEquals(expected, result.getOrNull())
        assertEquals(1, fakeApi.lastRequestedPage)
        assertEquals("Rick", fakeApi.lastRequestedName)
    }

    @Test
    fun getCharacters_success_handlesNullNameAndNextUrl() = runTest {
        val characterDto = createCharacterDto(id = 2, name = "Morty Smith")
        val paginatedResponseDto = PaginatedResponseDto(
            info = InfoDto(count = 1, pages = 1, next = null, prev = null),
            results = listOf(characterDto)
        )
        fakeApi.charactersResult = paginatedResponseDto

        val result = repository.getCharacters(page = 2, name = null)

        assertTrue(result.isSuccess)
        assertEquals(null, result.getOrNull()?.nextUrl)
        assertEquals(1, result.getOrNull()?.characters?.size)
        assertEquals(2, fakeApi.lastRequestedPage)
        assertEquals(null, fakeApi.lastRequestedName)
        assertEquals(1, fakeDao.storedCharacters.size)
        assertEquals(2, fakeDao.storedCharacters.first().page)
    }

    @Test
    fun getCharacters_offline_returnsCachedDataWhenApiThrows() = runTest {
        val characterEntity = CharacterEntity(
            id = 10,
            name = "Rick from C-137",
            status = "Alive",
            species = "Human",
            image = "https://example.com/rick.png",
            locationName = "Earth",
            page = 1
        )
        fakeDao.insertCharacters(listOf(characterEntity))

        fakeApi.exceptionToThrow = IOException("No internet connection")

        val result = repository.getCharacters(page = 1, name = null)

        assertTrue(result.isSuccess)
        val characters = result.getOrNull()?.characters
        assertEquals(1, characters?.size)
        assertEquals(10, characters?.first()?.id)
        assertEquals("Rick from C-137", characters?.first()?.name)
    }

    @Test
    fun getCharacters_failure_returnsFailureWhenApiThrows() = runTest {
        val expectedException = IOException("Network error")
        fakeApi.exceptionToThrow = expectedException

        val result = repository.getCharacters(page = 1, name = null)

        assertTrue(result.isFailure)
        assertEquals(expectedException, result.exceptionOrNull())
    }

    @Test
    fun getCharacterById_success_returnsMappedCharacterModel() = runTest {
        val characterDto = createCharacterDto(
            id = 42,
            name = "Summer Smith",
            status = "Alive",
            species = "Human",
            image = "https://example.com/summer.png",
            locationName = "Earth (Replacement Dimension)"
        )
        fakeApi.characterByIdResult = characterDto

        val result = repository.getCharacterById(id = 42)

        assertTrue(result.isSuccess)
        val expected = CharacterModel(
            id = 42,
            name = "Summer Smith",
            status = "Alive",
            species = "Human",
            image = "https://example.com/summer.png",
            locationName = "Earth (Replacement Dimension)"
        )
        assertEquals(expected, result.getOrNull())
        assertEquals(42, fakeApi.lastRequestedId)
    }

    @Test
    fun getCharacterById_failure_returnsFailureWhenApiThrows() = runTest {
        val expectedException = RuntimeException("Character not found")
        fakeApi.exceptionToThrow = expectedException

        val result = repository.getCharacterById(id = 999)

        assertTrue(result.isFailure)
        assertEquals(expectedException, result.exceptionOrNull())
        assertEquals(999, fakeApi.lastRequestedId)
    }
    private fun createCharacterDto(
        id: Int = 1,
        name: String = "Test Character",
        status: String = "Alive",
        species: String = "Human",
        type: String = "",
        gender: String = "Male",
        image: String = "https://example.com/test.png",
        locationName: String = "Earth",
        locationUrl: String = "https://example.com/location/1"
    ): CharacterDto {
        return CharacterDto(
            id = id,
            name = name,
            status = status,
            species = species,
            type = type,
            gender = gender,
            image = image,
            location = LocationReferenceDto(name = locationName, url = locationUrl)
        )
    }

    private class FakeRickAndMortyApi : RickAndMortyApi {
        var charactersResult: PaginatedResponseDto<CharacterDto>? = null
        var characterByIdResult: CharacterDto? = null
        var exceptionToThrow: Exception? = null

        var lastRequestedPage: Int? = null
        var lastRequestedName: String? = null
        var lastRequestedId: Int? = null

        override suspend fun getCharacters(page: Int, name: String?): PaginatedResponseDto<CharacterDto> {
            lastRequestedPage = page
            lastRequestedName = name
            exceptionToThrow?.let { throw it }
            return charactersResult ?: throw IllegalStateException("charactersResult not set")
        }

        override suspend fun getCharacterById(id: Int): CharacterDto {
            lastRequestedId = id
            exceptionToThrow?.let { throw it }
            return characterByIdResult ?: throw IllegalStateException("characterByIdResult not set")
        }
    }

    private class FakeCharacterDao : CharacterDao {
        val storedCharacters = mutableListOf<CharacterEntity>()

        override suspend fun insertCharacters(characters: List<CharacterEntity>) {
            storedCharacters.removeAll { existing -> characters.any { it.id == existing.id } }
            storedCharacters.addAll(characters)
        }

        override suspend fun getCharactersByPage(page: Int): List<CharacterEntity> {
            return storedCharacters.filter { it.page == page }.sortedBy { it.id }
        }

        override suspend fun searchCharactersByName(query: String): List<CharacterEntity> {
            return storedCharacters.filter { it.name.contains(query, ignoreCase = true) }.sortedBy { it.id }
        }

        override suspend fun getCharacterById(id: Int): CharacterEntity? {
            return storedCharacters.find { it.id == id }
        }

        override suspend fun clearCharacters() {
            storedCharacters.clear()
        }
    }
}