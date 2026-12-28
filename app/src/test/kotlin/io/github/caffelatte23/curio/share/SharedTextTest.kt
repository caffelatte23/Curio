package io.github.caffelatte23.curio.share

import io.github.caffelatte23.curio.item.ItemDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedTextTest {
    @Test
    fun `1行目が題名、残りがひとことになる`() {
        assertEquals(ItemDraft("題", "2行目\n3行目"), SharedText(null, "\n 題 \n\n2行目\n3行目\n").draft)
        assertEquals(ItemDraft("題"), SharedText(null, "題").draft)
    }

    @Test
    fun `件名があれば題名にし、文と重なる分は繰り返さない`() {
        assertEquals(ItemDraft("ページ名", "https://example.com"), SharedText("ページ名", "https://example.com").draft)
        assertEquals(ItemDraft("題", "続き"), SharedText("題", "題\n続き").draft)
        assertEquals(ItemDraft("題"), SharedText("題", null).draft)
        assertEquals(ItemDraft("題", "題材を探す"), SharedText("題", "題材を探す").draft)
    }

    @Test
    fun `空の共有は、題名を入れるまで箱に入れられない`() {
        assertFalse(SharedText(null, null).draft.isValid)
        assertFalse(SharedText(" ", " \n ").draft.isValid)
    }

    @Test
    fun `題名を1行目から入れたかが分かる`() {
        assertTrue(SharedText(null, "題\n続き").titleFromFirstLine)
        assertFalse(SharedText("題", "題\n続き").titleFromFirstLine)
        assertFalse(SharedText(null, null).titleFromFirstLine)
    }
}
