package io.github.caffelatte23.curio.sync

import io.github.caffelatte23.curio.item.T0
import io.github.caffelatte23.curio.ui.SettingsFile
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

private fun newKey(): SecretKey = KeyGenerator.getInstance("AES").generateKey()

private val testKey = newKey()

/** 端末の鍵の代わりに、手元で作った鍵を使う。 */
val TestCipher = TokenCipher { testKey }

class SyncStoreTest {
    @get:Rule
    val settings = SettingsFile()

    @get:Rule
    val server = FakeServer()

    private val connection = Connection("https://curio.test", "ひみつ")

    private fun test(cipher: TokenCipher = TestCipher, run: suspend SyncStore.() -> Unit) = runBlocking {
        settings.open { SyncStore(it, cipher).run() }
    }

    @Test
    fun `つなぐ先は、開き直しても残り、トークンはそのままでは書かれない`() {
        test {
            assertNull(connection.first())
            connect(this@SyncStoreTest.connection)
        }
        test { assertEquals(this@SyncStoreTest.connection, connection.first()) }

        val file = settings.root.walk().filter { it.isFile }.single().readText()
        assertFalse("ひみつ" in file)
    }

    @Test
    fun `鍵が変わって読めなくなったら、つないでいないのと同じになる`() {
        test { connect(this@SyncStoreTest.connection) }

        val other = newKey()
        test(TokenCipher { other }) { assertNull(connection.first()) }
    }

    @Test
    fun `つなぐ先を変えたときだけ、初めから受け取り直す`() = test {
        connect(this@SyncStoreTest.connection)
        saveLastSeq(5)

        connect(this@SyncStoreTest.connection.copy(token = "新しいトークン"))
        assertEquals(5L, lastSeq())

        connect(this@SyncStoreTest.connection.copy(url = "https://other.test"))
        assertEquals(0L, lastSeq())
    }

    @Test
    fun `失敗しても前の同期の時刻は残り、うまくいくと失敗が消える`() = test {
        saveSuccess(T0)
        saveProblem(SyncProblem.WrongToken)
        assertEquals(SyncStatus(T0, SyncProblem.WrongToken), status.first())

        saveSuccess(T0.plusSeconds(1))
        assertEquals(SyncStatus(T0.plusSeconds(1)), status.first())
    }

    @Test
    fun `URLの書き方の違いをそろえ、暗号化されない道は断る`() {
        val expected = "https://curio.me.workers.dev"
        listOf(
            expected,
            " $expected/ \n",
            "$expected/mcp",
            "curio.me.workers.dev",
        ).forEach { assertEquals(expected, serverUrl(it)) }
        assertEquals("https://curio.test:8443", serverUrl("https://curio.test:8443"))

        listOf("", "http://curio.test", "https://", "あいう", "ftp://curio.test", "curio test").forEach {
            assertNull(it, serverUrl(it))
        }
    }

    @Test
    fun `URLが違えば、つなぎに行かず保存もしない`() = test {
        assertEquals(ConnectResult.BadUrl, tryConnect(server.url, TOKEN))
        assertEquals(emptyList<String>(), server.requests)
        assertNull(connection.first())
    }

    @Test
    fun `つながったときだけ保存する`() = test {
        assertEquals(ConnectResult.Unreachable, tryConnect("https://127.0.0.1:1", TOKEN))
        assertEquals(ConnectResult.WrongToken, tryConnect(Connection(server.url, "wrong")))
        server.failure = 404
        assertEquals(ConnectResult.Unreachable, tryConnect(Connection(server.url, TOKEN)))
        assertNull(connection.first())

        server.failure = null
        assertEquals(ConnectResult.Connected, tryConnect(Connection(server.url, TOKEN)))
        assertEquals(Connection(server.url, TOKEN), connection.first())
    }

    @Test
    fun `Curioではないサーバーには、つながらない`() = test {
        server.page = "<html></html>"
        assertEquals(ConnectResult.Unreachable, tryConnect(Connection(server.url, TOKEN)))
    }
}
