package io.github.caffelatte23.curio.ui

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** 初回起動の案内を、一度だけ出す。 */
class OnboardingStore(private val preferences: DataStore<Preferences>) {
    val finished: Flow<Boolean> = preferences.data.map { it[FINISHED] ?: false }.distinctUntilChanged()

    suspend fun finish() {
        preferences.edit { it[FINISHED] = true }
    }

    private companion object {
        val FINISHED = booleanPreferencesKey("onboarding_finished")
    }
}
