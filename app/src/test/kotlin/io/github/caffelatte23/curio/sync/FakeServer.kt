package io.github.caffelatte23.curio.sync

import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import kotlin.concurrent.thread
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put
import org.junit.rules.ExternalResource

const val TOKEN = "app-token"

/** 本物のサーバーと同じ答え方をする、手元のHTTPサーバー。 */
class FakeServer : ExternalResource() {
    private val socket = ServerSocket(0, 50, InetAddress.getLoopbackAddress())
    private val rows = linkedMapOf<String, JsonObject>()
    private var lastSeq = 0L

    val url = "http://127.0.0.1:${socket.localPort}"

    /** 届いた要求。 */
    val requests = mutableListOf<String>()

    /** null でなければ、何を聞かれてもこの番号で答える。 */
    var failure: Int? = null

    /** null でなければ、何を聞かれてもこの中身で答える。 */
    var page: String? = null

    /** 答える直前に呼ぶ。同期の途中で端末の案を変えるのに使う。 */
    var beforeAnswer: (path: String) -> Unit = {}

    override fun before() {
        thread(isDaemon = true) {
            try {
                while (true) socket.accept().use(::answer)
            } catch (_: SocketException) {
                // テストが終わって閉じた
            }
        }
    }

    override fun after() = socket.close()

    private fun answer(client: Socket) {
        val input = client.getInputStream().bufferedReader()
        val (method, path) = input.readLine().split(' ')
        val headers = generateSequence(input::readLine).takeWhile(String::isNotEmpty).toList()
        fun header(name: String) = headers.firstOrNull { it.startsWith("$name:", ignoreCase = true) }
            ?.substringAfter(':')?.trim()
        // 長さは文字ではなくバイトで届く
        val length = header("Content-Length")?.toInt() ?: 0
        val body = buildString { while (toString().toByteArray().size < length) append(input.read().toChar()) }
        requests += "$method $path"
        beforeAnswer(path)
        val status = failure ?: if (header("Authorization") == "Bearer $TOKEN") 200 else 401
        val text = when {
            status != 200 -> ""
            page != null -> page.orEmpty()
            method == "POST" -> change(Json.parseToJsonElement(body).jsonObject.getValue("changes").jsonArray)
            else -> sync(path)
        }.toByteArray()
        client.getOutputStream().apply {
            write("HTTP/1.1 $status x\r\nContent-Length: ${text.size}\r\nConnection: close\r\n\r\n".toByteArray())
            write(text)
            flush()
        }
    }

    /** サーバーの側で案を入れるか、変える。 */
    fun write(id: String, vararg values: Pair<String, JsonElement>) {
        val before = rows.remove(id) ?: EMPTY
        rows[id] = JsonObject(before + mapOf("id" to JsonPrimitive(id)) + values + ("seq" to JsonPrimitive(++lastSeq)))
    }

    fun row(id: String): JsonObject? = rows[id]

    fun clear() = rows.clear()

    private fun change(changes: JsonArray): String {
        val results = changes.map { it.jsonObject }.map { change ->
            val item = change["item"]?.jsonObject
            val id = (item ?: change).text("id")
            val row = rows[id]
            val result = when {
                item != null && row != null -> "duplicate"

                item != null -> "applied".also { write(id, *item.toList().toTypedArray()) }

                row == null -> "not_found"

                change.text("updatedAt") <= row.text("updatedAt") -> "stale"

                else -> "applied".also {
                    val set = change.getValue("set").jsonObject.toList() +
                        ("updatedAt" to change.getValue("updatedAt"))
                    write(id, *set.toTypedArray())
                }
            }
            """{"id": "$id", "result": "$result"}"""
        }
        return """{"results": [${results.joinToString()}]}"""
    }

    private fun sync(path: String): String {
        val query = path.substringAfter('?').split('&').associate { it.substringBefore('=') to it.substringAfter('=') }
        val after = query.getValue("after").toLong()
        val rest = rows.values.filter { it.getValue("seq").jsonPrimitive.long > after }
        val page = rest.take(PAGE)
        val seq = page.lastOrNull()?.getValue("seq") ?: JsonPrimitive(after)
        return """{"items": ${JsonArray(page)}, "lastSeq": $seq, "hasMore": ${rest.size > PAGE}}"""
    }

    private fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content

    private companion object {
        /** 分けて受け取るところも通るよう、小さくしておく。 */
        const val PAGE = 2

        val EMPTY = buildJsonObject {
            put("source", "claude")
            put("title", "題")
            put("line", "")
            put("note", "")
            put("field", JsonNull)
            put("size", JsonNull)
            put("details", JsonNull)
            put("state", "proposed")
            put("wasStarted", false)
            put("duoProjectId", JsonNull)
            put("createdAt", "2026-12-28T00:00:00.000Z")
            put("updatedAt", "2026-12-28T00:00:00.000Z")
        }
    }
}
