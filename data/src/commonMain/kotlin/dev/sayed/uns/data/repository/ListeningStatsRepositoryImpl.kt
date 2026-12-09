package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.dao.CatalogCacheDao
import dev.sayed.uns.data.datasources.local.dao.ListeningStatsDao
import dev.sayed.uns.data.datasources.local.entity.ListeningSessionDbEntity
import dev.sayed.uns.data.mapper.toReciter
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.repository.InsightsDataEntity
import dev.sayed.uns.repository.ListeningStatsRepository
import dev.sayed.uns.repository.SurahStatDomainEntity
import dev.sayed.uns.repository.TopReciterDomainEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class ListeningStatsRepositoryImpl(
    private val dao: ListeningStatsDao,
    private val catalogCacheDao: CatalogCacheDao,
    private val preferencesManager: PreferencesManager
) : ListeningStatsRepository {

    override fun getDailyGoalMinutes(): Flow<Int> {
        return preferencesManager.dailyGoalMinutesFlow
    }

    override suspend fun setDailyGoalMinutes(minutes: Int) {
        preferencesManager.setDailyGoalMinutes(minutes)
    }

    override suspend fun recordListeningSession(
        surahName: String,
        reciterId: String,
        reciterName: String,
        reciterImageUrl: String,
        durationSeconds: Int
    ) {
        if (durationSeconds <= 0) return
        val now = getCurrentTimeMillis()
        val millisPerDay = 24L * 60L * 60L * 1000L
        val millisPerHour = 60L * 60L * 1000L
        val hourOfDay = (((now / millisPerHour) % 24).toInt() + 2) % 24
        val dayOfWeek = (((now / millisPerDay) % 7).toInt() + 1)

        val session = ListeningSessionDbEntity(
            surahName = surahName,
            reciterId = reciterId.ifBlank { "unknown" },
            reciterName = reciterName.ifBlank { "قارئ" },
            reciterImageUrl = reciterImageUrl,
            durationSeconds = durationSeconds,
            timestamp = now,
            hourOfDay = hourOfDay,
            dayOfWeek = dayOfWeek
        )
        dao.insertSession(session)
    }

    override suspend fun recordOrUpdateListeningSession(
        sessionId: Long,
        surahName: String,
        reciterId: String,
        reciterName: String,
        reciterImageUrl: String,
        durationSeconds: Int
    ): Long {
        if (durationSeconds <= 0) return sessionId
        val now = getCurrentTimeMillis()
        val millisPerDay = 24L * 60L * 60L * 1000L
        val millisPerHour = 60L * 60L * 1000L
        val hourOfDay = (((now / millisPerHour) % 24).toInt() + 2) % 24
        val dayOfWeek = (((now / millisPerDay) % 7).toInt() + 1)

        val session = ListeningSessionDbEntity(
            id = sessionId,
            surahName = surahName,
            reciterId = reciterId.ifBlank { "unknown" },
            reciterName = reciterName.ifBlank { "قارئ" },
            reciterImageUrl = reciterImageUrl,
            durationSeconds = durationSeconds,
            timestamp = now,
            hourOfDay = hourOfDay,
            dayOfWeek = dayOfWeek
        )
        return dao.insertSession(session)
    }

    override fun getInsights(timeRangeDays: Int): Flow<InsightsDataEntity> {
        return flow {
            val now = getCurrentTimeMillis()
            val millisPerDay = 24L * 60L * 60L * 1000L
            val sinceTimestamp = if (timeRangeDays <= 0) 0L else now - (timeRangeDays * millisPerDay)

            dao.getSessionsSince(sinceTimestamp).map { sessions ->
                val goalMins = preferencesManager.dailyGoalMinutesFlow.first()
                val startOfToday = (now / millisPerDay) * millisPerDay

                if (sessions.isEmpty()) {
                    InsightsDataEntity(
                        totalListeningMinutes = 0,
                        totalListeningSeconds = 0,
                        currentStreakDays = 0,
                        bestStreakDays = 0,
                        longestSessionMinutes = 0,
                        longestSessionSeconds = 0,
                        topReciter = null,
                        dailyGoalMinutes = goalMins,
                        todayListenedSeconds = 0,
                        weekDaysCompleted = List(7) { false },
                        topSurahs = emptyList(),
                        peakHourOfDay = -1,
                        dailyActivityLevels = List(91) { 0 }
                    )
                } else {
                    val totalSeconds = sessions.sumOf { it.durationSeconds }
                    val totalMinutes = totalSeconds / 60
                    val longestSecs = sessions.maxOfOrNull { it.durationSeconds } ?: 0
                    val longestMins = longestSecs / 60

                    val topReciterResult = dao.getTopReciterSince(sinceTimestamp)
                    val topReciterDomain = topReciterResult?.let { result ->
                        val cachedReciter = catalogCacheDao.getCachedReciters().find { it.id == result.reciterId }?.toReciter()
                        TopReciterDomainEntity(
                            reciterId = result.reciterId,
                            reciterName = cachedReciter?.name ?: result.reciterName,
                            reciterImageUrl = cachedReciter?.photoUrl ?: result.reciterImageUrl,
                            totalDurationSeconds = result.totalDurationSeconds,
                            surahsCount = result.surahsCount
                        )
                    }

                    val topSurahsResult = dao.getTopSurahsSince(sinceTimestamp)
                    val topSurahsDomain = topSurahsResult.map { surah ->
                        val surahMins = surah.totalDurationSeconds / 60
                        val pct = if (totalSeconds > 0) ((surah.totalDurationSeconds.toFloat() / totalSeconds) * 100).toInt() else 0
                        SurahStatDomainEntity(
                            surahName = surah.surahName,
                            durationMinutes = surahMins,
                            percentage = pct,
                            playsCount = surah.playsCount
                        )
                    }

                    val peakHourResult = dao.getPeakHourSince(sinceTimestamp)
                    val peakHourOfDay = peakHourResult?.hourOfDay ?: -1

                    // Calculate today's listened seconds
                    val todaySessions = sessions.filter { it.timestamp >= startOfToday }
                    val todaySeconds = todaySessions.sumOf { it.durationSeconds }

                    // Week days completion (Mon..Sun)
                    val targetGoalSeconds = goalMins * 60
                    val weekDaysCompleted = List(7) { idx ->
                        val dayStart = startOfToday - ((6 - idx) * millisPerDay)
                        val dayEnd = dayStart + millisPerDay
                        val daySeconds = sessions.filter { it.timestamp in dayStart until dayEnd }.sumOf { it.durationSeconds }
                        daySeconds >= targetGoalSeconds
                    }

                    val currentStreak = calculateCurrentStreak(sessions, goalMins, now)
                    val bestStreak = calculateBestStreak(sessions, goalMins)

                    // 91 days contribution activity levels (0..4)
                    val dailyActivityLevels = List(91) { idx ->
                        val dayOffset = 90 - idx
                        val dayStart = startOfToday - (dayOffset * millisPerDay)
                        val dayEnd = dayStart + millisPerDay
                        val dayMins = sessions.filter { it.timestamp in dayStart until dayEnd }.sumOf { it.durationSeconds } / 60
                        when {
                            dayMins == 0 -> 0
                            dayMins < 5 -> 1
                            dayMins < 15 -> 2
                            dayMins < 30 -> 3
                            else -> 4
                        }
                    }

                    InsightsDataEntity(
                        totalListeningMinutes = totalMinutes,
                        totalListeningSeconds = totalSeconds,
                        currentStreakDays = currentStreak,
                        bestStreakDays = bestStreak,
                        longestSessionMinutes = longestMins,
                        longestSessionSeconds = longestSecs,
                        topReciter = topReciterDomain,
                        dailyGoalMinutes = goalMins,
                        todayListenedSeconds = todaySeconds,
                        weekDaysCompleted = weekDaysCompleted,
                        topSurahs = topSurahsDomain,
                        peakHourOfDay = peakHourOfDay,
                        dailyActivityLevels = dailyActivityLevels
                    )
                }
            }.collect { insights ->
                emit(insights)
            }
        }
    }

    private fun calculateCurrentStreak(sessions: List<ListeningSessionDbEntity>, goalMins: Int, now: Long): Int {
        if (sessions.isEmpty()) return 0
        val millisPerDay = 24L * 60L * 60L * 1000L
        val goalSecs = goalMins * 60
        var streak = 0
        var currentDayStart = (now / millisPerDay) * millisPerDay

        val todaySecs = sessions.filter { it.timestamp in currentDayStart until (currentDayStart + millisPerDay) }.sumOf { it.durationSeconds }
        if (todaySecs < goalSecs) {
            currentDayStart -= millisPerDay
        }

        while (true) {
            val dayEnd = currentDayStart + millisPerDay
            val daySecs = sessions.filter { it.timestamp in currentDayStart until dayEnd }.sumOf { it.durationSeconds }
            if (daySecs >= goalSecs) {
                streak++
                currentDayStart -= millisPerDay
            } else {
                break
            }
        }
        return streak
    }

    private fun calculateBestStreak(sessions: List<ListeningSessionDbEntity>, goalMins: Int): Int {
        if (sessions.isEmpty()) return 0
        val millisPerDay = 24L * 60L * 60L * 1000L
        val goalSecs = goalMins * 60

        val successfulDays = sessions
            .groupBy { it.timestamp / millisPerDay }
            .mapValues { (_, daySessions) -> daySessions.sumOf { it.durationSeconds } >= goalSecs }
            .filterValues { it }
            .keys
            .sorted()

        if (successfulDays.isEmpty()) return 0

        var maxStreak = 0
        var currentStreak = 0
        var prevDay: Long? = null

        for (day in successfulDays) {
            if (prevDay == null || day == prevDay + 1) {
                currentStreak++
            } else {
                currentStreak = 1
            }
            maxStreak = maxOf(maxStreak, currentStreak)
            prevDay = day
        }
        return maxStreak
    }
}
