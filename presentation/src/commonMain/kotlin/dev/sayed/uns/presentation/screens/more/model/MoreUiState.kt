package dev.sayed.uns.presentation.screens.more.model

import dev.sayed.uns.model.AppLanguage
import dev.sayed.uns.model.AppTheme

data class MoreUiState(
    val isUserLoggedIn: Boolean = true,
    val name: String = "No Name",
    val username: String = "Mahmoud Esayed",
    val userProfileImage: String? = null,
    val currentTheme: AppTheme = AppTheme.DARK,
    val currentLanguage: AppLanguage = AppLanguage.ARABIC,
    val isThemeBottomSheetOpen: Boolean = false,
    val isLanguageBottomSheetOpen: Boolean = false,
    val isLogoutButtonVisible: Boolean = false
)
