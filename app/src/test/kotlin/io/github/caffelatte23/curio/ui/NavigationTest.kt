package io.github.caffelatte23.curio.ui

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NavigationTest {
    private val stack = mutableListOf<NavKey>(BoxScreen)

    @Test
    fun `進行中へ移ると、戻る先は箱になる`() {
        stack.switchTo(Tab.Progress)
        assertEquals(listOf(BoxScreen, ProgressScreen), stack)
        assertEquals(Tab.Progress, stack.currentTab())
    }

    @Test
    fun `タブを何度切り替えても、履歴はたまらない`() {
        repeat(3) {
            stack.switchTo(Tab.Progress)
            stack.switchTo(Tab.Box)
        }
        assertEquals(listOf(BoxScreen), stack)
    }

    @Test
    fun `タブの上に開いた画面では、どのタブでもない`() {
        stack.add(ItemDetailScreen("1"))
        assertNull(stack.currentTab())
    }
}
