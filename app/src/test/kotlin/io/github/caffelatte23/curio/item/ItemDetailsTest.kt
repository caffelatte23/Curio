package io.github.caffelatte23.curio.item

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class ItemDetailsTest {
    private fun parse(details: String?) = ItemEntity(
        id = "1",
        source = ItemSource.Claude,
        title = "案",
        line = "",
        note = "",
        field = null,
        size = null,
        details = details,
        state = ItemState.Proposed,
        wasStarted = false,
        duoProjectId = null,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH,
        seq = 1,
    ).parseDetails()

    @Test
    fun `学べることと最初の一歩を読む`() {
        assertEquals(ItemDetails(listOf("a"), listOf("b", "c")), parse("""{"learn":["a"],"steps":["b","c"],"x":1}"""))
        assertEquals(ItemDetails(learn = listOf("a")), parse("""{"learn":["a"]}"""))
    }

    @Test
    fun `ないときと読めないときは空にする`() {
        listOf(null, "", "{", """{"learn":1}""").forEach { assertEquals(ItemDetails(), parse(it)) }
    }
}
