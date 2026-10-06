package dev.sayed.uns.data.datasources.remote.dto.playlist

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String? = null,
    @SerialName("coverImageUrl") val coverImageUrl: String? = null,
    @SerialName("creatorId") val creatorId: String,
    @SerialName("isSystemCurated") val isSystemCurated: Boolean,
    @SerialName("createdAt") val createdAt: Long,
    @SerialName("updatedAt") val updatedAt: Long,
    @SerialName("items") val items: List<PlaylistItemDto> = emptyList()
)
