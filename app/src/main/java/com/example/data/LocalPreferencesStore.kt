package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vixerDataStore: DataStore<Preferences> by preferencesDataStore(name = "vixer_movie_prefs")

data class LocalAppPrefs(
    val largeTextEnabled: Boolean = false,
    val syncedMovieIds: List<String> = emptyList(),
    val lastSyncMillis: Long = 0L,
    val syncCycleCount: Int = 0,
    val localFavoriteIds: Set<String> = emptySet()
)

class LocalPreferencesStore(private val context: Context) {

    private object Keys {
        val LARGE_TEXT = booleanPreferencesKey("large_text_enabled")
        val SYNCED_IDS = stringPreferencesKey("synced_movie_ids_ordered")
        val LAST_SYNC = longPreferencesKey("last_sync_millis")
        val SYNC_CYCLE = intPreferencesKey("sync_cycle_count")
        val LOCAL_FAVS = stringSetPreferencesKey("local_favorite_ids")
    }

    val prefsFlow: Flow<LocalAppPrefs> = context.vixerDataStore.data.map { prefs ->
        val rawIds = prefs[Keys.SYNCED_IDS].orEmpty()
        val orderedIds = if (rawIds.isBlank()) emptyList() else rawIds.split(",").filter { it.isNotBlank() }
        LocalAppPrefs(
            largeTextEnabled = prefs[Keys.LARGE_TEXT] ?: false,
            syncedMovieIds = orderedIds,
            lastSyncMillis = prefs[Keys.LAST_SYNC] ?: 0L,
            syncCycleCount = prefs[Keys.SYNC_CYCLE] ?: 0,
            localFavoriteIds = prefs[Keys.LOCAL_FAVS] ?: emptySet()
        )
    }

    suspend fun setLargeText(enabled: Boolean) {
        context.vixerDataStore.edit { it[Keys.LARGE_TEXT] = enabled }
    }

    suspend fun recordSyncedMovies(orderedIds: List<String>, timestampMillis: Long, cycleCount: Int) {
        context.vixerDataStore.edit {
            it[Keys.SYNCED_IDS] = orderedIds.distinct().joinToString(",")
            it[Keys.LAST_SYNC] = timestampMillis
            it[Keys.SYNC_CYCLE] = cycleCount
        }
    }

    suspend fun resetFeedData() {
        context.vixerDataStore.edit {
            it.remove(Keys.SYNCED_IDS)
            it.remove(Keys.LAST_SYNC)
            it[Keys.SYNC_CYCLE] = 0
        }
    }

    suspend fun setLocalFavorite(movieId: String, favorite: Boolean) {
        context.vixerDataStore.edit { prefs ->
            val current = prefs[Keys.LOCAL_FAVS]?.toMutableSet() ?: mutableSetOf()
            if (favorite) current.add(movieId) else current.remove(movieId)
            prefs[Keys.LOCAL_FAVS] = current
        }
    }
}
