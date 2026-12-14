package dev.sayed.uns.data.datasources.remote.dto.track

import dev.sayed.uns.data.datasources.remote.dto.album.RecitationAlbumDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SurahNameDto(
    @SerialName("name_arabic") val nameArabic: String? = null,
    @SerialName("name_english") val nameEnglish: String? = null
)

@Serializable
data class SurahTrackDto(
    @SerialName("id") val id: String,
    @SerialName("album_id") val albumId: String,
    @SerialName("surah_number") val surahNumber: Int,
    @SerialName("surah_name_arabic") val surahNameArabic: String? = null,
    @SerialName("surah_name_english") val surahNameEnglish: String? = null,
    @SerialName("audio_url") val audioUrl: String,
    @SerialName("duration_ms") val durationMs: Long,
    @SerialName("play_count") val playCount: Long = 0,
    @SerialName("has_verse_timing") val hasVerseTiming: Boolean = false,
    @SerialName("verse_timings") val verseTimings: List<VerseTimingDto>? = null,
    @SerialName("albums") val album: RecitationAlbumDto? = null,
    @SerialName("surahs") val surahObj: SurahNameDto? = null
)
