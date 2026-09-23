package dev.sayed.uns.repository

import dev.sayed.uns.entity.SurahTrack
import kotlinx.coroutines.flow.Flow

interface PlaybackRepository {
    fun getLastPlayedTrack(): Flow<SurahTrack?>
    fun getRecentlyPlayedTracks(): Flow<List<SurahTrack>>
    suspend fun saveLastPlayedTrack(track: SurahTrack, positionMs: Long = 0L)
}
