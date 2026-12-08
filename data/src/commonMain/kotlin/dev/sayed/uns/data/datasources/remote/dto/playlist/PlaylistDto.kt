package dev.sayed.uns.data.datasources.remote.dto.playlist

import dev.sayed.uns.data.utils.TimestampSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String? = null,
    @SerialName("cover_image_url") val coverImageUrl: String? = null,
    @SerialName("owner_id") val ownerId: String? = null,
    @SerialName("is_system_curated") val isSystemCurated: Boolean = false,
    @Serializable(with = TimestampSerializer::class)
    @SerialName("created_at") val createdAt: Long = 0L,
    @Serializable(with = TimestampSerializer::class)
    @SerialName("updated_at") val updatedAt: Long = 0L,
    @SerialName("playlist_items") val items: List<PlaylistItemDto>? = emptyList()
)
