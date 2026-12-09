package dev.sayed.uns.presentation.screens.insights

import androidx.lifecycle.viewModelScope
import dev.sayed.uns.presentation.base.BaseViewModel
import dev.sayed.uns.presentation.screens.home.model.HomeReciterUiState
import dev.sayed.uns.repository.ListeningStatsRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class InsightsViewModel(
    private val listeningStatsRepository: ListeningStatsRepository
) : BaseViewModel<InsightsUiState, InsightsUiEffect>(InsightsUiState()) {

    init {
        observeInsights()
    }

    private fun observeInsights() {
        viewModelScope.launch {
            val rangeDays = when (screenState.value.selectedTimeRange) {
                "هذا الشهر" -> 30
                "هذا العام" -> 365
                else -> 7
            }
            listeningStatsRepository.getInsights(rangeDays).collectLatest { data ->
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
            }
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
