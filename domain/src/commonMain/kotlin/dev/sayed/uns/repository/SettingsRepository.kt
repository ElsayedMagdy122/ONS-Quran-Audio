package dev.sayed.uns.repository

import dev.sayed.uns.billing.DonationPromptAction
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val languageFlow: Flow<String>
    val themeFlow: Flow<String>
    val isGuestFlow: Flow<Boolean>
    val lastDonationPromptTimeFlow: Flow<Long>
    val hasDonatedFlow: Flow<Boolean>

    suspend fun setLanguage(language: String)
    suspend fun setTheme(theme: String)
    suspend fun setGuestState(isGuest: Boolean)
    suspend fun setLastDonationPromptTime(timeMs: Long)

    suspend fun recordAppLaunch(currentTimeMs: Long)
    suspend fun shouldShowDonationPrompt(currentTimeMs: Long): Boolean
    suspend fun onDonationPromptAction(action: DonationPromptAction, currentTimeMs: Long)
    suspend fun setHasDonated(hasDonated: Boolean)
}
