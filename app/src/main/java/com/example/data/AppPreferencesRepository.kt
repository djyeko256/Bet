package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "pitchedge_prefs")

data class AppPreferences(
    val isDarkTheme: Boolean = true,
    val unlockedTierIds: Set<String> = emptySet()
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val UNLOCKED_TIER_IDS = stringSetPreferencesKey("unlocked_tier_ids")
    }

    val preferencesFlow: Flow<AppPreferences> = context.appDataStore.data.map { prefs ->
        AppPreferences(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
            unlockedTierIds = prefs[Keys.UNLOCKED_TIER_IDS] ?: emptySet()
        )
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.appDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = isDark
        }
    }

    suspend fun unlockTier(tierId: String) {
        context.appDataStore.edit { prefs ->
            val current = prefs[Keys.UNLOCKED_TIER_IDS] ?: emptySet()
            prefs[Keys.UNLOCKED_TIER_IDS] = current + tierId
        }
    }
}
