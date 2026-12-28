package io.github.caffelatte23.curio.ui.theme

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.caffelatte23.curio.ui.SettingsFile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ThemeStoreTest {
    @get:Rule
    val settings = SettingsFile()

    @Test
    fun `はじめは夜の美術館`() = runBlocking {
        settings.open {
            assertEquals(ThemeSetting(AppTheme.Night, nightWhenDark = false), ThemeStore(it).setting.first())
        }
    }

    @Test
    fun `選んだテーマは、アプリを開き直しても残る`() = runBlocking {
        val setting = ThemeSetting(AppTheme.Celadon, nightWhenDark = true)
        settings.open { ThemeStore(it).save(setting) }
        settings.open { assertEquals(setting, ThemeStore(it).setting.first()) }
    }

    @Test
    fun `知らない名前が残っていたら、夜の美術館にする`() = runBlocking {
        settings.open { store ->
            store.edit { it[stringPreferencesKey("theme")] = "unknown" }
            assertEquals(AppTheme.Night, ThemeStore(store).setting.first().theme)
        }
    }

    @Test
    fun `ダークモードの間だけ夜の美術館にできる`() {
        val follows = ThemeSetting(AppTheme.Dawn, nightWhenDark = true)
        assertEquals(AppTheme.Night, follows.shown(systemIsDark = true))
        assertEquals(AppTheme.Dawn, follows.shown(systemIsDark = false))
        assertEquals(AppTheme.Dawn, ThemeSetting(AppTheme.Dawn).shown(systemIsDark = true))
    }
}
