package com.example.core.feature.character.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.collections.mapNotNull
import kotlin.collections.toMutableSet

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")

class FavoriteLocalDataSourceImpl(
    private val dataStore: DataStore<Preferences>,
) : IFavoriteLocalDataSource {

    constructor(context: Context) : this(context.dataStore)

    private val FAVORITES_KEY = stringSetPreferencesKey("favorite_character_ids")

    override fun getFavoriteIds(): Flow<Set<Int>> {
        return dataStore.data.map { preferences ->
            preferences[FAVORITES_KEY]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
        }
    }

    override suspend fun toggleFavorite(characterId: Int) {
        dataStore.edit { preferences ->
            val currentFavorites = preferences[FAVORITES_KEY]?.toMutableSet() ?: mutableSetOf()
            val idString = characterId.toString()
            if (currentFavorites.contains(idString)) {
                currentFavorites.remove(idString)
            } else {
                currentFavorites.add(idString)
            }
            preferences[FAVORITES_KEY] = currentFavorites
        }
    }
}

