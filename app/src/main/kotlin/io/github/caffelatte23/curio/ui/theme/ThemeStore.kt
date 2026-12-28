package io.github.caffelatte23.curio.ui.theme

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** 選んだテーマを、アプリを閉じても残す。 */
class ThemeStore(private val preferences: DataStore<Preferences>) {
    val setting: Flow<ThemeSetting> = preferences.data.map { saved ->
        ThemeSetting(
            theme = AppTheme.entries.find { it.key == saved[THEME] } ?: AppTheme.Night,
            nightWhenDark = saved[NIGHT_WHEN_DARK] ?: false,
        )
    }.distinctUntilChanged()

    suspend fun save(setting: ThemeSetting) {
        preferences.edit {
            it[THEME] = setting.theme.key
            it[NIGHT_WHEN_DARK] = setting.nightWhenDark
        }
    }

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val NIGHT_WHEN_DARK = booleanPreferencesKey("night_when_dark")
    }
}
