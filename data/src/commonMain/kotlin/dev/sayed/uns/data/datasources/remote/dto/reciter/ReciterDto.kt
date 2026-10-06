package dev.sayed.uns.data.datasources.remote.dto.reciter

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReciterDto(
    @SerialName("id") val id: String,
    @SerialName("nameArabic") val nameArabic: String,
    @SerialName("nameEnglish") val nameEnglish: String,
    @SerialName("photoUrl") val photoUrl: String,
    @SerialName("bio") val bio: String? = null,
    @SerialName("country") val country: String? = null,
    @SerialName("viewCount") val viewCount: Long = 0
)