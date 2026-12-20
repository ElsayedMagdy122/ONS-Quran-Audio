package dev.sayed.uns.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.sayed.uns.data.datasources.local.entity.ListeningSessionDbEntity
import kotlinx.coroutines.flow.Flow

data class TopReciterQueryResult(
    val reciterId: String,
    val reciterName: String,
    val reciterImageUrl: String,
    val totalDurationSeconds: Int,
    val surahsCount: Int
)

data class SurahStatQueryResult(
    val surahName: String,
    val totalDurationSeconds: Int,
    val playsCount: Int
)

data class HourlyStatQueryResult(
    val hourOfDay: Int,
    val totalDurationSeconds: Int
)

@Dao
interface ListeningStatsDao {
    @Query("SELECT * FROM listening_sessions WHERE timestamp >= :sinceTimestamp ORDER BY timestamp DESC")
    fun getSessionsSince(sinceTimestamp: Long): Flow<List<ListeningSessionDbEntity>>

    @Query("SELECT COUNT(*) FROM listening_sessions")
    suspend fun getSessionsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ListeningSessionDbEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<ListeningSessionDbEntity>)

    @Query("SELECT reciterId, reciterName, reciterImageUrl, SUM(durationSeconds) as totalDurationSeconds, COUNT(DISTINCT surahName) as surahsCount FROM listening_sessions WHERE timestamp >= :sinceTimestamp GROUP BY reciterId ORDER BY totalDurationSeconds DESC LIMIT 1")
    suspend fun getTopReciterSince(sinceTimestamp: Long): TopReciterQueryResult?

    @Query("SELECT surahName, SUM(durationSeconds) as totalDurationSeconds, COUNT(*) as playsCount FROM listening_sessions WHERE timestamp >= :sinceTimestamp GROUP BY surahName ORDER BY totalDurationSeconds DESC LIMIT 5")
    suspend fun getTopSurahsSince(sinceTimestamp: Long): List<SurahStatQueryResult>

    @Query("SELECT hourOfDay, SUM(durationSeconds) as totalDurationSeconds FROM listening_sessions WHERE timestamp >= :sinceTimestamp GROUP BY hourOfDay ORDER BY totalDurationSeconds DESC LIMIT 1")
    suspend fun getPeakHourSince(sinceTimestamp: Long): HourlyStatQueryResult?

    @Query("DELETE FROM listening_sessions")
    suspend fun clearAllSessions()
}
