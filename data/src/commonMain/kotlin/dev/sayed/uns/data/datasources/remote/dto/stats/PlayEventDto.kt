package dev.sayed.uns.data.datasources.remote.dto.stats

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayEventDto(
    @SerialName("track_id") val trackId: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("listened_seconds") val listenedSeconds: Int = 0
)
