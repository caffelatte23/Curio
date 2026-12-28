package io.github.caffelatte23.curio.ui

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingStoreTest {
    @get:Rule
    val settings = SettingsFile()

    @Test
    fun `案内は一度だけ出す`() = runBlocking {
        settings.open {
            val store = OnboardingStore(it)
            assertFalse(store.finished.first())
            store.finish()
        }
        settings.open { assertTrue(OnboardingStore(it).finished.first()) }
    }
}
