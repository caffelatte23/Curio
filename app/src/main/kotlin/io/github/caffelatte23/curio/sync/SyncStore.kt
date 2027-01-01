package io.github.caffelatte23.curio.sync

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** つなぐ先。 */
data class Connection(val url: String, val token: String)

/** 直前の同期がうまくいかなかったわけ。 */
enum class SyncProblem { WrongToken, Unreachable }

data class SyncStatus(val syncedAt: Instant? = null, val problem: SyncProblem? = null)

/** つなぐ先と、同期がどこまで進んだかを覚える。 */
class SyncStore(private val preferences: DataStore<Preferences>, private val cipher: TokenCipher) {
    /** まだつないでいなければ null。 */
    val connection: Flow<Connection?> = preferences.data.map { it[URL] to it[TOKEN] }.distinctUntilChanged()
        .map { (url, encrypted) ->
            val token = encrypted?.let(cipher::decrypt)
            if (url != null && token != null) Connection(url, token) else null
        }

    val status: Flow<SyncStatus> = preferences.data.map {
        SyncStatus(
            syncedAt = it[SYNCED_AT]?.let(Instant::ofEpochMilli),
            problem = SyncProblem.entries.find { problem -> problem.name == it[PROBLEM] },
        )
    }.distinctUntilChanged()

    suspend fun connect(connection: Connection) {
        val token = cipher.encrypt(connection.token)
        preferences.edit {
            // 番号はサーバーごとに振られるので、つなぐ先が変わったら初めから受け取る
            if (it[URL] != connection.url) it.remove(LAST_SEQ)
            it[URL] = connection.url
            it[TOKEN] = token
            it.remove(PROBLEM)
        }
    }

    suspend fun lastSeq(): Long = preferences.data.first()[LAST_SEQ] ?: 0

    suspend fun saveLastSeq(value: Long) {
        preferences.edit { it[LAST_SEQ] = value }
    }

    suspend fun saveSuccess(now: Instant) {
        preferences.edit {
            it[SYNCED_AT] = now.toEpochMilli()
            it.remove(PROBLEM)
        }
    }

    suspend fun saveProblem(problem: SyncProblem) {
        preferences.edit { it[PROBLEM] = problem.name }
    }

    private companion object {
        val URL = stringPreferencesKey("server_url")
        val TOKEN = stringPreferencesKey("server_token")
        val LAST_SEQ = longPreferencesKey("sync_last_seq")
        val SYNCED_AT = longPreferencesKey("sync_synced_at")
        val PROBLEM = stringPreferencesKey("sync_problem")
    }
}
