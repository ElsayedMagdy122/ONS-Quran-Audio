package dev.sayed.uns.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class VerseTimingDto(
    val verseNumber: Int,
    val startTimeMs: Long,
    val endTimeMs: Long
)
