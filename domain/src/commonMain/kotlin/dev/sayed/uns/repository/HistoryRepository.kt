package dev.sayed.uns.repository

import dev.sayed.uns.entity.SurahTrack
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun getHistoryTracks(): Flow<List<SurahTrack>>
    suspend fun addHistoryTrack(track: SurahTrack)
    suspend fun deleteHistoryTrack(trackId: String)
    suspend fun clearHistory()
}
