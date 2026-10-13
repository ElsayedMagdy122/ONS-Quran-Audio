package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.mapper.toSurahTrack as toDomainEntity
import dev.sayed.uns.data.datasources.remote.RecitationRemoteDataSource
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.entity.VerseTiming
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class TrackRepositoryImpl(
    private val remoteDataSource: RecitationRemoteDataSource,
    private val preferencesManager: PreferencesManager
) : TrackRepository {

    override fun getTracksByAlbum(
        albumId: String,
        page: Int,
        pageSize: Int
    ): Flow<List<SurahTrack>> = flow {
        val dtos = remoteDataSource.fetchTracksByAlbum(albumId, page, pageSize)
        emit(dtos.mapNotNull { it.toDomainEntity(preferencesManager.isArabic()) })
    }

    override fun getTrendingTracks(page: Int, pageSize: Int): Flow<List<SurahTrack>> = flow {
        val dtos = remoteDataSource.fetchTrendingTracks(page, pageSize)
        emit(dtos.mapNotNull { it.toDomainEntity(preferencesManager.isArabic()) })
    }

    override fun getVerseTimings(surahId: Int, albumId: String): Flow<List<VerseTiming>> = flow {
        emit(remoteDataSource.getVerseTimings(surahId, albumId))
    }

    override fun searchTracks(query: String, page: Int, pageSize: Int): Flow<List<SurahTrack>> =
        flow {
            val dtos = remoteDataSource.searchTracks(query, page, pageSize)
            emit(dtos.mapNotNull { it.toDomainEntity(preferencesManager.isArabic()) })
        }

    override suspend fun recordPlayEvent(trackId: String) {
        remoteDataSource.recordPlayEvent(trackId)
    }
}
