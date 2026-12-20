package dev.sayed.uns.data.datasources.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_tracks")
data class HistoryEntity(
    @PrimaryKey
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
