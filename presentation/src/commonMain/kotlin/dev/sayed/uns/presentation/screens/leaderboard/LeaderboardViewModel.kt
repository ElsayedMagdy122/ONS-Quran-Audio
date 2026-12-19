package dev.sayed.uns.presentation.screens.leaderboard

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.leaderboard.model.LeaderboardUiEffect
import dev.sayed.uns.presentation.screens.leaderboard.model.LeaderboardUiState
import dev.sayed.uns.presentation.screens.leaderboard.model.UserLeaderboardItemUiState
import dev.sayed.uns.repository.SettingsRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class LeaderboardViewModel(
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository
) : BaseViewModel<LeaderboardUiState, LeaderboardUiEffect>(LeaderboardUiState()) {

    init {
        loadLeaderboard()
    }

    fun loadLeaderboard(isRefresh: Boolean = false) {
        viewModelScope.launch {
            updateState {
                it.copy(
                    isLoading = !isRefresh && it.leaderboardUsers.isEmpty(),
                    isRefreshing = isRefresh,
                    error = null
                )
            }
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
                        isRefreshing = false,
                        error = null
                    )
                }
            }.onFailure { error ->
                updateState {
                    it.copy(
                        isArabic = isArabic,
                        isLoading = false,
                        isRefreshing = false,
                        error = error.message ?: "load_failed"
                    )
                }
            }
        }
    }

    fun refresh() {
        loadLeaderboard(isRefresh = true)
    }

    fun onBackClick() {
        sendEffect(LeaderboardUiEffect.NavigateBack)
    }
}
