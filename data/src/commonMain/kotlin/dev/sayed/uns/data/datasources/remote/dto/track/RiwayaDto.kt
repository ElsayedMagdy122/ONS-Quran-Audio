package dev.sayed.uns.data.datasources.remote.dto.track

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RiwayaDto(
    @SerialName("id") val id: String,
    @SerialName("nameArabic") val nameArabic: String,
    @SerialName("nameEnglish") val nameEnglish: String,
    @SerialName("imageUrl") val imageUrl: String,
    @SerialName("description") val description: String? = null
)
