package dev.sayed.uns.data.datasources.remote.dto.quran_text

import kotlinx.serialization.Serializable

@Serializable
data class SurahDto(
    val id: Int,
    val name: String,
    val transliteration: String,
    val type: String,
    val total_verses: Int,
    val verses: List<VerseDto>
)