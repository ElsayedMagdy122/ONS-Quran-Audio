package dev.sayed.uns.repository

import kotlinx.coroutines.flow.Flow

data class TopReciterDomainEntity(
    val reciterId: String,
    val reciterName: String,
    val reciterImageUrl: String,
    val totalDurationSeconds: Int,
    val surahsCount: Int
)

data class SurahStatDomainEntity(
    val surahName: String,
    val durationMinutes: Int,
    val percentage: Int,
    val playsCount: Int
)

data class InsightsDataEntity(
    val totalListeningMinutes: Int,
    val totalListeningSeconds: Int,
    val currentStreakDays: Int,
    val bestStreakDays: Int,
    val longestSessionMinutes: Int,
    val longestSessionSeconds: Int,
    val topReciter: TopReciterDomainEntity?,
    val dailyGoalMinutes: Int,
    val todayListenedSeconds: Int,
    val weekDaysCompleted: List<Boolean>,
    val topSurahs: List<SurahStatDomainEntity>,
    val peakHourOfDay: Int,
    val dailyActivityLevels: List<Int>
)

interface ListeningStatsRepository {
    fun getInsights(timeRangeDays: Int): Flow<InsightsDataEntity>
    suspend fun recordListeningSession(
        surahName: String,
        reciterId: String,
        reciterName: String,
        reciterImageUrl: String,
        durationSeconds: Int
    )
    suspend fun recordOrUpdateListeningSession(
        sessionId: Long,
        surahName: String,
        reciterId: String,
        reciterName: String,
        reciterImageUrl: String,
        durationSeconds: Int
    ): Long
    suspend fun setDailyGoalMinutes(minutes: Int)
    fun getDailyGoalMinutes(): Flow<Int>
}
