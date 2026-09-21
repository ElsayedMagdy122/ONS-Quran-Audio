package dev.sayed.uns.data.dto.playlist

import dev.sayed.uns.data.dto.track.SurahTrackDto
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistItemDto(
    val id: String,
    val playlistId: String,
    val track: SurahTrackDto,
    val addedAt: Long
)
