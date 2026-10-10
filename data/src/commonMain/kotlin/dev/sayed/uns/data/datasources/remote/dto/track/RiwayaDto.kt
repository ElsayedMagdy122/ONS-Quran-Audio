package dev.sayed.uns.data.datasources.remote.dto.track

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RiwayaDto(
    @SerialName("id") val id: String,
    @SerialName("name_arabic") val nameArabic: String,
    @SerialName("name_english") val nameEnglish: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("description") val description: String? = null
)
