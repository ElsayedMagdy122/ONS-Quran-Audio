package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.dao.ListeningStatsDao
import dev.sayed.uns.data.datasources.local.entity.ListeningSessionDbEntity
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
                        topReciter = null,
                        dailyGoalMinutes = goalMins,
                        todayListenedSeconds = 0,
                        weekDaysCompleted = List(7) { false },
                        topSurahs = emptyList(),
                        peakListeningHourText = "-",
                        dailyActivityLevels = List(91) { 0 }
                    )
                } else {
                    val totalSeconds = sessions.sumOf { it.durationSeconds }
                    val totalMinutes = totalSeconds / 60
                    val longestSession = (sessions.maxOfOrNull { it.durationSeconds } ?: 0) / 60

                    val topReciterResult = dao.getTopReciterSince(sinceTimestamp)
                    val topReciterDomain = topReciterResult?.let {
                        TopReciterDomainEntity(
                            reciterId = it.reciterId,
                            reciterName = it.reciterName,
                            reciterImageUrl = it.reciterImageUrl,
                            totalDurationSeconds = it.totalDurationSeconds,
                            surahsCount = it.surahsCount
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

                    val isArabic = preferencesManager.isArabic()
                    val peakHourResult = dao.getPeakHourSince(sinceTimestamp)
                    val peakHourText = peakHourResult?.let {
                        val h = it.hourOfDay
                        val hour12 = when {
                            h == 0 -> 12
                            h > 12 -> h - 12
                            else -> h
                        }
                        if (isArabic) {
                            val period = if (h >= 12) "م" else "ص"
                            val localizedHour = hour12.toString()
                                .replace('0', '٠')
                                .replace('1', '١')
                                .replace('2', '٢')
                                .replace('3', '٣')
                                .replace('4', '٤')
                                .replace('5', '٥')
                                .replace('6', '٦')
                                .replace('7', '٧')
                                .replace('8', '٨')
                                .replace('9', '٩')
                            "$localizedHour:٠٠ $period"
                        } else {
                            val period = if (h >= 12) "PM" else "AM"
                            "$hour12:00 $period"
                        }
                    } ?: "-"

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

                    val currentStreak = calculateStreak(sessions, goalMins, now)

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
                        bestStreakDays = currentStreak,
                        longestSessionMinutes = longestSession,
                        topReciter = topReciterDomain,
                        dailyGoalMinutes = goalMins,
                        todayListenedSeconds = todaySeconds,
                        weekDaysCompleted = weekDaysCompleted,
                        topSurahs = topSurahsDomain,
                        peakListeningHourText = peakHourText,
                        dailyActivityLevels = dailyActivityLevels
                    )
                }
            }.collect { insights ->
                emit(insights)
            }
        }
    }

    private fun calculateStreak(sessions: List<ListeningSessionDbEntity>, goalMins: Int, now: Long): Int {
        if (sessions.isEmpty()) return 0
        val millisPerDay = 24L * 60L * 60L * 1000L
        val goalSecs = goalMins * 60
        var streak = 0
        var currentDayStart = (now / millisPerDay) * millisPerDay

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
}
