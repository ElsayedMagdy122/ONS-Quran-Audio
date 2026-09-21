package dev.sayed.uns.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import dev.sayed.uns.data.local.entity.LastPlayedTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LastPlayedTrackDao {
    @Query("SELECT * FROM last_played_track WHERE id = 'current_session'")
    fun getLastPlayedTrack(): Flow<LastPlayedTrackEntity?>

    @Upsert
    suspend fun upsertLastPlayedTrack(track: LastPlayedTrackEntity)
}
