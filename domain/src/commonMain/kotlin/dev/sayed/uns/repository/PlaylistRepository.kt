package dev.sayed.uns.repository

import dev.sayed.uns.entity.Playlist
import dev.sayed.uns.entity.SurahTrack
import kotlinx.coroutines.flow.Flow

/**
 * Manages user-created and system-curated playlists.
 */
interface PlaylistRepository {
    fun getRandomSystemPlaylists(limit: Int = 10): Flow<List<Playlist>>
    fun getPlaylistDetails(playlistId: String): Flow<Playlist?>
    fun getTracksByPlaylist(playlistId: String, page: Int = 1, pageSize: Int = 20): Flow<List<SurahTrack>>

    fun getCustomPlaylists(): Flow<List<Playlist>>
    suspend fun createCustomPlaylist(title: String)
    suspend fun deleteCustomPlaylist(playlistId: String)

    suspend fun addTrackToPlaylist(playlistId: String, track: SurahTrack)
    suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String)
    fun getPlaylistsContainingTrack(trackId: String): Flow<List<String>>
    fun getTracksByCustomPlaylist(playlistId: String): Flow<List<SurahTrack>>
}
