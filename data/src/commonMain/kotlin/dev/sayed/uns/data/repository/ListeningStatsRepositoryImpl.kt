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
        val now = getCurrentTimeMillis()
        val millisPerDay = 24L * 60L * 60L * 1000L
        val millisPerHour = 60L * 60L * 1000L
        val hourOfDay = (((now / millisPerHour) % 24).toInt() + 2) % 24
        val dayOfWeek = (((now / millisPerDay) % 7).toInt() + 1)

        val session = ListeningSessionDbEntity(
            surahName = surahName,
            reciterId = reciterId,
            reciterName = reciterName,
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
            // Seed initial DB sessions if database is fresh/empty
            if (dao.getSessionsCount() == 0) {
                seedInitialSessions()
            }

            val now = getCurrentTimeMillis()
            val millisPerDay = 24L * 60L * 60L * 1000L
            val sinceTimestamp = if (timeRangeDays <= 0) 0L else now - (timeRangeDays * millisPerDay)

            dao.getSessionsSince(sinceTimestamp).map { sessions ->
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

                val peakHourResult = dao.getPeakHourSince(sinceTimestamp)
                val peakHourText = peakHourResult?.let {
                    val h = it.hourOfDay
                    val period = if (h >= 12) "PM" else "AM"
                    val hour12 = when {
                        h == 0 -> 12
                        h > 12 -> h - 12
                        else -> h
                    }
                    "$hour12:00 $period"
                } ?: "9:00 PM"

                val goalMins = preferencesManager.dailyGoalMinutesFlow.first()

                // Calculate today's listened seconds
                val startOfToday = (now / millisPerDay) * millisPerDay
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

                InsightsDataEntity(
                    totalListeningMinutes = totalMinutes,
                    currentStreakDays = currentStreak,
                    bestStreakDays = maxOf(currentStreak, 2),
                    longestSessionMinutes = longestSession,
                    topReciter = topReciterDomain,
                    dailyGoalMinutes = goalMins,
                    todayListenedSeconds = todaySeconds,
                    weekDaysCompleted = weekDaysCompleted,
                    topSurahs = topSurahsDomain,
                    peakListeningHourText = peakHourText
                )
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

    private suspend fun seedInitialSessions() {
        val now = getCurrentTimeMillis()
        val millisPerDay = 24L * 60L * 60L * 1000L
        val initialSessions = listOf(
            ListeningSessionDbEntity(
                surahName = "سورة البقرة",
                reciterId = "1",
                reciterName = "الشيخ ياسر الدوسري",
                reciterImageUrl = "https://server11.mp3quran.net/dosari/1.jpg",
                durationSeconds = 1980, // 33 min
                timestamp = now - (3 * 3600 * 1000),
                hourOfDay = 21,
                dayOfWeek = 3
            ),
            ListeningSessionDbEntity(
                surahName = "سورة الفاتحة",
                reciterId = "1",
                reciterName = "الشيخ ياسر الدوسري",
                reciterImageUrl = "https://server11.mp3quran.net/dosari/1.jpg",
                durationSeconds = 300, // 5 min
                timestamp = now - (1 * millisPerDay),
                hourOfDay = 9,
                dayOfWeek = 2
            ),
            ListeningSessionDbEntity(
                surahName = "سورة الحجر",
                reciterId = "2",
                reciterName = "الشيخ محمود خليل الحصري",
                reciterImageUrl = "https://server13.mp3quran.net/hussary/1.jpg",
                durationSeconds = 120, // 2 min
                timestamp = now - (2 * millisPerDay),
                hourOfDay = 16,
                dayOfWeek = 1
            )
        )
        dao.insertSessions(initialSessions)
    }
}
