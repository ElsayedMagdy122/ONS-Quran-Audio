package dev.sayed.uns.data.repository

import dev.sayed.uns.data.local.UnsDatabase
import dev.sayed.uns.data.local.entity.LastPlayedTrackEntity
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.repository.PlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaybackRepositoryImpl(
    private val database: UnsDatabase
) : PlaybackRepository {

    override fun getLastPlayedTrack(): Flow<SurahTrack?> {
        return database.lastPlayedTrackDao().getLastPlayedTrack().map { it?.let { entity ->
            SurahTrack(
                id = entity.trackId,
                albumId = entity.albumId,
                surahNumber = entity.surahNumber,
                surahNameArabic = entity.surahNameArabic,
                surahNameEnglish = entity.surahNameEnglish,
                audioUrl = entity.audioUrl,
                durationMs = entity.durationMs,
                hasVerseTiming = false,
                verseTimings = null,
                album = null
            )
        }}
    }

    override suspend fun saveLastPlayedTrack(track: SurahTrack, positionMs: Long) {
        val entity = LastPlayedTrackEntity(
            trackId = track.id,
            albumId = track.albumId,
            surahNumber = track.surahNumber,
            surahNameArabic = track.surahNameArabic,
            surahNameEnglish = track.surahNameEnglish,
            audioUrl = track.audioUrl,
            durationMs = track.durationMs,
            playbackPositionMs = positionMs,
            timestamp = getCurrentTimeMillis()
        )
        database.lastPlayedTrackDao().upsertLastPlayedTrack(entity)
    }
}
