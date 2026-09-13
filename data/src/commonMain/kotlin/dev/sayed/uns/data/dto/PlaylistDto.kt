package dev.sayed.uns.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PlaylistDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val coverImageUrl: String? = null,
    val creatorId: String,
    val isSystemCurated: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val items: List<PlaylistItemDto> = emptyList()
)
