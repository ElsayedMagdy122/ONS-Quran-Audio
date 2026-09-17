package dev.sayed.uns.entity

/**
 * Represents a full recitation collection (e.g., a complete Mushaf) by a specific reciter.
 *
 * @property id Unique identifier for the album (e.g., "album_hasary_hafs_murattal").
 * @property reciterId Reference to the [Reciter] ID.
 * @property riwaya The specific narration style used in this recitation.
 * @property titleArabic Title of the album in Arabic (e.g., "المصحف المرتل").
 * @property titleEnglish Title of the album in English (e.g., "Murattal Recitation").
 * @property coverImageUrl URL to the album's cover image.
 * @property surahsCount Total number of Surahs available in this album.
 * @property type The type of recitation (e.g., "مرتل", "مجود").
 * @property serverApiId External ID for synchronization with providers like MP3Quran.
 */
data class RecitationAlbum(
    val id: String,
    val reciterId: String,
    val riwaya: Riwaya,
    val titleArabic: String,
    val titleEnglish: String,
    val coverImageUrl: String,
    val surahsCount: Int,
    val type: String,
    val serverApiId: String?,
    val reciter: Reciter? = null
)
