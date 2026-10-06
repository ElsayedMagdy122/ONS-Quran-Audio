package dev.sayed.uns.data.datasources.remote.dto.track

import dev.sayed.uns.data.datasources.remote.dto.album.RecitationAlbumDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SurahTrackDto(
    @SerialName("id") val id: String,
    @SerialName("albumId") val albumId: String,
    @SerialName("surahNumber") val surahNumber: Int,
    @SerialName("surahNameArabic") val surahNameArabic: String,
    @SerialName("surahNameEnglish") val surahNameEnglish: String,
    @SerialName("audioUrl") val audioUrl: String,
    @SerialName("durationMs") val durationMs: Long,
    @SerialName("playCount") val playCount: Long = 0,
    @SerialName("hasVerseTiming") val hasVerseTiming: Boolean,
    @SerialName("verse_timings") val verseTimings: List<VerseTimingDto>? = null,
    @SerialName("albums") val album: RecitationAlbumDto? = null
)
