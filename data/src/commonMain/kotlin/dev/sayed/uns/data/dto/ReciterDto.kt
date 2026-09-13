package dev.sayed.uns.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ReciterDto(
    val id: String,
    val nameArabic: String,
    val nameEnglish: String,
    val photoUrl: String,
    val bio: String? = null,
    val country: String? = null
)
