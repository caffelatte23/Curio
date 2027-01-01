package io.github.caffelatte23.curio.sync

import io.github.caffelatte23.curio.item.ItemConverters
import io.github.caffelatte23.curio.item.ItemEntity
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val TIMEOUT_MILLIS = 30_000

/** トークンが合わない。設定を直すまで、やり直しても変わらない。 */
class WrongTokenException : IOException("トークンが合わない")

/** サーバーのアプリ用API。形は docs/spec.md の4章。つながらないときは [IOException] を投げる。 */
class CurioServer(private val url: String, private val token: String) {
    /** 変更を送る。結果は送った順に並ぶ。 */
    suspend fun send(payloads: List<String>): List<SendResult> = JSON.decodeFromString<SendResponse>(
        request("/api/changes", body = payloads.joinToString(",", """{"changes":[""", "]}")),
    ).results.map { it.result }

    /** 番号が [after] より大きい案を、番号の小さい順に受け取る。 */
    suspend fun receive(after: Long, limit: Int = 500): ReceivedPage =
        JSON.decodeFromString(request("/api/sync?after=$after&limit=$limit"))

    private suspend fun request(path: String, body: String? = null): String = withContext(Dispatchers.IO) {
        val connection = URL(url.trimEnd('/') + path).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            // ほかの場所へ送られて、トークンが渡らないようにする
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toByteArray()) }
            }
            when (val status = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> connection.inputStream.use { it.readBytes().decodeToString() }
                HttpURLConnection.HTTP_UNAUTHORIZED -> throw WrongTokenException()
                else -> throw IOException("サーバーが $status を返した: $path")
            }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        val JSON = Json { ignoreUnknownKeys = true }
    }
}

@Serializable
enum class SendResult {
    @SerialName("applied")
    Applied,

    @SerialName("stale")
    Stale,

    @SerialName("duplicate")
    Duplicate,

    @SerialName("not_found")
    NotFound,
}

@Serializable
private data class SendResponse(val results: List<Entry>) {
    @Serializable
    data class Entry(val result: SendResult)
}

@Serializable
data class ReceivedPage(val items: List<ReceivedItem>, val lastSeq: Long, val hasMore: Boolean)

@Serializable
data class ReceivedItem(
    val id: String,
    val source: String,
    val title: String,
    val line: String,
    val note: String,
    val field: String?,
    val size: String?,
    val details: String?,
    val state: String,
    val wasStarted: Boolean,
    val duoProjectId: String?,
    val createdAt: String,
    val updatedAt: String,
    val seq: Long,
) {
    fun toEntity() = ItemEntity(
        id = id,
        source = ItemConverters.toSource(source),
        title = title,
        line = line,
        note = note,
        field = field,
        size = size?.let(ItemConverters::toSize),
        details = details,
        state = ItemConverters.toState(state),
        wasStarted = wasStarted,
        duoProjectId = duoProjectId,
        createdAt = ItemConverters.toInstant(createdAt),
        updatedAt = ItemConverters.toInstant(updatedAt),
        seq = seq,
    )
}
