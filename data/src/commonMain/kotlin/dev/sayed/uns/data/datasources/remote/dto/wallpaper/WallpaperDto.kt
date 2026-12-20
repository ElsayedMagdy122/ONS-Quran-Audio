package dev.sayed.uns.data.datasources.remote.dto.wallpaper

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    @SerialName("id") val id: String = "",
    @SerialName("name_ar") val nameAr: String = "",
    @SerialName("name_en") val nameEn: String = ""
)

@Serializable
data class WallpaperDto(
    @SerialName("id") val id: String = "",
    @SerialName("category_id") val categoryId: String = "",
    @SerialName("url") val url: String = "",
    @SerialName("is_video") val isVideo: Boolean = false,
    @SerialName("is_free") val isFree: Boolean = false,
    @SerialName("aspect_ratio") val aspectRatio: Float = 1.0f
)
