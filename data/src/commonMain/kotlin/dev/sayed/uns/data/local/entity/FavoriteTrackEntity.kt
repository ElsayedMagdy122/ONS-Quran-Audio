package dev.sayed.uns.data.local.entity

import androidx.room.Entity
import dev.sayed.uns.entity.SurahTrack

@Entity(
    tableName = "favorite_tracks",
    primaryKeys = ["trackId", "albumId"]
)
data class FavoriteTrackEntity(
    val trackId: String,
    val albumId: String,
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val audioUrl: String,
    val durationMs: Long,
    val timestamp: Long
)

fun FavoriteTrackEntity.toDomain(): SurahTrack = SurahTrack(
    id = trackId,
    albumId = albumId,
    surahNumber = surahNumber,
    surahNameArabic = surahNameArabic,
    surahNameEnglish = surahNameEnglish,
    audioUrl = audioUrl,
    durationMs = durationMs,
    hasVerseTiming = false,
    verseTimings = null,
    album = null
)

fun SurahTrack.toFavoriteEntity(timestamp: Long): FavoriteTrackEntity = FavoriteTrackEntity(
    trackId = id,
    albumId = albumId,
    surahNumber = surahNumber,
    surahNameArabic = surahNameArabic,
    surahNameEnglish = surahNameEnglish,
    audioUrl = audioUrl,
    durationMs = durationMs,
    timestamp = timestamp
)
