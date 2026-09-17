package dev.sayed.uns.repository

import dev.sayed.uns.entity.Playlist
import kotlinx.coroutines.flow.Flow

/**
 * Manages user-created and system-curated playlists.
 */
interface PlaylistRepository {
    fun getRandomSystemPlaylists(limit: Int = 10): Flow<List<Playlist>>
}
