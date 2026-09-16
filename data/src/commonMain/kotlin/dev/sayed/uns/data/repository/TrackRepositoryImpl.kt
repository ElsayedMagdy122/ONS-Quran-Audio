package dev.sayed.uns.data.repository

import dev.sayed.uns.data.remote.RecitationRemoteDataSource
import dev.sayed.uns.data.mapper.toEntity
import dev.sayed.uns.entity.SurahTrack
import dev.sayed.uns.entity.VerseTiming
import dev.sayed.uns.repository.TrackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class TrackRepositoryImpl(
    private val remoteDataSource: RecitationRemoteDataSource
) : TrackRepository {

    override fun getTracksByAlbum(albumId: String, page: Int, pageSize: Int): Flow<List<SurahTrack>> = flow {
        val dtos = remoteDataSource.fetchTracks(albumId, page, pageSize)
        emit(dtos.mapNotNull { it.toEntity() })
    }

    override fun getAllTracks(page: Int, pageSize: Int): Flow<List<SurahTrack>> = flow {
        val dtos = remoteDataSource.fetchAllTracks(page, pageSize)
        emit(dtos.mapNotNull { it.toEntity() })
    }

    override fun getTrackById(id: String): Flow<SurahTrack?> = flow {
        emit(null) // TODO: Implement if needed
    }

    override fun getVerseTimings(surahId: Int, reciterName: String): Flow<List<VerseTiming>> = flow {
        emit(remoteDataSource.getVerseTimings(surahId, reciterName))
    }
}
