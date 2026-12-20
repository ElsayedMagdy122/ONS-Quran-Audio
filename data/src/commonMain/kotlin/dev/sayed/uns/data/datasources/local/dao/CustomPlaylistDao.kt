package dev.sayed.uns.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.sayed.uns.data.datasources.local.entity.CustomPlaylistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomPlaylistDao {
    @Query("SELECT * FROM custom_playlists ORDER BY timestamp DESC")
    fun getCustomPlaylists(): Flow<List<CustomPlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(playlist: CustomPlaylistEntity)

    @Query("DELETE FROM custom_playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: String)

    @Query("DELETE FROM custom_playlists")
    suspend fun clearPlaylists()
}
