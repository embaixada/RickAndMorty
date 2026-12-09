package com.example.core.feature.character.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteLocalDataSourceImplTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private lateinit var testDataStore: DataStore<Preferences>
    private lateinit var dataSource: FavoriteLocalDataSourceImpl

    @Before
    fun setUp() {
        testDataStore = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { tempFolder.newFile("test_favorites.preferences_pb") }
        )
        dataSource = FavoriteLocalDataSourceImpl(testDataStore)
    }

    @Test
    fun getFavoriteIds_initiallyEmpty_returnsEmptySet() = runTest(testDispatcher) {
        val result = dataSource.getFavoriteIds().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun toggleFavorite_addsIdWhenNotPresent() = runTest(testDispatcher) {
        dataSource.toggleFavorite(1)

        val result = dataSource.getFavoriteIds().first()
        assertEquals(setOf(1), result)
    }

    @Test
    fun toggleFavorite_removesIdWhenAlreadyPresent() = runTest(testDispatcher) {
        dataSource.toggleFavorite(1)
        assertEquals(setOf(1), dataSource.getFavoriteIds().first())

        dataSource.toggleFavorite(1)
        val result = dataSource.getFavoriteIds().first()
        assertTrue(result.isEmpty())
    }

    @Test
    fun toggleFavorite_handlesMultipleDistinctIds() = runTest(testDispatcher) {
        dataSource.toggleFavorite(1)
        dataSource.toggleFavorite(2)
        dataSource.toggleFavorite(3)

        val result = dataSource.getFavoriteIds().first()
        assertEquals(setOf(1, 2, 3), result)

        dataSource.toggleFavorite(2)
        val resultAfterRemoval = dataSource.getFavoriteIds().first()
        assertEquals(setOf(1, 3), resultAfterRemoval)
    }

    @Test
    fun getFavoriteIds_ignoresNonIntegerValues() = runTest(testDispatcher) {
        val favoritesKey = stringSetPreferencesKey("favorite_character_ids")
        testDataStore.edit { preferences ->
            preferences[favoritesKey] = setOf("10", "invalid", "20")
        }

        val result = dataSource.getFavoriteIds().first()
        assertEquals(setOf(10, 20), result)
    }
}