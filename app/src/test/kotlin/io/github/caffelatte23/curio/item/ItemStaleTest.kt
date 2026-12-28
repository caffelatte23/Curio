package io.github.caffelatte23.curio.item

import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemStaleTest {
    private val tenDaysLater = T0 + Duration.ofDays(10)

    @Test
    fun `進行中の案だけが、うごいていない案になる`() {
        val stale = ItemState.entries.filter { item(state = it).isStale(tenDaysLater) }
        assertEquals(listOf(ItemState.Started, ItemState.Designing, ItemState.Building), stale)
    }

    @Test
    fun `ちょうど10日から、うごいていない案になる`() {
        val item = item(state = ItemState.Started)
        assertFalse(item.isStale(tenDaysLater.minusMillis(1)))
        assertTrue(item.isStale(tenDaysLater))
    }
}
