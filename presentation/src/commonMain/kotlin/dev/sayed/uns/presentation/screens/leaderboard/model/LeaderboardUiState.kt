package dev.sayed.uns.presentation.screens.leaderboard.model

enum class ListenerTier {
    GOLD,
    SILVER,
    BRONZE,
    REGULAR,
    BEGINNER;

    companion object {
        fun fromListenMinutes(totalListenMinutes: Int): ListenerTier = when {
            totalListenMinutes >= 6000 -> GOLD
            totalListenMinutes >= 3000 -> SILVER
            totalListenMinutes >= 600 -> BRONZE
            totalListenMinutes >= 60 -> REGULAR
            else -> BEGINNER
        }
    }
}

data class UserLeaderboardItemUiState(
    val userId: String,
    val name: String,
    val profilePictureUrl: String?,
    val totalListenMinutes: Int,
    val totalPlayCount: Long,
    val rank: Int,
    val tier: ListenerTier = ListenerTier.fromListenMinutes(totalListenMinutes),
    val isCurrentUser: Boolean = false
)

data class LeaderboardUiState(
    val isArabic: Boolean = true,
    val leaderboardUsers: List<UserLeaderboardItemUiState> = emptyList(),
    val currentUserId: String? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null
) {
    val currentUserRank: Int?
        get() = leaderboardUsers.firstOrNull { it.isCurrentUser }?.rank
}

sealed interface LeaderboardUiEffect {
    data object NavigateBack : LeaderboardUiEffect
}
