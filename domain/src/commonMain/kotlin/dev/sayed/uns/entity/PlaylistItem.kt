package dev.sayed.uns.entity

/**
 * Represents an entry in a playlist.
 *
 * @property id Unique identifier for this playlist item.
 * @property playlistId Reference to the parent [Playlist] ID.
 * @property track The audio track associated with this item.
 * @property addedAt Timestamp when the track was added to the playlist.
 */
data class PlaylistItem(
    val id: String,
    val playlistId: String,
    val track: SurahTrack,
    val addedAt: Long
)