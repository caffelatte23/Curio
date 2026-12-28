package io.github.caffelatte23.curio.ui.theme

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ThemeStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `はじめは夜の美術館`() = runBlocking {
        open { assertEquals(ThemeSetting(AppTheme.Night, nightWhenDark = false), ThemeStore(it).setting.first()) }
    }

    @Test
    fun `選んだテーマは、アプリを開き直しても残る`() = runBlocking {
        val setting = ThemeSetting(AppTheme.Celadon, nightWhenDark = true)
        open { ThemeStore(it).save(setting) }
        open { assertEquals(setting, ThemeStore(it).setting.first()) }
    }

    @Test
    fun `知らない名前が残っていたら、夜の美術館にする`() = runBlocking {
        open { store ->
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

    /** 同じファイルを開き直せるように、使い終わったら閉じる。 */
    private suspend fun open(use: suspend (DataStore<Preferences>) -> Unit) {
        val job = Job()
        use(
            PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
                folder.root.resolve("settings.preferences_pb")
            },
        )
        job.cancelAndJoin()
    }
}
