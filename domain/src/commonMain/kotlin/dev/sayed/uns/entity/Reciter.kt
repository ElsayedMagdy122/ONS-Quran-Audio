package dev.sayed.uns.entity

data class Reciter(
    val id: String,
    val nameArabic: String,
    val nameEnglish: String,
    val photoUrl: String,
    val bio: String?,
    val country: String?
) {
    val name: String get() = nameArabic
}
