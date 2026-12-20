package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.dao.HistoryDao
import dev.sayed.uns.data.mapper.toSurahTrack
import dev.sayed.uns.data.mapper.toHistoryTrackEntity
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class HistoryRepositoryImpl(
    private val historyDao: HistoryDao,
    private val preferencesManager: PreferencesManager
) : HistoryRepository {

    override fun getHistoryTracks(): Flow<List<SurahTrack>> {
        return combine(
            historyDao.getHistoryTracks(),
            preferencesManager.isArabicFlow
        ) { list, isArabic ->
            list.map { it.toSurahTrack(isArabic) }
        }
    }

    override suspend fun addHistoryTrack(track: SurahTrack) {
        historyDao.insertHistoryTrack(
            track.toHistoryTrackEntity(getCurrentTimeMillis())
        )
        try {
            historyDao.pruneOldHistoryTracks()
        } catch (_: Exception) {
        }
    }

    override suspend fun clearHistory() {
        historyDao.clearHistory()
    }

    override suspend fun deleteHistoryTrack(trackId: String) {
        historyDao.deleteHistoryTrack(trackId)
    }
}
