package dev.sayed.uns.presentation.screens.leaderboard.model

data class UserLeaderboardItemUiState(
    val userId: String,
    val name: String,
    val profilePictureUrl: String?,
    val totalListenMinutes: Int,
    val totalPlayCount: Long,
    val rank: Int,
    val tierTitle: String = when {
        totalListenMinutes >= 6000 -> "مستمع ذهبي 👑"
        totalListenMinutes >= 3000 -> "مستمع فضي 🥈"
        totalListenMinutes >= 600 -> "مستمع برونزي 🥉"
        totalListenMinutes >= 60 -> "مستمع منتظم 🌟"
        else -> "مستمع مبتدئ 📖"
    },
    val isCurrentUser: Boolean = false
)

data class LeaderboardUiState(
    val isArabic: Boolean = true,
    val leaderboardUsers: List<UserLeaderboardItemUiState> = emptyList(),
    val currentUserId: String? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null
)

sealed interface LeaderboardUiEffect {
    data object NavigateBack : LeaderboardUiEffect
}
