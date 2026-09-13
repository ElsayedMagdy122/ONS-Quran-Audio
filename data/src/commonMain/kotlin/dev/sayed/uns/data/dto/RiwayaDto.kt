package dev.sayed.uns.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RiwayaDto(
    val id: String,
    val nameArabic: String,
    val nameEnglish: String,
    val imageUrl: String,
    val description: String? = null
)
