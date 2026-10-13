package dev.sayed.uns.presentation.screens.more

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.model.AppLanguage
import dev.sayed.uns.model.AppTheme
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.more.model.MoreEffect
import dev.sayed.uns.presentation.screens.more.model.MoreUiState
import dev.sayed.uns.repository.SettingsRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class MoreViewModel(
    private val settingsRepository: SettingsRepository,
    private val userRepository: UserRepository
) : BaseViewModel<MoreUiState, MoreEffect>(MoreUiState()), MoreInteractionListener {

    init {
        settingsRepository.themeFlow
            .onEach { themeStr ->
                val theme = AppTheme.fromValue(themeStr)
                updateState { it.copy(currentTheme = theme) }
            }
            .launchIn(viewModelScope)

        settingsRepository.languageFlow
            .onEach { langCode ->
                val lang = AppLanguage.entries.find { it.code == langCode } ?: AppLanguage.ARABIC
                updateState { it.copy(currentLanguage = lang) }
            }
            .launchIn(viewModelScope)

        userRepository.currentUserFlow
            .onEach { user ->
                updateState { state ->
                    state.copy(
                        isUserLoggedIn = user != null,
                        name = user?.name ?: "مستخدم",
                        username = user?.email ?: "",
                        userProfileImage = user?.profilePictureUrl
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    override fun onThemeClick() {
        updateState { it.copy(isThemeBottomSheetOpen = true) }
    }

    override fun onThemeBottomSheetDismiss() {
        updateState { it.copy(isThemeBottomSheetOpen = false) }
    }

    override fun onThemeBottomSheetConfirm(theme: AppTheme) {
        viewModelScope.launch {
            settingsRepository.setTheme(theme.value)
        }
        updateState { it.copy(currentTheme = theme, isThemeBottomSheetOpen = false) }
    }

    override fun onLanguageClick() {
        updateState { it.copy(isLanguageBottomSheetOpen = true) }
    }

    override fun onLanguageBottomSheetDismiss() {
        updateState { it.copy(isLanguageBottomSheetOpen = false) }
    }

    override fun onLanguageBottomSheetConfirm(lang: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.setLanguage(lang.code)
        }
        updateState { it.copy(currentLanguage = lang, isLanguageBottomSheetOpen = false) }
    }

    override fun onLogoutClick() {
        updateState { it.copy(isLogoutButtonVisible = true) }
    }

    override fun onLogoutDismiss() {
        updateState { it.copy(isLogoutButtonVisible = false) }
    }

    override fun onLogoutConfirm() {
        viewModelScope.launch {
            userRepository.signOut()
            settingsRepository.setGuestState(false)
            updateState { it.copy(isLogoutButtonVisible = false, isUserLoggedIn = false) }
            sendEffect(MoreEffect.NavigateToLogin)
        }
    }

    override fun onLoginClick() {
        updateState { it.copy(isUserLoggedIn = true) }
    }

    override fun onMoreAppsClick() {
        // Handled via UriHandler in Screen
    }

    override fun onSupportAppClick() {
        updateState { it.copy(isDonationBottomSheetOpen = true) }
    }

    override fun onDonationBottomSheetDismiss() {
        updateState { it.copy(isDonationBottomSheetOpen = false) }
    }
}
