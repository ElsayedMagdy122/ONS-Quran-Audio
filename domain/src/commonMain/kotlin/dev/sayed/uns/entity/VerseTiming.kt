package dev.sayed.uns.entity

import kotlinx.serialization.Serializable

/**
 * Timing metadata for a specific verse to sync text highlighting with audio.
 *
 * @property verseNumber The number of the verse.
 * @property startTimeMs Start time in milliseconds from the beginning of the track.
 * @property endTimeMs End time in milliseconds from the beginning of the track.
 */
@Serializable
data class VerseTiming(
    val verseNumber: Int,
    val startTimeMs: Long,
    val endTimeMs: Long
)
