package io.github.caffelatte23.curio.ui

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import org.junit.rules.TemporaryFolder

/** テストごとに作る、設定のファイル。[open] を2度呼ぶと、アプリを開き直したのと同じになる。 */
class SettingsFile : TemporaryFolder() {
    suspend fun open(use: suspend (DataStore<Preferences>) -> Unit) {
        val job = Job()
        use(
            PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
                root.resolve("settings.preferences_pb")
            },
        )
        job.cancelAndJoin()
    }
}
