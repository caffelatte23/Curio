package io.github.caffelatte23.curio

import android.app.Application
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import io.github.caffelatte23.curio.item.CurioDatabase
import io.github.caffelatte23.curio.item.ItemRepository
import io.github.caffelatte23.curio.sync.ArrivalNotifier
import io.github.caffelatte23.curio.sync.SyncScheduler
import io.github.caffelatte23.curio.sync.SyncStore
import io.github.caffelatte23.curio.sync.Synchronizer
import io.github.caffelatte23.curio.sync.TokenCipher
import io.github.caffelatte23.curio.ui.OnboardingStore
import io.github.caffelatte23.curio.ui.theme.ThemeStore

class CurioApplication : Application() {
    val repository: ItemRepository by lazy { ItemRepository(dao, onQueue = syncScheduler::soon) }
    val themeStore: ThemeStore by lazy { ThemeStore(settings) }
    val onboardingStore: OnboardingStore by lazy { OnboardingStore(settings) }

    val syncStore: SyncStore by lazy { SyncStore(settings, TokenCipher()) }
    val synchronizer: Synchronizer by lazy { Synchronizer(dao, syncStore, arrivalNotifier::notify) }
    val arrivalNotifier: ArrivalNotifier by lazy { ArrivalNotifier(this, settings) }
    val syncScheduler: SyncScheduler by lazy { SyncScheduler(this) }

    private val dao by lazy { CurioDatabase.open(this).itemDao() }

    /** 同じファイルを2つ開くと落ちるので、設定はすべてこれ1つに入れる。 */
    private val settings by lazy {
        PreferenceDataStoreFactory.create { preferencesDataStoreFile("settings") }
    }
}
