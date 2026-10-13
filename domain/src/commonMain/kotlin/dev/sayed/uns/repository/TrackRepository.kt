package dev.sayed.uns.repository

import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.entity.VerseTiming
import kotlinx.coroutines.flow.Flow

interface TrackRepository {
    fun getTracksByAlbum(albumId: String, page: Int = 1, pageSize: Int = 20): Flow<List<SurahTrack>>
    fun getTrendingTracks(page: Int = 1, pageSize: Int = 20): Flow<List<SurahTrack>>
    fun getVerseTimings(surahId: Int, albumId: String): Flow<List<VerseTiming>>
    fun searchTracks(query: String, page: Int, pageSize: Int): Flow<List<SurahTrack>>
    suspend fun recordPlayEvent(trackId: String)
}
