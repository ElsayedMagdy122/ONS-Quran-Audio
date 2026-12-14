package dev.sayed.uns.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.sayed.uns.data.datasources.local.entity.HistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history_tracks ORDER BY timestamp DESC")
    fun getHistoryTracks(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryTrack(track: HistoryEntity)

    @Query("DELETE FROM history_tracks WHERE trackId = :trackId AND albumId = :albumId")
    suspend fun deleteHistoryTrack(trackId: String, albumId: String)

    @Query("DELETE FROM history_tracks WHERE trackId = :trackId")
    suspend fun deleteHistoryTrack(trackId: String)

    @Query("DELETE FROM history_tracks")
    suspend fun clearHistory()

    @Query("DELETE FROM history_tracks WHERE trackId NOT IN (SELECT trackId FROM history_tracks ORDER BY timestamp DESC LIMIT 10)")
    suspend fun pruneOldHistoryTracks()
}
