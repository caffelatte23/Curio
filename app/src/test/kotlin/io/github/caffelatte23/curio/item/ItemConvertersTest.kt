package io.github.caffelatte23.curio.item

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemConvertersTest {
    @Test
    fun `日時はミリ秒3桁で書き、文字列でも時刻の順に並ぶ`() {
        assertEquals("2026-12-28T00:00:00.000Z", ItemConverters.fromInstant(T0))
        assertTrue(ItemConverters.fromInstant(T0) < ItemConverters.fromInstant(T0.plusMillis(1)))
        assertEquals(T0, ItemConverters.toInstant("2026-12-28T00:00:00Z"))
    }

    @Test
    fun `保存する値は、詳細設計のSQLが許す値と同じ`() {
        val sql = java.io.File("../docs/spec.md").readText().substringAfter("```sql").substringBefore("```")
        fun allowed(column: String) = Regex("""CHECK \($column IN\s*\(([^)]*)\)""").find(sql)!!
            .groupValues[1].split(",").map { it.trim(' ', '\n', '\'') }

        assertEquals(allowed("state"), ItemState.entries.map(ItemConverters::fromState))
        assertEquals(allowed("source"), ItemSource.entries.map(ItemConverters::fromSource))
        assertEquals(allowed("size"), ItemSize.entries.map(ItemConverters::fromSize))
    }

    @Test
    fun `書いた値は元に戻る`() {
        ItemState.entries.forEach { assertEquals(it, ItemConverters.toState(ItemConverters.fromState(it))) }
        ItemSource.entries.forEach { assertEquals(it, ItemConverters.toSource(ItemConverters.fromSource(it))) }
        ItemSize.entries.forEach { assertEquals(it, ItemConverters.toSize(ItemConverters.fromSize(it))) }
    }
}
