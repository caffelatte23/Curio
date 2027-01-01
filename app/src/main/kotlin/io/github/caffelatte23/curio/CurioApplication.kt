package io.github.caffelatte23.curio

import android.app.Application
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import io.github.caffelatte23.curio.item.CurioDatabase
import io.github.caffelatte23.curio.item.ItemRepository
import io.github.caffelatte23.curio.sync.SyncStore
import io.github.caffelatte23.curio.sync.TokenCipher
import io.github.caffelatte23.curio.ui.OnboardingStore
import io.github.caffelatte23.curio.ui.theme.ThemeStore

class CurioApplication : Application() {
    val repository: ItemRepository by lazy { ItemRepository(CurioDatabase.open(this).itemDao()) }
    val themeStore: ThemeStore by lazy { ThemeStore(settings) }
    val onboardingStore: OnboardingStore by lazy { OnboardingStore(settings) }

    val syncStore: SyncStore by lazy { SyncStore(settings, TokenCipher()) }

    /** 同じファイルを2つ開くと落ちるので、設定はすべてこれ1つに入れる。 */
    private val settings by lazy {
        PreferenceDataStoreFactory.create { preferencesDataStoreFile("settings") }
    }
}
