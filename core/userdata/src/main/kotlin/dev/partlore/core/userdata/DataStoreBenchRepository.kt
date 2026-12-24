package dev.partlore.core.userdata

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** Keeps both lists in the settings file. Each list is one string of IDs, one per line. */
class DataStoreBenchRepository(private val store: DataStore<Preferences>) : BenchRepository {
    // A file that can't be read gives empty lists instead of crashing the app.
    private val data: Flow<Preferences> =
        store.data.catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }

    override val saved: Flow<List<String>> = data.map { it.ids(SAVED) }

    override val recent: Flow<List<String>> = data.map { it.ids(RECENT) }

    override suspend fun setSaved(partId: String, saved: Boolean) {
        store.edit {
            val ids = it.ids(SAVED)
            when {
                saved && partId !in ids -> it[SAVED] = (listOf(partId) + ids).joined()
                !saved -> it[SAVED] = (ids - partId).joined()
            }
        }
    }

    override suspend fun toggleSaved(partId: String) {
        store.edit {
            val ids = it.ids(SAVED)
            it[SAVED] = (if (partId in ids) ids - partId else listOf(partId) + ids).joined()
        }
    }

    override suspend fun markOpened(partId: String) {
        store.edit { it[RECENT] = (listOf(partId) + (it.ids(RECENT) - partId)).take(RECENT_LIMIT).joined() }
    }

    private companion object {
        // Saved names are part of the on-device format: renaming a key needs a migration.
        val SAVED = stringPreferencesKey("saved_parts")
        val RECENT = stringPreferencesKey("recent_parts")

        fun Preferences.ids(key: Preferences.Key<String>): List<String> =
            this[key].orEmpty().split('\n').filter { it.isNotEmpty() }

        fun List<String>.joined(): String = joinToString("\n")
    }
}
