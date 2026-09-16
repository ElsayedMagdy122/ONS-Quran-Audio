package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.dto.playlist.PlaylistDto
import dev.sayed.uns.data.dto.playlist.PlaylistItemDto
import dev.sayed.uns.entity.*

fun PlaylistDto?.toEntity(): Playlist? {
    if (this == null) return null
    return Playlist(
        id = id,
        title = title,
        description = description,
        coverImageUrl = coverImageUrl,
        creatorId = creatorId,
        isSystemCurated = isSystemCurated,
        createdAt = createdAt,
        updatedAt = updatedAt,
        items = items.mapNotNull { it.toEntity() }
    )
}

fun PlaylistItemDto?.toEntity(): PlaylistItem? {
    if (this == null) return null
    val mappedTrack = track.toEntity() ?: return null
    return PlaylistItem(
        id = id,
        playlistId = playlistId,
        track = mappedTrack,
        addedAt = addedAt
    )
}
