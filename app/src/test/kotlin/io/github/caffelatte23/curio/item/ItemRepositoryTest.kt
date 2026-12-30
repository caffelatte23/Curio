package io.github.caffelatte23.curio.item

import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ItemRepositoryTest {
    private val dao = FakeItemDao()
    private var now = T0
    private val clock = object : Clock() {
        override fun instant(): Instant = now
        override fun getZone() = ZoneOffset.UTC
        override fun withZone(zone: java.time.ZoneId?) = this
    }
    private val repository = ItemRepository(dao, clock)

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
    fun `中身が変わらなければ、updatedAt も進まず、書き込みもしない`() = runBlocking {
        val item = repository.add(ItemSource.Manual, ItemDraft("題"))
        now = T0.plusSeconds(1)

        repository.change(item.id) { it.copy(note = it.note) }

        assertEquals(item, dao.findById(item.id))
        assertEquals(0, dao.updates)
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
}

private class FakeItemDao : ItemDao {
    private val items = mutableMapOf<String, ItemEntity>()
    var updates = 0
        private set

    override suspend fun findById(id: String) = items[id]

    override suspend fun insert(item: ItemEntity) {
        check(items.put(item.id, item) == null)
    }

    override suspend fun update(item: ItemEntity) {
        updates++
        checkNotNull(items.replace(item.id, item))
    }

    override fun observeByState(states: List<ItemState>): Flow<List<ItemEntity>> = error("使わない")

    override fun observeById(id: String): Flow<ItemEntity?> = error("使わない")
}
