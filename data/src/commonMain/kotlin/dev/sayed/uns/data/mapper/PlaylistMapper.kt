package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.playlist.PlaylistDto
import dev.sayed.uns.data.datasources.remote.dto.playlist.PlaylistItemDto
import dev.sayed.uns.data.datasources.local.entity.PlaylistCacheEntity
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.*

fun PlaylistDto?.toEntity(isArabic: Boolean = true): Playlist? {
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
        items = items.mapNotNull { it.toEntity(isArabic) }
    )
}

fun PlaylistItemDto?.toEntity(isArabic: Boolean = true): PlaylistItem? {
    if (this == null) return null
    val mappedTrack = track.toEntity(isArabic) ?: return null
    return PlaylistItem(
        id = id,
        playlistId = playlistId,
        track = mappedTrack,
        addedAt = addedAt
    )
}

fun PlaylistDto.toCacheEntity(): PlaylistCacheEntity {
    return PlaylistCacheEntity(
        id = id,
        title = title,
        description = description,
        coverImageUrl = coverImageUrl,
        creatorId = creatorId,
        isSystemCurated = isSystemCurated,
        cachedAt = getCurrentTimeMillis()
    )
}

fun PlaylistCacheEntity.toDomain(): Playlist {
    return Playlist(
        id = id,
        title = title,
        description = description,
        coverImageUrl = coverImageUrl,
        creatorId = creatorId,
        isSystemCurated = isSystemCurated,
        createdAt = cachedAt,
        updatedAt = cachedAt,
        items = emptyList()
    )
}
