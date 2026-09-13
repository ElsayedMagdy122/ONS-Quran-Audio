package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.dto.*
import dev.sayed.uns.entity.*

fun RiwayaDto.toEntity() = Riwaya(
    id = id,
    nameArabic = nameArabic,
    nameEnglish = nameEnglish,
    imageUrl = imageUrl,
    description = description
)

fun ReciterDto.toEntity() = Reciter(
    id = id,
    nameArabic = nameArabic,
    nameEnglish = nameEnglish,
    photoUrl = photoUrl,
    bio = bio,
    country = country
)

fun RecitationAlbumDto.toEntity() = RecitationAlbum(
    id = id,
    reciterId = reciterId,
    riwaya = riwaya.toEntity(),
    titleArabic = titleArabic,
    titleEnglish = titleEnglish,
    coverImageUrl = coverImageUrl,
    surahsCount = surahsCount,
    serverApiId = serverApiId
)

fun SurahTrackDto.toEntity() = SurahTrack(
    id = id,
    albumId = albumId,
    surahNumber = surahNumber,
    surahNameArabic = surahNameArabic,
    surahNameEnglish = surahNameEnglish,
    audioUrl = audioUrl,
    durationMs = durationMs,
    hasVerseTiming = hasVerseTiming,
    verseTimings = verseTimings?.map { it.toEntity() }
)

fun VerseTimingDto.toEntity() = VerseTiming(
    verseNumber = verseNumber,
    startTimeMs = startTimeMs,
    endTimeMs = endTimeMs
)

fun PlaylistDto.toEntity() = Playlist(
    id = id,
    title = title,
    description = description,
    coverImageUrl = coverImageUrl,
    creatorId = creatorId,
    isSystemCurated = isSystemCurated,
    createdAt = createdAt,
    updatedAt = updatedAt,
    items = items.map { it.toEntity() }
)

fun PlaylistItemDto.toEntity() = PlaylistItem(
    id = id,
    playlistId = playlistId,
    track = track.toEntity(),
    addedAt = addedAt
)
