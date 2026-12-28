package io.github.caffelatte23.curio.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class LabelsTest {
    @Test
    fun `20字を超える題名だけを縮め、絵文字の途中では切らない`() {
        assertEquals("あ".repeat(20), "あ".repeat(20).shorten())
        assertEquals("あ".repeat(20) + "…", "あ".repeat(21).shorten())
        assertEquals("💡".repeat(20) + "…", "💡".repeat(21).shorten())
    }
}
