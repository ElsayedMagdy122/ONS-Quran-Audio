package dev.sayed.uns.data.datasources.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.sayed.uns.data.mapper.AVATARS_BUCKET
import dev.sayed.uns.data.utils.extractStorageFileName
import dev.sayed.uns.data.utils.formatStorageUrl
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
        val FIRST_LAUNCH_TIME_KEY = longPreferencesKey("first_launch_time")
        val APP_LAUNCH_COUNT_KEY = intPreferencesKey("app_launch_count")
        val NEXT_DONATION_PROMPT_TIME_KEY = longPreferencesKey("next_donation_prompt_time")
        val HAS_DONATED_KEY = booleanPreferencesKey("has_donated")
        val IS_SUBSCRIBED_KEY = booleanPreferencesKey("is_subscribed")
        val SUBSCRIPTION_EXPIRY_KEY = longPreferencesKey("subscription_expiry")
        val USER_IS_BANNED_KEY = booleanPreferencesKey("cached_user_is_banned")
        val SELECTED_WALLPAPER_KEY = stringPreferencesKey("selected_wallpaper_url")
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

    val hasDonatedFlow: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.HAS_DONATED_KEY] ?: false
        }

    val isSubscribedFlow: StateFlow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.IS_SUBSCRIBED_KEY] ?: false
        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.Eagerly,
            initialValue = false
        )

    val subscriptionExpiryFlow: StateFlow<Long?> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.SUBSCRIPTION_EXPIRY_KEY]?.takeIf { it > 0L }
        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    val nextDonationPromptTimeFlow: Flow<Long> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.NEXT_DONATION_PROMPT_TIME_KEY] ?: 0L
        }

    val firstLaunchTimeFlow: Flow<Long> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.FIRST_LAUNCH_TIME_KEY] ?: 0L
        }

    val appLaunchCountFlow: Flow<Int> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.APP_LAUNCH_COUNT_KEY] ?: 0
        }

    val selectedWallpaperFlow: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.SELECTED_WALLPAPER_KEY]
        }

    val isArabicFlow: Flow<Boolean> = languageFlow.map { it == "ar" }

    val dailyGoalMinutesFlow: Flow<Int> = dataStore.data
        .map { preferences ->
            preferences[intPreferencesKey("daily_goal_minutes")] ?: 10
        }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        dataStore.edit { preferences ->
            preferences[intPreferencesKey("daily_goal_minutes")] = minutes
        }
    }

    suspend fun setSelectedWallpaper(wallpaperUrl: String?) {
        dataStore.edit { preferences ->
            if (wallpaperUrl.isNullOrEmpty() || wallpaperUrl == "original") {
                preferences.remove(PreferencesKeys.SELECTED_WALLPAPER_KEY)
            } else {
                preferences[PreferencesKeys.SELECTED_WALLPAPER_KEY] = wallpaperUrl
            }
        }
    }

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

    suspend fun recordAppLaunch(currentTimeMs: Long) {
        dataStore.edit { preferences ->
            val currentCount = preferences[PreferencesKeys.APP_LAUNCH_COUNT_KEY] ?: 0
            preferences[PreferencesKeys.APP_LAUNCH_COUNT_KEY] = currentCount + 1

            val firstLaunch = preferences[PreferencesKeys.FIRST_LAUNCH_TIME_KEY] ?: 0L
            if (firstLaunch == 0L) {
                preferences[PreferencesKeys.FIRST_LAUNCH_TIME_KEY] = currentTimeMs
                // Grace period: initial prompt eligibility postponed by at least 3 days
                val threeDaysMillis = 3L * 24L * 60L * 60L * 1000L
                preferences[PreferencesKeys.NEXT_DONATION_PROMPT_TIME_KEY] = currentTimeMs + threeDaysMillis
            }
        }
    }

    suspend fun setHasDonated(hasDonated: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.HAS_DONATED_KEY] = hasDonated
        }
    }

    suspend fun setSubscribed(isSubscribed: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_SUBSCRIBED_KEY] = isSubscribed
        }
    }

    suspend fun setSubscriptionExpiry(expiryMs: Long?) {
        dataStore.edit { preferences ->
            if (expiryMs != null && expiryMs > 0L) {
                preferences[PreferencesKeys.SUBSCRIPTION_EXPIRY_KEY] = expiryMs
            } else {
                preferences.remove(PreferencesKeys.SUBSCRIPTION_EXPIRY_KEY)
            }
        }
    }

    suspend fun setNextDonationPromptTime(timeMs: Long) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.NEXT_DONATION_PROMPT_TIME_KEY] = timeMs
        }
    }

    suspend fun getFirstLaunchTime(): Long = firstLaunchTimeFlow.first()

    suspend fun getAppLaunchCount(): Int = appLaunchCountFlow.first()

    suspend fun getNextDonationPromptTime(): Long = nextDonationPromptTimeFlow.first()

    suspend fun saveCachedUser(user: User) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_ID_KEY] = user.id
            preferences[PreferencesKeys.USER_NAME_KEY] = user.name
            preferences[PreferencesKeys.USER_EMAIL_KEY] = user.email
            val storedAvatar = extractStorageFileName(user.profilePictureUrl, AVATARS_BUCKET)
            storedAvatar?.let { preferences[PreferencesKeys.USER_AVATAR_KEY] = it }
                ?: preferences.remove(PreferencesKeys.USER_AVATAR_KEY)
            preferences[PreferencesKeys.USER_CREATED_AT_KEY] = user.createdAt
            preferences[PreferencesKeys.IS_SUBSCRIBED_KEY] = user.isSubscribed
            val expiry = user.subscriptionExpiry
            if (expiry != null && expiry > 0L) {
                preferences[PreferencesKeys.SUBSCRIPTION_EXPIRY_KEY] = expiry
            } else {
                preferences.remove(PreferencesKeys.SUBSCRIPTION_EXPIRY_KEY)
            }
            preferences[PreferencesKeys.USER_IS_BANNED_KEY] = user.isBanned
        }
    }

    suspend fun getCachedUser(): User? {
        val preferences = dataStore.data.first()
        val id = preferences[PreferencesKeys.USER_ID_KEY] ?: return null
        val name = preferences[PreferencesKeys.USER_NAME_KEY] ?: ""
        val email = preferences[PreferencesKeys.USER_EMAIL_KEY] ?: ""
        val rawAvatar = preferences[PreferencesKeys.USER_AVATAR_KEY]
        val avatar = formatStorageUrl(rawAvatar, AVATARS_BUCKET).ifBlank { null }
        val createdAt = preferences[PreferencesKeys.USER_CREATED_AT_KEY] ?: 0L
        val isSubscribed = preferences[PreferencesKeys.IS_SUBSCRIBED_KEY] ?: false
        val subscriptionExpiry = preferences[PreferencesKeys.SUBSCRIPTION_EXPIRY_KEY]?.takeIf { it > 0L }
        val isBanned = preferences[PreferencesKeys.USER_IS_BANNED_KEY] ?: false

        return User(
            id = id,
            name = name,
            email = email,
            profilePictureUrl = avatar,
            createdAt = createdAt,
            isSubscribed = isSubscribed,
            subscriptionExpiry = subscriptionExpiry,
            isBanned = isBanned
        )
    }

    suspend fun clearCachedUser() {
        dataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.USER_ID_KEY)
            preferences.remove(PreferencesKeys.USER_NAME_KEY)
            preferences.remove(PreferencesKeys.USER_EMAIL_KEY)
            preferences.remove(PreferencesKeys.USER_AVATAR_KEY)
            preferences.remove(PreferencesKeys.USER_CREATED_AT_KEY)
            preferences.remove(PreferencesKeys.IS_SUBSCRIBED_KEY)
            preferences.remove(PreferencesKeys.SUBSCRIPTION_EXPIRY_KEY)
            preferences.remove(PreferencesKeys.USER_IS_BANNED_KEY)
        }
    }
}
