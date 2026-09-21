package dev.sayed.uns.entity

/**
 * Represents a collection of audio tracks curated by the system or a user.
 *
 * @property id Unique identifier for the playlist.
 * @property title The display title of the playlist (e.g., "Calming Recitations").
 * @property description A brief summary of the playlist's content.
 * @property coverImageUrl URL to the playlist's cover art.
 * @property creatorId The UID of the user who created the playlist, or "SYSTEM".
 * @property isSystemCurated True if the playlist is officially managed by the app.
 * @property createdAt Timestamp when the playlist was first created.
 * @property updatedAt Timestamp of the last modification.
 * @property items The list of tracks included in this playlist.
 */
data class Playlist(
    val id: String,
    val title: String,
    val description: String?,
    val coverImageUrl: String?,
    val creatorId: String,
    val isSystemCurated: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val items: List<PlaylistItem>
)

