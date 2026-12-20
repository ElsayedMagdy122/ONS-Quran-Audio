package dev.sayed.uns.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.sayed.uns.data.datasources.local.entity.CustomPlaylistTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomPlaylistTrackDao {
    @Query("SELECT * FROM custom_playlist_tracks WHERE playlistId = :playlistId ORDER BY addedAt DESC")
    fun getTracksByPlaylist(playlistId: String): Flow<List<CustomPlaylistTrackEntity>>

    @Query("SELECT * FROM custom_playlist_tracks ORDER BY addedAt DESC")
    fun getAllTracks(): Flow<List<CustomPlaylistTrackEntity>>

    @Query("SELECT playlistId FROM custom_playlist_tracks WHERE trackId = :trackId")
    fun getPlaylistsContainingTrack(trackId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: CustomPlaylistTrackEntity)

    @Query("DELETE FROM custom_playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeTrack(playlistId: String, trackId: String)

    @Query("DELETE FROM custom_playlist_tracks WHERE playlistId = :playlistId")
    suspend fun deleteTracksForPlaylist(playlistId: String)
}
