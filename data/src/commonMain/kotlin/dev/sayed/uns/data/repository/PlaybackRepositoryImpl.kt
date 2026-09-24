package dev.sayed.uns.data.repository

import dev.sayed.uns.data.local.UnsDatabase
import dev.sayed.uns.data.local.entity.LastPlayedTrackEntity
import dev.sayed.uns.data.local.entity.toDomain
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.repository.PlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class PlaybackRepositoryImpl(
    private val database: UnsDatabase
) : PlaybackRepository {

    override fun getLastPlayedTrack(): Flow<SurahTrack?> {
        return database.lastPlayedTrackDao().getRecentlyPlayedTracks().map { list ->
            list.firstOrNull()?.toDomain()
        }
    }

    override fun getRecentlyPlayedTracks(): Flow<List<SurahTrack>> {
        return database.lastPlayedTrackDao().getRecentlyPlayedTracks().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun saveLastPlayedTrack(track: SurahTrack) {
        val list = database.lastPlayedTrackDao().getRecentlyPlayedTracks().first()
        val topTrack = list.firstOrNull()
        if (topTrack?.trackId == track.id) {
            return
        }
        database.lastPlayedTrackDao().deleteByTrackId(track.id)
        val reciterName = track.album?.reciter?.name ?: track.album?.titleArabic ?: "قارئ غير معروف"
        val albumName = track.album?.titleArabic
        val imageUrl = track.album?.reciter?.photoUrl ?: track.album?.coverImageUrl ?: ""
        val entity = LastPlayedTrackEntity(
            trackId = track.id,
            albumId = track.albumId,
            surahNumber = track.surahNumber,
            title = track.title,
            audioUrl = track.audioUrl,
            durationMs = track.durationMs,
            reciterName = reciterName,
            albumName = albumName,
            imageUrl = imageUrl,
            playbackPositionMs = 0L,
            timestamp = getCurrentTimeMillis()
        )
        database.lastPlayedTrackDao().insertLastPlayedTrack(entity)
        database.lastPlayedTrackDao().deleteOldTracks()
    }
}
