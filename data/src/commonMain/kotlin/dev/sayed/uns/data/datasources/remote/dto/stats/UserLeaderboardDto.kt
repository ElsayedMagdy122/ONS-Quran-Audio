package dev.sayed.uns.data.datasources.remote.dto.stats

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserLeaderboardDto(
    @SerialName("user_id") val userId: String = "",
    @SerialName("user_name") val userName: String = "مستمع",
    @SerialName("profile_picture_url") val profilePictureUrl: String? = null,
    @SerialName("total_listen_seconds") val totalListenSeconds: Long = 0,
    @SerialName("total_play_count") val totalPlayCount: Long = 0
)
