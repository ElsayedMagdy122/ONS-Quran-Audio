package dev.sayed.uns.entity

data class Wallpaper(
    val id: String,
    val title: String = "",
    val category: String = "",
    val url: String,
    val isVideo: Boolean = false,
    val isFree: Boolean = false,
    val aspectRatio: Float = 1.0f,
    val localPath: String? = null
)
