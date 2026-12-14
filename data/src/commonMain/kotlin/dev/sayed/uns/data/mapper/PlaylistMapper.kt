package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.playlist.PlaylistDto
import dev.sayed.uns.data.datasources.remote.dto.playlist.PlaylistItemDto
import dev.sayed.uns.data.datasources.local.entity.PlaylistCacheEntity
import dev.sayed.uns.data.utils.formatStorageUrl
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.*

fun PlaylistDto?.toPlaylist(isArabic: Boolean = true): Playlist? {
    if (this == null) return null
    return Playlist(
        id = id,
        title = title,
        description = description,
        coverImageUrl = formatStorageUrl(coverImageUrl, "album_cover"),
        ownerId = ownerId,
        isSystemCurated = isSystemCurated,
        createdAt = createdAt,
        updatedAt = updatedAt,
        items = items?.mapNotNull { it.toPlaylistItem(isArabic) } ?: emptyList()
    )
}

fun PlaylistItemDto?.toPlaylistItem(isArabic: Boolean = true): PlaylistItem? {
    if (this == null) return null
    val mappedTrack = track?.toSurahTrack(isArabic) ?: return null
    return PlaylistItem(
        id = id,
        playlistId = playlistId,
        track = mappedTrack,
        addedAt = addedAt
    )
}

fun PlaylistDto.toPlaylistCacheEntity(): PlaylistCacheEntity {
    return PlaylistCacheEntity(
        id = id,
        title = title,
        description = description,
        coverImageUrl = formatStorageUrl(coverImageUrl, "album_cover"),
        ownerId = ownerId,
        isSystemCurated = isSystemCurated,
        cachedAt = getCurrentTimeMillis()
    )
}

fun PlaylistCacheEntity.toPlaylist(): Playlist {
    return Playlist(
        id = id,
        title = title,
        description = description,
        coverImageUrl = coverImageUrl,
        ownerId = ownerId,
        isSystemCurated = isSystemCurated,
        createdAt = cachedAt,
        updatedAt = cachedAt,
        items = emptyList()
    )
}
