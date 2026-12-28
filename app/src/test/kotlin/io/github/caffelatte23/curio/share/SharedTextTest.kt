package io.github.caffelatte23.curio.share

import io.github.caffelatte23.curio.item.ItemDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SharedTextTest {
    @Test
    fun `1行目が題名、残りがひとことになる`() {
        assertEquals(ItemDraft("題", "2行目\n3行目"), sharedDraft(null, "\n 題 \n\n2行目\n3行目\n"))
        assertEquals(ItemDraft("題"), sharedDraft(null, "題"))
    }

    @Test
    fun `件名があれば題名にし、文と重なる分は繰り返さない`() {
        assertEquals(ItemDraft("ページ名", "https://example.com"), sharedDraft("ページ名", "https://example.com"))
        assertEquals(ItemDraft("題", "続き"), sharedDraft("題", "題\n続き"))
        assertEquals(ItemDraft("題"), sharedDraft("題", null))
        assertEquals(ItemDraft("題", "題材を探す"), sharedDraft("題", "題材を探す"))
    }

    @Test
    fun `空の共有は、題名を入れるまで箱に入れられない`() {
        assertFalse(sharedDraft(null, null).isValid)
        assertFalse(sharedDraft(" ", " \n ").isValid)
    }
}
