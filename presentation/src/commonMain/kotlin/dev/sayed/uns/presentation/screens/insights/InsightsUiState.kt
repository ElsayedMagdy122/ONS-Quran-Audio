package dev.sayed.uns.presentation.screens.insights

import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState

data class SurahStatUiState(
    val name: String,
    val durationMinutes: Int,
    val percentage: Int,
    val playsCount: Int
)

data class InsightsUiState(
    val selectedTimeRange: String = "آخر 7 أيام",
    val totalListeningMinutes: Int = 40,
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 2,
    val longestSessionMinutes: Int = 16,

    // Top Reciter
    val topReciter: HomeReciterUiState? = HomeReciterUiState(
        id = "1",
        name = "ياسر الدوسري",
        imageUrl = "https://server11.mp3quran.net/dosari/1.jpg"
    ),
    val topReciterListenMinutes: Int = 38,
    val topReciterSurahsCount: Int = 3,

    // Daily Goal
    val dailyGoalMinutes: Int = 10,
    val todayListenedSeconds: Int = 0,
    val isEditingGoalBottomSheetOpen: Boolean = false,
    val weekDaysCompleted: List<Boolean> = listOf(true, false, false, false, false, false, false),

    // Surahs
    val topSurahs: List<SurahStatUiState> = listOf(
        SurahStatUiState("سورة البقرة", 33, 83, 6),
        SurahStatUiState("سورة الفاتحة", 5, 12, 12),
        SurahStatUiState("سورة الحجر", 1, 4, 2)
    ),

    // Hourly Activity
    val peakListeningHourText: String = "9:00 PM",

    val isLoading: Boolean = false
)
