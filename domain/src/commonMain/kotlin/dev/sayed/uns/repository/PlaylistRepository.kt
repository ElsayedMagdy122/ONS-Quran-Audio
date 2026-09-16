package dev.sayed.uns.repository

import dev.sayed.uns.entity.Playlist
import dev.sayed.uns.entity.PlaylistItem
import kotlinx.coroutines.flow.Flow

/**
 * Manages user-created and system-curated playlists.
 */
interface PlaylistRepository {
    fun getPlaylists(page: Int = 1, pageSize: Int = 20): Flow<List<Playlist>>
    fun getPlaylistById(id: String): Flow<Playlist?>
    suspend fun createPlaylist(title: String, description: String?): Result<Playlist>
    suspend fun updatePlaylist(playlist: Playlist): Result<Unit>
    suspend fun deletePlaylist(id: String): Result<Unit>
    suspend fun addTrackToPlaylist(playlistId: String, trackId: String): Result<PlaylistItem>
    suspend fun removeTrackFromPlaylist(itemId: String): Result<Unit>
}
