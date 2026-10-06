package dev.sayed.uns.data.datasources.local.entity

import androidx.room.Entity

@Entity(
    tableName = "favorite_tracks",
    primaryKeys = ["trackId", "albumId"]
)
data class FavoriteTrackEntity(
    val trackId: String,
    val albumId: String,
    val surahNumber: Int,
    val titleArabic: String,
    val titleEnglish: String,
    val audioUrl: String,
    val durationMs: Long,
    val reciterNameArabic: String,
    val reciterNameEnglish: String,
    val albumNameArabic: String?,
    val albumNameEnglish: String?,
    val imageUrl: String,
    val timestamp: Long
)
