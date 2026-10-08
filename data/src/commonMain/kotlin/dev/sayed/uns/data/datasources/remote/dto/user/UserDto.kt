package dev.sayed.uns.data.datasources.remote.dto.user

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("profile_picture_url") val profilePictureUrl: String? = null,
    @SerialName("created_at") val createdAt: Long = 0L
)
