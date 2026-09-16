package dev.sayed.uns.data.repository

import dev.sayed.uns.data.remote.RecitationRemoteDataSource
import dev.sayed.uns.data.mapper.toEntity
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.repository.AlbumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AlbumRepositoryImpl(
    private val remoteDataSource: RecitationRemoteDataSource
) : AlbumRepository {

    override fun getAlbumsByReciter(reciterId: String, page: Int, pageSize: Int): Flow<List<RecitationAlbum>> = flow {
        val dtos = remoteDataSource.fetchAlbums(reciterId, page, pageSize)
        emit(dtos.mapNotNull { it.toEntity() })
    }

    override fun getAllAlbums(page: Int, pageSize: Int): Flow<List<RecitationAlbum>> = flow {
        val dtos = remoteDataSource.fetchAllAlbums(page, pageSize)
        emit(dtos.mapNotNull { it.toEntity() })
    }

    override fun getAlbumById(id: String): Flow<RecitationAlbum?> = flow {
        emit(null) // TODO: Implement filtering by ID if needed via remote select
    }
}
