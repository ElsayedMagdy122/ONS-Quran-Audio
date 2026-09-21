package dev.sayed.uns.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "last_played_track")
data class LastPlayedTrackEntity(
    @PrimaryKey val id: String = "current_session",
    val trackId: String,
    val albumId: String,
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val audioUrl: String,
    val durationMs: Long,
    val playbackPositionMs: Long,
    val timestamp: Long
)
