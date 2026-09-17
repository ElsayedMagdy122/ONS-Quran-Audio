package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.dto.album.RecitationAlbumDto
import dev.sayed.uns.data.dto.reciter.ReciterDto
import dev.sayed.uns.data.dto.track.RiwayaDto
import dev.sayed.uns.data.dto.track.SurahTrackDto
import dev.sayed.uns.data.dto.track.VerseTimingDto
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.entity.VerseTiming

fun RiwayaDto?.toEntity(): Riwaya? {
    if (this == null) return null
    return Riwaya(
        id = id,
        nameArabic = nameArabic,
        nameEnglish = nameEnglish,
        imageUrl = imageUrl,
        description = description
    )
}

fun ReciterDto?.toEntity(): Reciter? {
    if (this == null) return null
    return Reciter(
        id = id,
        nameArabic = nameArabic,
        nameEnglish = nameEnglish,
        photoUrl = photoUrl,
        bio = bio,
        country = country
    )
}

fun RecitationAlbumDto?.toEntity(): RecitationAlbum? {
    if (this == null) return null
    val mappedRiwaya = riwaya.toEntity() ?: return null
    return RecitationAlbum(
        id = id,
        reciterId = reciterId,
        riwaya = mappedRiwaya,
        titleArabic = titleArabic,
        titleEnglish = titleEnglish,
        coverImageUrl = coverImageUrl,
        surahsCount = surahsCount,
        type = type,
        serverApiId = serverApiId,
        reciter = reciter.toEntity()
    )
}

fun SurahTrackDto?.toEntity(): SurahTrack? {
    if (this == null) return null
    return SurahTrack(
        id = id,
        albumId = albumId,
        surahNumber = surahNumber,
        surahNameArabic = surahNameArabic,
        surahNameEnglish = surahNameEnglish,
        audioUrl = audioUrl,
        durationMs = durationMs,
        hasVerseTiming = hasVerseTiming,
        verseTimings = verseTimings?.mapNotNull { it.toEntity() } ?: emptyList(),
        album = album.toEntity()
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
