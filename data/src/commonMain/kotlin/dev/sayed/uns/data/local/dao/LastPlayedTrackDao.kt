package dev.sayed.uns.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.sayed.uns.data.local.entity.LastPlayedTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LastPlayedTrackDao {
    @Query("SELECT * FROM last_played_tracks ORDER BY timestamp DESC LIMIT 20")
    fun getRecentlyPlayedTracks(): Flow<List<LastPlayedTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLastPlayedTrack(track: LastPlayedTrackEntity)

    @Query("DELETE FROM last_played_tracks WHERE trackId = :trackId")
    suspend fun deleteByTrackId(trackId: String)

    @Query("DELETE FROM last_played_tracks WHERE id NOT IN (SELECT id FROM last_played_tracks ORDER BY timestamp DESC LIMIT 20)")
    suspend fun deleteOldTracks()
}
