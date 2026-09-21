package dev.sayed.uns.entity

/**
 * Represents an individual audio track for a Surah.
 *
 * @property id Unique identifier for the track.
 * @property albumId Reference to the [RecitationAlbum] ID.
 * @property surahNumber The number of the Surah (1 to 114).
 * @property surahNameArabic The name of the Surah in Arabic.
 * @property surahNameEnglish The name of the Surah in English.
 * @property audioUrl Direct link to the audio file for streaming.
 * @property durationMs The length of the track in milliseconds.
 * @property hasVerseTiming Indicates if timing data is available for verse-by-verse synchronization.
 * @property verseTimings Optional list of [VerseTiming] for word/verse highlighting.
 */
data class SurahTrack(
    val id: String,
    val albumId: String,
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val audioUrl: String,
    val durationMs: Long,
    val hasVerseTiming: Boolean,
    val verseTimings: List<VerseTiming>?,
    val album: RecitationAlbum? = null
)

