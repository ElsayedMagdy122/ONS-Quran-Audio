package dev.sayed.uns.presentation.screens.leaderboard

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.leaderboard.model.LeaderboardUiEffect
import dev.sayed.uns.presentation.screens.leaderboard.model.LeaderboardUiState
import dev.sayed.uns.presentation.screens.leaderboard.model.UserLeaderboardItemUiState
import dev.sayed.uns.repository.SettingsRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class LeaderboardViewModel(
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository
) : BaseViewModel<LeaderboardUiState, LeaderboardUiEffect>(LeaderboardUiState()) {

    init {
        loadLeaderboard()
    }

    fun loadLeaderboard() {
        viewModelScope.launch {
            updateState { it.copy(isLoading = true, error = null) }
            val lang = settingsRepository.languageFlow.first()
            val isArabic = lang == "ar"
            val currentUser = userRepository.getCurrentUser()

            val result = userRepository.fetchUserLeaderboard(limit = 50)
            result.onSuccess { list ->
                val uiItems = list.map { item ->
                    UserLeaderboardItemUiState(
                        userId = item.userId,
                        name = item.name,
                        profilePictureUrl = item.profilePictureUrl,
                        totalListenMinutes = item.totalListenMinutes,
                        totalPlayCount = item.totalPlayCount,
                        rank = item.rank,
                        isCurrentUser = currentUser?.id == item.userId
                    )
                }
                updateState {
                    it.copy(
                        isArabic = isArabic,
                        leaderboardUsers = uiItems,
                        currentUserId = currentUser?.id,
                        isLoading = false,
                        isRefreshing = false
                    )
                }
            }.onFailure { error ->
                updateState {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = error.message ?: "فشل جلب قائمة المتصدرين"
                    )
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            updateState { it.copy(isRefreshing = true) }
            delay(500)
            loadLeaderboard()
        }
    }

    fun onBackClick() {
        sendEffect(LeaderboardUiEffect.NavigateBack)
    }
}
