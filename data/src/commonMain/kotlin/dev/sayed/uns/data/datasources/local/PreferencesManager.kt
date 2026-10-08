package dev.sayed.uns.data.datasources.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class PreferencesManager(
    private val dataStore: DataStore<Preferences>
) {
    private object PreferencesKeys {
        val LANGUAGE_KEY = stringPreferencesKey("app_language")
        val THEME_KEY = stringPreferencesKey("app_theme")
        val IS_GUEST_KEY = booleanPreferencesKey("is_guest")
    }

    private val coroutineScope = CoroutineScope(Dispatchers.Default)

    val languageFlow: Flow<String> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.LANGUAGE_KEY] ?: "ar"
        }

    val themeFlow: StateFlow<String> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.THEME_KEY] ?: "dark"
        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.Eagerly,
            initialValue = "dark"
        )

    val isGuestFlow: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.IS_GUEST_KEY] ?: false
        }

    val isArabicFlow: Flow<Boolean> = languageFlow.map { it == "ar" }

    suspend fun isArabic(): Boolean = languageFlow.first() == "ar"

    suspend fun setLanguage(language: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE_KEY] = language
        }
    }

    suspend fun setTheme(theme: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_KEY] = theme
        }
    }

    suspend fun setGuestState(isGuest: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_GUEST_KEY] = isGuest
        }
    }
}
