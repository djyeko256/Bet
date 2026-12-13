package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "pitchedge_prefs")

data class AppPreferences(
    val isDarkTheme: Boolean = true
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val preferencesFlow: Flow<AppPreferences> = context.appDataStore.data.map { prefs ->
        AppPreferences(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true
        )
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.appDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = isDark
        }
    }
}
