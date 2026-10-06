package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.album.RecitationAlbumDto
import dev.sayed.uns.data.datasources.remote.dto.reciter.ReciterDto
import dev.sayed.uns.data.datasources.remote.dto.track.RiwayaDto
import dev.sayed.uns.data.datasources.remote.dto.track.SurahTrackDto
import dev.sayed.uns.data.datasources.remote.dto.track.VerseTimingDto
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.entity.VerseTiming

fun RiwayaDto?.toEntity(isArabic: Boolean = true): Riwaya? {
    if (this == null) return null
    val chosenName = if (isArabic) nameArabic.ifEmpty { nameEnglish } else nameEnglish.ifEmpty { nameArabic }
    return Riwaya(
        id = id,
        name = chosenName,
        imageUrl = imageUrl,
        description = description
    )
}

fun ReciterDto?.toEntity(isArabic: Boolean = true): Reciter? {
    if (this == null) return null
    val chosenName = if (isArabic) nameArabic.ifEmpty { nameEnglish } else nameEnglish.ifEmpty { nameArabic }
    return Reciter(
        id = id,
        name = chosenName,
        photoUrl = photoUrl,
        bio = bio,
        country = country
    )
}

fun RecitationAlbumDto?.toEntity(isArabic: Boolean = true): RecitationAlbum? {
    if (this == null) return null
    val mappedRiwaya = riwaya.toEntity(isArabic) ?: return null
    val albumTitle = if (isArabic) titleArabic.ifEmpty { titleEnglish } else titleEnglish.ifEmpty { titleArabic }
    return RecitationAlbum(
        id = id,
        reciterId = reciterId,
        riwaya = mappedRiwaya,
        title = albumTitle,
        coverImageUrl = coverImageUrl,
        surahsCount = surahsCount,
        type = type,
        serverApiId = serverApiId,
        reciter = reciter.toEntity(isArabic)
    )
}

fun SurahTrackDto?.toEntity(isArabic: Boolean = true): SurahTrack? {
    if (this == null) return null
    val trackTitle = if (isArabic) surahNameArabic.ifEmpty { surahNameEnglish } else surahNameEnglish.ifEmpty { surahNameArabic }
    return SurahTrack(
        id = id,
        albumId = albumId,
        surahNumber = surahNumber,
        title = trackTitle,
        audioUrl = audioUrl,
        durationMs = durationMs,
        hasVerseTiming = hasVerseTiming,
        verseTimings = verseTimings?.mapNotNull { it.toEntity() } ?: emptyList(),
        album = album.toEntity(isArabic)
    )
}

fun VerseTimingDto?.toEntity(): VerseTiming? {
    if (this == null) return null
    return VerseTiming(
        verseNumber = verseNumber,
        startTimeMs = startTimeMs,
        endTimeMs = endTimeMs
    )
}
