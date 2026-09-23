package dev.sayed.uns.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import dev.sayed.uns.entity.SurahTrack

@Entity(tableName = "last_played_tracks")
data class LastPlayedTrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val trackId: String,
    val albumId: String,
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val audioUrl: String,
    val durationMs: Long,
    val reciterName: String,
    val albumName: String?,
    val imageUrl: String,
    val playbackPositionMs: Long,
    val timestamp: Long
)

fun LastPlayedTrackEntity.toDomain(): SurahTrack = SurahTrack(
    id = trackId,
    albumId = albumId,
    surahNumber = surahNumber,
    surahNameArabic = surahNameArabic,
    surahNameEnglish = surahNameEnglish,
    audioUrl = audioUrl,
    durationMs = durationMs,
    hasVerseTiming = false,
    verseTimings = null,
    album = RecitationAlbum(
        id = albumId,
        reciterId = "",
        riwaya = Riwaya("", "", "", "", null),
        titleArabic = albumName ?: surahNameArabic,
        titleEnglish = surahNameEnglish,
        coverImageUrl = imageUrl,
        surahsCount = 114,
        type = "",
        serverApiId = null,
        reciter = Reciter(
            id = "",
            nameArabic = reciterName,
            nameEnglish = "",
            photoUrl = imageUrl,
            bio = null,
            country = null
        )
    )
)
