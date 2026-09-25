package dev.sayed.uns.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val languageFlow: Flow<String>
    val themeFlow: Flow<String>
    suspend fun setLanguage(language: String)
    suspend fun setTheme(theme: String)
}
