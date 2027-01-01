package io.github.caffelatte23.curio.item

import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test

class ItemRepositoryTest {
    @get:Rule
    val database = TestDatabase()

    private val dao get() = database.dao
    private var now = T0
    private val clock = object : Clock() {
        override fun instant(): Instant = now
        override fun getZone() = ZoneOffset.UTC
        override fun withZone(zone: java.time.ZoneId?) = this
    }
    private val repository by lazy { ItemRepository(dao, clock, onQueue = { queues++ }) }
    private var queues = 0

    @Test
    fun `自分の案は、番号なしで箱に入る`() = runBlocking {
        val item = repository.add(ItemSource.Share, ItemDraft("題", "ひとこと"))

        assertEquals(item, dao.findById(item.id))
        assertEquals(ItemState.Box, item.state)
        assertEquals(T0, item.createdAt)
        assertEquals(T0, item.updatedAt)
        assertNull(item.seq)
    }

    @Test
    fun `Claudeの案は端末では作れない`() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.add(ItemSource.Claude, ItemDraft("題")) }
        }
    }

    @Test
    fun `変えると updatedAt が進み、取り消すと値だけが元に戻る`() = runBlocking {
        val item = repository.add(ItemSource.Manual, ItemDraft("題"))

        now = T0.plusSeconds(1)
        val change = repository.change(item.id) { it.moveTo(ItemState.Started) }
        assertEquals(item, change.before)
        assertEquals(item.copy(state = ItemState.Started, updatedAt = now), dao.findById(item.id))

        now = T0.plusSeconds(2)
        repository.undo(change)
        assertEquals(item.copy(updatedAt = now), dao.findById(item.id))
    }

    @Test
    fun `取り消しても、あとから変わったほかの項目は残る`() = runBlocking {
        val item = repository.add(ItemSource.Manual, ItemDraft("題"))
        val change = repository.change(item.id) { it.moveTo(ItemState.Started) }
        repository.change(item.id) { it.copy(note = "メモ") }
        dao.update(dao.findById(item.id)!!.copy(seq = 42))

        val undone = repository.undo(change).after

        assertEquals(ItemState.Box, undone.state)
        assertEquals("メモ", undone.note)
        assertEquals(42L, undone.seq)
    }

    @Test
    fun `次の変更のあとに前の変更を取り消しても、状態は飛ばない`() = runBlocking {
        val item = repository.add(ItemSource.Manual, ItemDraft("題"))
        val start = repository.change(item.id) { it.moveTo(ItemState.Started) }
        val back = repository.change(item.id) { it.moveTo(ItemState.Box) }
        repository.change(item.id) { it.moveTo(ItemState.Started).moveTo(ItemState.Designing) }

        for (old in listOf(start, back)) {
            val current = repository.undo(old).after
            assertEquals(ItemState.Designing, current.state)
            assertEquals(true, current.wasStarted)
        }
    }

    @Test
    fun `中身が変わらなければ、updatedAt も進まず、送りもしない`() = runBlocking {
        val item = repository.add(ItemSource.Manual, ItemDraft("題"))
        now = T0.plusSeconds(1)

        repository.change(item.id) { it.copy(note = it.note) }

        assertEquals(item, dao.findById(item.id))
        assertEquals(1, queued().size)
        assertEquals(1, queues)
    }

    @Test
    fun `端末の時計が戻っても、updatedAt は必ず進む`() = runBlocking {
        val item = repository.add(ItemSource.Manual, ItemDraft("題"))
        now = T0.minusSeconds(60)

        val first = repository.change(item.id) { it.copy(note = "1") }.after
        val second = repository.change(item.id) { it.copy(note = "2") }.after

        assertEquals(T0.plusMillis(1), first.updatedAt)
        assertEquals(T0.plusMillis(2), second.updatedAt)
    }

    @Test
    fun `入れた案は、そのまま送る列に入る`() = runBlocking {
        val item = repository.add(ItemSource.Share, ItemDraft("題", field = "CLI", size = ItemSize.Month))

        assertEquals(
            listOf(
                json(
                    """
                    {"op": "create", "item": {"id": "${item.id}", "source": "share", "title": "題", "line": "",
                     "note": "", "field": "CLI", "size": "month", "state": "box", "wasStarted": false,
                     "createdAt": "2026-12-28T00:00:00.000Z", "updatedAt": "2026-12-28T00:00:00.000Z"}}
                    """,
                ),
            ),
            queued(),
        )
    }

    @Test
    fun `変えた項目だけが送る列に入り、取り消すと元に戻す変更が足される`() = runBlocking {
        val item = repository.add(ItemSource.Manual, ItemDraft("題", field = "CLI", size = ItemSize.Month))

        val change = repository.change(item.id) {
            it.copy(title = "題2", line = "一言", note = "メモ", field = null, size = null, state = ItemState.Started)
        }
        repository.undo(change)

        assertEquals(3, queues)
        assertEquals(
            listOf(
                json(
                    """
                    {"op": "update", "id": "${item.id}", "updatedAt": "2026-12-28T00:00:00.001Z", "set":
                     {"title": "題2", "line": "一言", "note": "メモ", "field": null, "size": null, "state": "started"}}
                    """,
                ),
                json(
                    """
                    {"op": "update", "id": "${item.id}", "updatedAt": "2026-12-28T00:00:00.002Z", "set":
                     {"title": "題", "line": "", "note": "", "field": "CLI", "size": "month", "state": "box"}}
                    """,
                ),
            ),
            queued().drop(1),
        )
    }

    @Test
    fun `箱に戻すと、一度着手した印も送る`() = runBlocking {
        val item = repository.add(ItemSource.Manual, ItemDraft("題"))
        repository.change(item.id) { it.moveTo(ItemState.Started) }
        repository.change(item.id) { it.moveTo(ItemState.Box) }

        assertEquals(json("""{"state": "box", "wasStarted": true}"""), queued().last().getValue("set"))
    }

    private suspend fun queued(): List<JsonObject> = dao.queued(100).map { json(it.payload) }

    private fun json(text: String) = Json.parseToJsonElement(text).jsonObject
}
