package dev.sayed.uns.data.datasources.remote.dto.playlist

import dev.sayed.uns.data.datasources.remote.dto.track.SurahTrackDto
import dev.sayed.uns.data.utils.TimestampSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaylistItemDto(
    @SerialName("id") val id: String,
    @SerialName("playlist_id") val playlistId: String,
    @SerialName("track_id") val trackId: String,
    @SerialName("tracks") val track: SurahTrackDto? = null,
    @Serializable(with = TimestampSerializer::class)
    @SerialName("added_at") val addedAt: Long = 0L
)
