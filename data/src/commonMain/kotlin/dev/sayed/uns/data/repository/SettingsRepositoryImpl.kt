package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val preferencesManager: PreferencesManager
) : SettingsRepository {
    override val languageFlow: Flow<String> = preferencesManager.languageFlow
    override val themeFlow: Flow<String> = preferencesManager.themeFlow
    override val isGuestFlow: Flow<Boolean> = preferencesManager.isGuestFlow
    override val lastDonationPromptTimeFlow: Flow<Long> = preferencesManager.lastDonationPromptTimeFlow

    override suspend fun setLanguage(language: String) {
        preferencesManager.setLanguage(language)
    }

    override suspend fun setTheme(theme: String) {
        preferencesManager.setTheme(theme)
    }

    override suspend fun setGuestState(isGuest: Boolean) {
        preferencesManager.setGuestState(isGuest)
    }

    override suspend fun setLastDonationPromptTime(timeMs: Long) {
        preferencesManager.setLastDonationPromptTime(timeMs)
    }
}
