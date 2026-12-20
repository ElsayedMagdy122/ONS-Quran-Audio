package dev.sayed.uns.presentation.screens.insights

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import dev.sayed.uns.repository.ListeningStatsRepository
import dev.sayed.uns.repository.SettingsRepository
import dev.sayed.uns.repository.SubscriptionRepository
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch

class InsightsViewModel(
    private val listeningStatsRepository: ListeningStatsRepository,
    private val settingsRepository: SettingsRepository,
    private val userRepository: UserRepository,
    private val subscriptionRepository: SubscriptionRepository
) : BaseViewModel<InsightsUiState, InsightsUiEffect>(InsightsUiState()) {

    init {
        observeInsights()
        fetchLeaderboard()
    }

    private fun fetchLeaderboard() {
        viewModelScope.launch {
            val result = userRepository.fetchUserLeaderboard(limit = 20)
            result.onSuccess { list ->
                val uiList = list.map { item ->
                    UserLeaderboardUiState(
                        userId = item.userId,
                        name = item.name,
                        profilePictureUrl = item.profilePictureUrl,
                        totalListenMinutes = item.totalListenMinutes,
                        rank = item.rank
                    )
                }
                updateState { it.copy(userLeaderboard = uiList) }
            }
        }
    }

    private fun observeInsights() {
        viewModelScope.launch {
            val isSubscribed = subscriptionRepository.isSubscribed.value
            val rangeDays = if (!isSubscribed) {
                7
            } else {
                when (screenState.value.selectedTimeRange) {
                    "This month", "هذا الشهر" -> 30
                    "This year", "هذا العام" -> 365
                    else -> 7
                }
            }
            combine(
                listeningStatsRepository.getInsights(rangeDays),
                settingsRepository.languageFlow
            ) { data, lang ->
                val isArabic = lang == "ar"
                val topReciterUi = data.topReciter?.let { r ->
                    HomeReciterUiState(
                        id = r.reciterId,
                        name = r.reciterName,
                        imageUrl = r.reciterImageUrl
                    )
                }

                val surahUiList = data.topSurahs.map { s ->
                    SurahStatUiState(
                        name = s.surahName,
                        durationMinutes = s.durationMinutes,
                        percentage = s.percentage,
                        playsCount = s.playsCount
                    )
                }

                updateState {
                    it.copy(
                        isArabic = isArabic,
                        totalListeningMinutes = data.totalListeningMinutes,
                        totalListeningSeconds = data.totalListeningSeconds,
                        currentStreakDays = data.currentStreakDays,
                        bestStreakDays = data.bestStreakDays,
                        longestSessionMinutes = data.longestSessionMinutes,
                        longestSessionSeconds = data.longestSessionSeconds,
                        topReciter = topReciterUi,
                        topReciterListenMinutes = data.topReciter?.totalDurationSeconds?.div(60) ?: 0,
                        topReciterSurahsCount = data.topReciter?.surahsCount ?: 0,
                        dailyGoalMinutes = data.dailyGoalMinutes,
                        todayListenedSeconds = data.todayListenedSeconds,
                        weekDaysCompleted = data.weekDaysCompleted,
                        topSurahs = surahUiList,
                        peakHourOfDay = data.peakHourOfDay,
                        dailyActivityLevels = data.dailyActivityLevels,
                        isLoading = false,
                        isRefreshing = false
                    )
                }
            }.launchIn(viewModelScope)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            updateState { it.copy(isRefreshing = true, isLoading = true) }
            kotlinx.coroutines.delay(600)
            observeInsights()
        }
    }

    fun onOpenEditGoalBottomSheet() {
        updateState { it.copy(isEditingGoalBottomSheetOpen = true) }
    }

    fun onCloseEditGoalBottomSheet() {
        updateState { it.copy(isEditingGoalBottomSheetOpen = false) }
    }

    fun onSaveDailyGoal(newGoalMinutes: Int) {
        viewModelScope.launch {
            listeningStatsRepository.setDailyGoalMinutes(newGoalMinutes)
            updateState {
                it.copy(
                    dailyGoalMinutes = newGoalMinutes,
                    isEditingGoalBottomSheetOpen = false
                )
            }
            observeInsights()
        }
    }

    fun onTimeRangeSelected(range: String) {
        val isPremiumRange = range == "This month" || range == "هذا الشهر" || range == "This year" || range == "هذا العام"
        if (isPremiumRange && !subscriptionRepository.isSubscribed.value) {
            sendEffect(InsightsUiEffect.OpenSubscriptionPaywall)
            return
        }
        updateState { it.copy(selectedTimeRange = range, isLoading = true) }
        observeInsights()
    }

    fun onTopReciterClick(reciterId: String) {
        sendEffect(InsightsUiEffect.NavigateToReciterDetail(reciterId))
    }

    fun onBackClick() {
        sendEffect(InsightsUiEffect.NavigateBack)
    }
}
