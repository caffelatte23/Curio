package io.github.caffelatte23.curio.sync

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.first

/** どこまで受け取ったかを覚える。 */
class SyncStore(private val preferences: DataStore<Preferences>) {
    suspend fun lastSeq(): Long = preferences.data.first()[LAST_SEQ] ?: 0

    suspend fun saveLastSeq(value: Long) {
        preferences.edit { it[LAST_SEQ] = value }
    }

    private companion object {
        val LAST_SEQ = longPreferencesKey("sync_last_seq")
    }
}
