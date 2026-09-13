package dev.sayed.uns.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class SurahTrackDto(
    val id: String,
    val albumId: String,
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val audioUrl: String,
    val durationMs: Long,
    val hasVerseTiming: Boolean,
    val verseTimings: List<VerseTimingDto>? = null
)
