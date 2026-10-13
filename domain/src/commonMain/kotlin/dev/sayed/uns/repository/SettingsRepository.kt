package dev.sayed.uns.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val languageFlow: Flow<String>
    val themeFlow: Flow<String>
    val isGuestFlow: Flow<Boolean>
    val lastDonationPromptTimeFlow: Flow<Long>
    suspend fun setLanguage(language: String)
    suspend fun setTheme(theme: String)
    suspend fun setGuestState(isGuest: Boolean)
    suspend fun setLastDonationPromptTime(timeMs: Long)
}
