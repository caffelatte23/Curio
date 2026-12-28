package io.github.caffelatte23.curio.item

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UlidTest {
    @Test
    fun `時刻の部分は、ULIDの仕様の例と同じになる`() {
        assertEquals("01ARYZ6S41", newUlid(Instant.ofEpochMilli(1469918176385)).take(10))
    }

    @Test
    fun `26文字で、紛らわしい文字を含まない`() {
        repeat(100) { assertTrue(newUlid(T0).matches(Regex("[0-7][0-9A-HJKMNP-TV-Z]{25}"))) }
    }

    @Test
    fun `あとで作ったIDほど後ろに並び、同じ時刻でも重ならない`() {
        assertTrue(newUlid(T0) < newUlid(T0.plusMillis(1)))
        assertEquals(1000, List(1000) { newUlid(T0) }.toSet().size)
    }
}
