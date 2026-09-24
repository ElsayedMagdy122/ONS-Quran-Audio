package dev.sayed.uns.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class PreferencesManager(
    private val dataStore: DataStore<Preferences>
) {
    private object PreferencesKeys {
        val LANGUAGE_KEY = stringPreferencesKey("app_language")
    }

    val languageFlow: Flow<String> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.LANGUAGE_KEY] ?: "ar"
        }

    val isArabicFlow: Flow<Boolean> = languageFlow.map { it == "ar" }

    suspend fun isArabic(): Boolean = languageFlow.first() == "ar"

    suspend fun setLanguage(language: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE_KEY] = language
        }
    }
}
