package dev.sayed.uns.entity

/**
 * Represents a Quran reciter.
 *
 * @property id Unique identifier for the reciter (e.g., "reciter_elhasary").
 * @property nameArabic The reciter's name in Arabic.
 * @property nameEnglish The reciter's name in English.
 * @property photoUrl URL to the reciter's photograph.
 * @property bio A brief biography or historical information about the reciter.
 * @property country The country of origin for the reciter.
 */
data class Reciter(
    val id: String,
    val nameArabic: String,
    val nameEnglish: String,
    val photoUrl: String,
    val bio: String? ,
    val country: String?
)