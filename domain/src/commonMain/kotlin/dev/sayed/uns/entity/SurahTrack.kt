package dev.sayed.uns.entity

data class SurahTrack(
    val id: String,
    val albumId: String,
    val surahNumber: Int,
    val titleArabic: String,
    val titleEnglish: String,
    val audioUrl: String,
    val durationMs: Long,
    val hasVerseTiming: Boolean,
    val verseTimings: List<VerseTiming>?,
    val album: RecitationAlbum? = null,
    val playbackPositionMs: Long = 0L
) {
    val title: String get() = titleArabic
}
