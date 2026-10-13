package dev.sayed.uns.presentation.screens.more

import dev.sayed.uns.model.AppLanguage
import dev.sayed.uns.model.AppTheme

interface MoreInteractionListener {
    fun onThemeClick()
    fun onThemeBottomSheetDismiss()
    fun onThemeBottomSheetConfirm(theme: AppTheme)
    fun onLanguageClick()
    fun onLanguageBottomSheetDismiss()
    fun onLanguageBottomSheetConfirm(lang: AppLanguage)
    fun onLogoutClick()
    fun onLogoutDismiss()
    fun onLogoutConfirm()
    fun onLoginClick()
    fun onMoreAppsClick()
    fun onSupportAppClick()
    fun onDonationBottomSheetDismiss()
}
