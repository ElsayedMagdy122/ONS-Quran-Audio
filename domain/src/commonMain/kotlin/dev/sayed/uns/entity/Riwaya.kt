package dev.sayed.uns.entity

/**
 * Represents a specific narration style (Riwaya) of the Quran.
 *
 * @property id Unique identifier for the narration style (e.g., "riwaya_hafs").
 * @property nameArabic The name of the Riwaya in Arabic.
 * @property nameEnglish The name of the Riwaya in English.
 * @property imageUrl URL to the icon or image representing this narration.
 * @property description A brief description or background of the narration style.
 */
data class Riwaya(
    val id: String,
    val nameArabic: String,
    val nameEnglish: String,
    val imageUrl: String,
    val description: String?
)