package io.github.caffelatte23.curio.sync

import java.io.IOException
import java.net.URI
import java.net.URISyntaxException

enum class ConnectResult { Connected, BadUrl, WrongToken, Unreachable }

/** 実際につながったときだけ、つなぐ先を保存する。 */
suspend fun SyncStore.tryConnect(url: String, token: String): ConnectResult =
    tryConnect(Connection(serverUrl(url) ?: return ConnectResult.BadUrl, token.trim()))

internal suspend fun SyncStore.tryConnect(connection: Connection): ConnectResult {
    try {
        CurioServer(connection).receive(after = 0, limit = 1)
    } catch (_: WrongTokenException) {
        return ConnectResult.WrongToken
    } catch (_: IOException) {
        return ConnectResult.Unreachable
    }
    connect(connection)
    return ConnectResult.Connected
}

/** 貼られた文字から、サーバーのURLを取り出す。コネクタに入れるURL（/mcp）を貼っても通す。 */
internal fun serverUrl(text: String): String? {
    val trimmed = text.trim()
    val uri = try {
        URI(if ("://" in trimmed) trimmed else "https://$trimmed")
    } catch (_: URISyntaxException) {
        return null
    }
    // トークンを送るので、暗号化されない道は使わない
    if (uri.scheme != "https" || uri.host == null) return null
    return "https://${uri.authority}"
}
