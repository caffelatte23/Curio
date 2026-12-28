package io.github.caffelatte23.curio.item

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemStateTest {
    @Test
    fun `移れる状態は、設計の図と同じ`() {
        val diagram = File("../docs/design.md").readText()
            .substringAfter("stateDiagram-v2").substringBefore("```")
        val designed = Regex("""^\s*(\w+) --> (\w+)""", RegexOption.MULTILINE).findAll(diagram)
            .map { it.groupValues[1] to it.groupValues[2] }.toSet()
        val implemented = ItemState.entries.flatMap { from -> from.next.map { from.wire to it.wire } }.toSet()

        assertTrue(designed.isNotEmpty())
        assertEquals(designed, implemented)
    }

    @Test
    fun `箱から形になったまで進んでも、一度着手の印は付かない`() {
        val done = listOf(ItemState.Started, ItemState.Designing, ItemState.Building, ItemState.Done)
            .fold(item(state = ItemState.Box), ItemEntity::moveTo)

        assertEquals(item(state = ItemState.Done), done)
    }

    @Test
    fun `止まった案は箱に戻り、一度着手の印が残る`() {
        for (state in ItemState.entries.filter { it.isInProgress }) {
            val returned = item(state = state).moveTo(ItemState.Box)
            assertEquals(item(state = ItemState.Box, wasStarted = true), returned)
            assertTrue(returned.moveTo(ItemState.Started).wasStarted)
        }
    }

    @Test
    fun `採用した案には、一度着手の印が付かない`() {
        assertEquals(item(state = ItemState.Box), item(state = ItemState.Proposed).moveTo(ItemState.Box))
    }

    @Test
    fun `図にない移り方はできない`() {
        assertThrows(IllegalArgumentException::class.java) {
            item(state = ItemState.Box).moveTo(ItemState.Done)
        }
    }
}
