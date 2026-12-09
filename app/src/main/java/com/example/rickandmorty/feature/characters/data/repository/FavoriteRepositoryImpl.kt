package com.example.rickandmorty.feature.characters.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.rickandmorty.feature.characters.domain.repository.IFavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")

class FavoriteRepositoryImpl(private val context: Context) : IFavoriteRepository {

    private val FAVORITES_KEY = stringSetPreferencesKey("favorite_character_ids")

    override fun getFavoriteIds(): Flow<Set<Int>> {
        return context.dataStore.data.map { preferences ->
            preferences[FAVORITES_KEY]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
        }
    }

    override suspend fun toggleFavorite(characterId: Int) {
        context.dataStore.edit { preferences ->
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
