package dev.sayed.uns.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecitationAlbumDto(
    val id: String,
    val reciterId: String,
    val riwaya: RiwayaDto,
    val titleArabic: String,
    val titleEnglish: String,
    val type: String,
    val coverImageUrl: String,
    val surahsCount: Int,
    val serverApiId: String? = null
)
