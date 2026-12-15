package dev.sayed.uns.data.datasources.remote.dto.user

import dev.sayed.uns.data.utils.TimestampSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("profile_picture_url") val profilePictureUrl: String? = null,
    @Serializable(with = TimestampSerializer::class)
    @SerialName("created_at") val createdAt: Long = 0L,
    @SerialName("is_subscribed") val isSubscribed: Boolean = false,
    @SerialName("subscription_expiry") val subscriptionExpiry: Long? = null,
    @SerialName("is_banned") val isBanned: Boolean = false
)
