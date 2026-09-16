package dev.sayed.uns.repository

import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.entity.VerseTiming
import kotlinx.coroutines.flow.Flow

interface TrackRepository {
    fun getTracksByAlbum(albumId: String, page: Int = 1, pageSize: Int = 20): Flow<List<SurahTrack>>
    fun getAllTracks(page: Int = 1, pageSize: Int = 20): Flow<List<SurahTrack>>
    fun getTrackById(id: String): Flow<SurahTrack?>
    fun getVerseTimings(surahId: Int, reciterName: String): Flow<List<VerseTiming>>
}
