package dev.sayed.uns.presentation.screens.insights

import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState

data class SurahStatUiState(
    val name: String,
    val durationMinutes: Int,
    val percentage: Int,
    val playsCount: Int
)

data class UserLeaderboardUiState(
    val userId: String,
    val name: String,
    val profilePictureUrl: String?,
    val totalListenMinutes: Int,
    val rank: Int,
    val medalEmoji: String = when (rank) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "#$rank"
    }
)

data class InsightsUiState(
    val isArabic: Boolean = true,
    val selectedTimeRange: String = "آخر 7 أيام",
    val totalListeningMinutes: Int = 0,
    val totalListeningSeconds: Int = 0,
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val longestSessionMinutes: Int = 0,
    val longestSessionSeconds: Int = 0,

    // Top Reciter
    val topReciter: HomeReciterUiState? = null,
    val topReciterListenMinutes: Int = 0,
    val topReciterSurahsCount: Int = 0,

    // Daily Goal
    val dailyGoalMinutes: Int = 10,
    val todayListenedSeconds: Int = 0,
    val isEditingGoalBottomSheetOpen: Boolean = false,
    val weekDaysCompleted: List<Boolean> = listOf(false, false, false, false, false, false, false),

    // Surahs
    val topSurahs: List<SurahStatUiState> = emptyList(),

    // User Leaderboard / Rankings
    val userLeaderboard: List<UserLeaderboardUiState> = emptyList(),

    // Hourly Activity
    val peakHourOfDay: Int = -1,
    val dailyActivityLevels: List<Int> = List(91) { 0 },

    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false
)
