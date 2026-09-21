package dev.sayed.uns.data.dto.quran_text

import kotlinx.serialization.Serializable

@Serializable
data class VerseDto(
    val id: Int,
    val aya_no: Int,
    val text: String,
    val text_emlaey: String,
    val page: Int,
    val jozz: Int
)