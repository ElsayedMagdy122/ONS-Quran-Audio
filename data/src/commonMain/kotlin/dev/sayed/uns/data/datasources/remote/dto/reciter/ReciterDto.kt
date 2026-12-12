package dev.sayed.uns.data.datasources.remote.dto.reciter

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReciterDto(
    @SerialName("id") val id: String,
    @SerialName("name_arabic") val nameArabic: String,
    @SerialName("name_english") val nameEnglish: String? = null,
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("bio") val bio: String? = null,
    @SerialName("country") val country: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)
