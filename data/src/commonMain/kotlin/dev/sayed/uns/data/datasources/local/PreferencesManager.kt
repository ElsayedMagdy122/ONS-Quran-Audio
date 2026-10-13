package dev.sayed.uns.data.datasources.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.sayed.uns.entity.User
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
        val USER_ID_KEY = stringPreferencesKey("cached_user_id")
        val USER_NAME_KEY = stringPreferencesKey("cached_user_name")
        val USER_EMAIL_KEY = stringPreferencesKey("cached_user_email")
        val USER_AVATAR_KEY = stringPreferencesKey("cached_user_avatar")
        val USER_CREATED_AT_KEY = longPreferencesKey("cached_user_created_at")
        val LAST_DONATION_PROMPT_TIME_KEY = longPreferencesKey("last_donation_prompt_time")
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

    val lastDonationPromptTimeFlow: Flow<Long> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.LAST_DONATION_PROMPT_TIME_KEY] ?: 0L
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

    suspend fun setLastDonationPromptTime(timeMs: Long) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_DONATION_PROMPT_TIME_KEY] = timeMs
        }
    }

    suspend fun saveCachedUser(user: User) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_ID_KEY] = user.id
            preferences[PreferencesKeys.USER_NAME_KEY] = user.name
            preferences[PreferencesKeys.USER_EMAIL_KEY] = user.email
            user.profilePictureUrl?.let { preferences[PreferencesKeys.USER_AVATAR_KEY] = it }
                ?: preferences.remove(PreferencesKeys.USER_AVATAR_KEY)
            preferences[PreferencesKeys.USER_CREATED_AT_KEY] = user.createdAt
        }
    }

    suspend fun getCachedUser(): User? {
        val preferences = dataStore.data.first()
        val id = preferences[PreferencesKeys.USER_ID_KEY] ?: return null
        val name = preferences[PreferencesKeys.USER_NAME_KEY] ?: ""
        val email = preferences[PreferencesKeys.USER_EMAIL_KEY] ?: ""
        val avatar = preferences[PreferencesKeys.USER_AVATAR_KEY]
        val createdAt = preferences[PreferencesKeys.USER_CREATED_AT_KEY] ?: 0L

        return User(
            id = id,
            name = name,
            email = email,
            profilePictureUrl = avatar,
            createdAt = createdAt
        )
    }

    suspend fun clearCachedUser() {
        dataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.USER_ID_KEY)
            preferences.remove(PreferencesKeys.USER_NAME_KEY)
            preferences.remove(PreferencesKeys.USER_EMAIL_KEY)
            preferences.remove(PreferencesKeys.USER_AVATAR_KEY)
            preferences.remove(PreferencesKeys.USER_CREATED_AT_KEY)
        }
    }
}
