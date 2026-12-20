package dev.sayed.uns.data.datasources.remote.dto.track

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VerseTimingDto(
    @SerialName("verse_number") val verseNumber: Int,
    @SerialName("start_time_ms") val startTimeMs: Long,
    @SerialName("end_time_ms") val endTimeMs: Long
)
