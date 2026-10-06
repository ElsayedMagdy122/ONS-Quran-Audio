package dev.sayed.uns.data.datasources.remote.dto.track

import kotlinx.serialization.Serializable

@Serializable
data class VerseTimingDto(
    val verseNumber: Int,
    val startTimeMs: Long,
    val endTimeMs: Long
)
