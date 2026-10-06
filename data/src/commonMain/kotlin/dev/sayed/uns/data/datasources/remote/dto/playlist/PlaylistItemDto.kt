package dev.sayed.uns.data.datasources.remote.dto.playlist

import dev.sayed.uns.data.datasources.remote.dto.track.SurahTrackDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistItemDto(
    @SerialName("id") val id: String,
    @SerialName("playlistId") val playlistId: String,
    @SerialName("trackId") val trackId: String,
    @SerialName("tracks") val track: SurahTrackDto,
    @SerialName("addedAt") val addedAt: Long
)
