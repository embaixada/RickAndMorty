package com.example.core.feature.character.data.repository

import com.example.core.feature.character.data.local.room.CharacterDao
import com.example.core.feature.character.data.local.room.CharacterEntity
import com.example.core.feature.character.data.remote.RickAndMortyApi
import com.example.core.feature.character.data.remote.dto.CharacterDto
import com.example.core.feature.character.data.remote.dto.InfoDto
import com.example.core.feature.character.data.remote.dto.LocationReferenceDto
import com.example.core.feature.character.data.remote.dto.PaginatedResponseDto
import com.example.core.feature.character.domain.model.PaginatedCharacters
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    // region getCharacters Tests

    @Test
    fun `getCharacters when API succeeds without search name saves to cache and returns cached data`() = runTest {
        val characterDto = createCharacterDto(id = 1, name = "Rick Sanchez")
        fakeApi.charactersResult = PaginatedResponseDto(
            info = InfoDto(count = 1, pages = 1, next = "https://example.com/api?page=2", prev = null),
            results = listOf(characterDto)
        )

        val result = repository.getCharacters(page = 1, name = null)

        assertTrue(result.isSuccess)
        val paginated = result.getOrNull()
        assertEquals("https://example.com/api?page=2", paginated?.nextUrl)
        assertEquals(1, paginated?.characters?.size)
        assertEquals(1, paginated?.characters?.first()?.id)
        assertEquals("Rick Sanchez", paginated?.characters?.first()?.name)

        // Verify cached in DAO
        assertEquals(1, fakeDao.storedCharacters.size)
        assertEquals(1, fakeDao.storedCharacters.first().page)
        assertEquals(1, fakeApi.lastRequestedPage)
        assertNull(fakeApi.lastRequestedName)
    }

    @Test
    fun `getCharacters when API succeeds with search name searches by name in cache and returns results`() = runTest {
        val characterDto = createCharacterDto(id = 2, name = "Morty Smith")
        fakeApi.charactersResult = PaginatedResponseDto(
            info = InfoDto(count = 1, pages = 1, next = null, prev = null),
            results = listOf(characterDto)
        )

        val result = repository.getCharacters(page = 1, name = "Morty")

        assertTrue(result.isSuccess)
        val paginated = result.getOrNull()
        assertNull(paginated?.nextUrl)
        assertEquals(1, paginated?.characters?.size)
        assertEquals("Morty Smith", paginated?.characters?.first()?.name)
        assertEquals("Morty", fakeApi.lastRequestedName)
    }

    @Test
    fun `getCharacters when DAO is null and API succeeds returns API domain data`() = runTest {
        val repositoryWithoutDao = CharacterRepositoryImpl(api = fakeApi, characterDao = null)
        val characterDto = createCharacterDto(id = 3, name = "Summer Smith")
        fakeApi.charactersResult = PaginatedResponseDto(
            info = InfoDto(count = 1, pages = 1, next = null, prev = null),
            results = listOf(characterDto)
        )

        val result = repositoryWithoutDao.getCharacters(page = 1, name = null)

        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.characters?.size)
        assertEquals("Summer Smith", result.getOrNull()?.characters?.first()?.name)
    }

    @Test
    fun `getCharacters when API fails and cache has data for page returns cached fallback`() = runTest {
        fakeDao.insertCharacters(
            listOf(
                CharacterEntity(
                    id = 10,
                    name = "Cached Rick",
                    status = "Alive",
                    species = "Human",
                    image = "https://example.com/rick.png",
                    locationName = "Earth",
                    page = 1
                )
            )
        )
        fakeApi.exceptionToThrow = IOException("Network unavailable")

        val result = repository.getCharacters(page = 1, name = null)

        assertTrue(result.isSuccess)
        val paginated = result.getOrNull()
        assertNull(paginated?.nextUrl)
        assertEquals(1, paginated?.characters?.size)
        assertEquals(10, paginated?.characters?.first()?.id)
        assertEquals("Cached Rick", paginated?.characters?.first()?.name)
    }

    @Test
    fun `getCharacters when API fails with name search and cache has matching data returns cached fallback`() = runTest {
        fakeDao.insertCharacters(
            listOf(
                CharacterEntity(
                    id = 20,
                    name = "Evil Morty",
                    status = "Alive",
                    species = "Human",
                    image = "https://example.com/morty.png",
                    locationName = "Citadel",
                    page = 1
                )
            )
        )
        fakeApi.exceptionToThrow = IOException("Network error")

        val result = repository.getCharacters(page = 1, name = "Morty")

        assertTrue(result.isSuccess)
        val paginated = result.getOrNull()
        assertNull(paginated?.nextUrl)
        assertEquals(1, paginated?.characters?.size)
        assertEquals(20, paginated?.characters?.first()?.id)
        assertEquals("Evil Morty", paginated?.characters?.first()?.name)
    }

    @Test
    fun `getCharacters when API fails and cache is empty returns failure`() = runTest {
        val expectedException = IOException("No connection")
        fakeApi.exceptionToThrow = expectedException

        val result = repository.getCharacters(page = 1, name = null)

        assertTrue(result.isFailure)
        assertEquals(expectedException, result.exceptionOrNull())
    }

    @Test
    fun `getCharacters when API fails and DAO is null returns failure`() = runTest {
        val repositoryWithoutDao = CharacterRepositoryImpl(api = fakeApi, characterDao = null)
        val expectedException = IOException("Network error")
        fakeApi.exceptionToThrow = expectedException

        val result = repositoryWithoutDao.getCharacters(page = 1, name = null)

        assertTrue(result.isFailure)
        assertEquals(expectedException, result.exceptionOrNull())
    }

    // endregion

    // region getCharacterById Tests

    @Test
    fun `getCharacterById when API succeeds returns character and inserts into cache`() = runTest {
        val characterDto = createCharacterDto(id = 42, name = "Beth Smith")
        fakeApi.characterByIdResult = characterDto

        val result = repository.getCharacterById(id = 42)

        assertTrue(result.isSuccess)
        val character = result.getOrNull()
        assertEquals(42, character?.id)
        assertEquals("Beth Smith", character?.name)

        // Verify cached in DAO
        val cached = fakeDao.getCharacterById(42)
        assertEquals(42, cached?.id)
        assertEquals("Beth Smith", cached?.name)
    }

    @Test
    fun `getCharacterById when DAO is null and API succeeds returns character`() = runTest {
        val repositoryWithoutDao = CharacterRepositoryImpl(api = fakeApi, characterDao = null)
        val characterDto = createCharacterDto(id = 42, name = "Beth Smith")
        fakeApi.characterByIdResult = characterDto

        val result = repositoryWithoutDao.getCharacterById(id = 42)

        assertTrue(result.isSuccess)
        assertEquals(42, result.getOrNull()?.id)
        assertEquals("Beth Smith", result.getOrNull()?.name)
    }

    @Test
    fun `getCharacterById when API fails and character is cached returns cached character`() = runTest {
        fakeDao.insertCharacters(
            listOf(
                CharacterEntity(
                    id = 42,
                    name = "Cached Beth",
                    status = "Alive",
                    species = "Human",
                    image = "https://example.com/beth.png",
                    locationName = "Earth",
                    page = 1
                )
            )
        )
        fakeApi.exceptionToThrow = IOException("Network error")

        val result = repository.getCharacterById(id = 42)

        assertTrue(result.isSuccess)
        assertEquals(42, result.getOrNull()?.id)
        assertEquals("Cached Beth", result.getOrNull()?.name)
    }

    @Test
    fun `getCharacterById when API fails and character is not in cache returns failure`() = runTest {
        val expectedException = RuntimeException("Character not found")
        fakeApi.exceptionToThrow = expectedException

        val result = repository.getCharacterById(id = 999)

        assertTrue(result.isFailure)
        assertEquals(expectedException, result.exceptionOrNull())
    }

    @Test
    fun `getCharacterById when API fails and DAO is null returns failure`() = runTest {
        val repositoryWithoutDao = CharacterRepositoryImpl(api = fakeApi, characterDao = null)
        val expectedException = IOException("Network error")
        fakeApi.exceptionToThrow = expectedException

        val result = repositoryWithoutDao.getCharacterById(id = 42)

        assertTrue(result.isFailure)
        assertEquals(expectedException, result.exceptionOrNull())
    }

    // endregion

    // region Helpers & Test Doubles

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

    // endregion
}
