package io.github.caffelatte23.curio.sync

import io.github.caffelatte23.curio.item.ItemDraft
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.item.ItemRepository
import io.github.caffelatte23.curio.item.ItemSource
import io.github.caffelatte23.curio.item.ItemState
import io.github.caffelatte23.curio.item.T0
import io.github.caffelatte23.curio.item.TestDatabase
import io.github.caffelatte23.curio.item.moveTo
import io.github.caffelatte23.curio.ui.SettingsFile
import java.io.IOException
import java.time.Clock
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test

class SynchronizerTest {
    @get:Rule
    val database = TestDatabase()

    @get:Rule
    val server = FakeServer()

    @get:Rule
    val settings = SettingsFile()

    private val dao get() = database.dao
    private val repository by lazy {
        ItemRepository(dao, Clock.fixed(T0.plusSeconds(60), ZoneOffset.UTC))
    }

    private fun test(run: suspend Synchronizer.(SyncStore) -> Unit) = runBlocking {
        settings.open { preferences ->
            val store = SyncStore(preferences, TestCipher)
            Synchronizer(dao, store, { arrived += it }, Clock.fixed(T0, ZoneOffset.UTC)).run(store)
        }
    }

    private val arrived = mutableListOf<ItemEntity>()

    /** 戻り値は、新しく届いたと知らせた案。 */
    private suspend fun Synchronizer.exchange(token: String = TOKEN): List<ItemEntity> {
        arrived.clear()
        sync(CurioServer(Connection(server.url, token)))
        return arrived.toList()
    }

    private fun onServer(id: String, key: String) = server.row(id)?.getValue(key)?.jsonPrimitive?.content

    @Test
    fun `端末の案と変更が届き、番号が付いて戻ってくる`() = test {
        val item = repository.add(ItemSource.Manual, ItemDraft("電気代"))
        val note = repository.change(item.id) { it.copy(note = "メモ") }.after

        assertEquals(emptyList<Any>(), exchange())

        assertEquals("電気代", onServer(item.id, "title"))
        assertEquals(note.copy(seq = 2), dao.findById(item.id))
        assertEquals(emptyList<Any>(), dao.queued(1))
    }

    @Test
    fun `100件より多くても、全部届く`() = test {
        repeat(101) { repository.add(ItemSource.Manual, ItemDraft("案$it")) }

        exchange()

        assertEquals(2, server.requests.count { it.startsWith("POST") })
        assertEquals(emptyList<Any>(), dao.queued(1))
    }

    @Test
    fun `新しく届いた案だけを知らせ、次は続きから受け取る`() = test { store ->
        listOf("a", "b", "c").forEach { server.write(it) }
        server.write("d", "state" to JsonPrimitive("box"))

        assertEquals(listOf("a", "b", "c"), exchange().map { it.id })
        assertEquals(ItemState.Box, dao.findById("d")?.state)
        assertEquals(4L, store.lastSeq())

        server.write("a", "title" to JsonPrimitive("変えた題"))
        assertEquals(emptyList<Any>(), exchange())
        assertEquals("変えた題", dao.findById("a")?.title)
        assertEquals("GET /api/sync?after=4&limit=500", server.requests.last())
    }

    @Test
    fun `古い変更はサーバーの値に合わせる`() = test {
        server.write("a")
        exchange()
        server.write("a", "note" to JsonPrimitive("別の端末"), "updatedAt" to JsonPrimitive("2026-12-29T00:00:00.000Z"))

        repository.change("a") { it.copy(note = "この端末") }
        exchange()

        assertEquals("別の端末", dao.findById("a")?.note)
        assertEquals(emptyList<Any>(), dao.queued(1))
    }

    @Test
    fun `受け取る途中で変えた案は上書きせず、次の同期でサーバーの変更も入る`() = test { store ->
        listOf("a", "b", "c").forEach { server.write(it) }
        exchange()
        server.write("a", "title" to JsonPrimitive("サーバーの題"))
        server.write("b", "title" to JsonPrimitive("サーバーの題"))

        server.beforeAnswer = { path ->
            server.beforeAnswer = {}
            if (path.startsWith("/api/sync")) runBlocking { repository.change("a") { it.copy(note = "端末のメモ") } }
        }
        exchange()
        assertEquals("端末のメモ", dao.findById("a")?.note)
        assertEquals("題", dao.findById("a")?.title)
        assertEquals("サーバーの題", dao.findById("b")?.title)
        assertEquals(3L, store.lastSeq())

        exchange()
        assertEquals("端末のメモ", dao.findById("a")?.note)
        assertEquals("サーバーの題", dao.findById("a")?.title)
        assertEquals("端末のメモ", onServer("a", "note"))
    }

    @Test
    fun `途中で変えた案が古い変更だったときも、サーバーの値に合う`() = test {
        server.write("a")
        exchange()
        server.write("a", "note" to JsonPrimitive("別の端末"), "updatedAt" to JsonPrimitive("2026-12-29T00:00:00.000Z"))
        server.beforeAnswer = { path ->
            server.beforeAnswer = {}
            if (path.startsWith("/api/sync")) runBlocking { repository.change("a") { it.copy(note = "この端末") } }
        }

        exchange()
        exchange()

        assertEquals("別の端末", dao.findById("a")?.note)
    }

    @Test
    fun `サーバーが案を失っていたら、自分の案は作り直し、Claudeの案はあきらめる`() = test {
        val item = repository.add(ItemSource.Manual, ItemDraft("題"))
        server.write("claude")
        exchange()
        server.clear()

        repository.change(item.id) { it.copy(note = "メモ") }
        repository.change("claude") { it.moveTo(ItemState.Box) }
        exchange()

        assertEquals("メモ", onServer(item.id, "note"))
        assertNull(server.row("claude"))
        assertEquals(emptyList<Any>(), dao.queued(1))
    }

    @Test
    fun `つながらなければ変更を残し、次に送る`() = test {
        val item = repository.add(ItemSource.Manual, ItemDraft("題"))

        server.failure = 500
        assertThrows(IOException::class.java) { runBlocking { exchange() } }
        assertEquals(1, dao.queued(10).size)

        server.failure = null
        exchange()
        assertEquals("題", onServer(item.id, "title"))
    }

    @Test
    fun `トークンが合わなければ、何も変えずに知らせる`() = test {
        repository.add(ItemSource.Manual, ItemDraft("題"))

        assertThrows(WrongTokenException::class.java) { runBlocking { exchange("wrong") } }
        assertEquals(1, dao.queued(10).size)
    }

    @Test
    fun `同期の様子を残し、やり直す意味があるときだけ false を返す`() = test { store ->
        assertEquals(true, sync())
        assertEquals(SyncStatus(), store.status.first())

        store.connect(Connection(server.url, TOKEN))
        assertEquals(true, sync())
        assertEquals(SyncStatus(T0), store.status.first())

        server.failure = 503
        assertEquals(false, sync())
        assertEquals(SyncStatus(T0, SyncProblem.Unreachable), store.status.first())

        server.failure = 401
        assertEquals(true, sync())
        assertEquals(SyncStatus(T0, SyncProblem.WrongToken), store.status.first())
    }

    @Test
    fun `途中で失敗しても、受け取った分は知らせ、残りは次に知らせる`() = test {
        listOf("a", "b", "c").forEach { server.write(it) }
        server.beforeAnswer = { if ("after=2" in it) server.failure = 503 }

        assertThrows(IOException::class.java) { runBlocking { exchange() } }
        assertEquals(listOf("a", "b"), arrived.map { it.id })

        server.beforeAnswer = {}
        server.failure = null
        assertEquals(listOf("c"), exchange().map { it.id })
    }
}
