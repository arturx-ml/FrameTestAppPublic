package net.arturxdroid.frametestapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")

class FavoritesDataSource(private val context: Context) {
    
    private object PreferencesKeys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
    }
    
    val favoritesFlow: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.FAVORITE_IDS] ?: emptySet()
        }
    
    suspend fun addFavorite(mediaId: Int) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[PreferencesKeys.FAVORITE_IDS] ?: emptySet()
            preferences[PreferencesKeys.FAVORITE_IDS] = currentFavorites + mediaId.toString()
        }
    }
    
    suspend fun removeFavorite(mediaId: Int) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[PreferencesKeys.FAVORITE_IDS] ?: emptySet()
            preferences[PreferencesKeys.FAVORITE_IDS] = currentFavorites - mediaId.toString()
        }
    }
    
    suspend fun toggleFavorite(mediaId: Int) {
        context.dataStore.edit { preferences ->
            val currentFavorites = preferences[PreferencesKeys.FAVORITE_IDS] ?: emptySet()
            val mediaIdString = mediaId.toString()
            
            preferences[PreferencesKeys.FAVORITE_IDS] = if (mediaIdString in currentFavorites) {
                currentFavorites - mediaIdString
            } else {
                currentFavorites + mediaIdString
            }
        }
    }
    
    suspend fun isFavorite(mediaId: Int): Boolean {
        val favorites = context.dataStore.data.map { preferences ->
            preferences[PreferencesKeys.FAVORITE_IDS] ?: emptySet()
        }.first()
        return favorites.contains(mediaId.toString())
    }
}
