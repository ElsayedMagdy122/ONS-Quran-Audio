package dev.sayed.uns.data.repository

import dev.sayed.uns.data.local.PreferencesManager
import dev.sayed.uns.data.mapper.toEntity
import dev.sayed.uns.data.remote.RecitationRemoteDataSource
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.repository.AlbumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AlbumRepositoryImpl(
    private val remoteDataSource: RecitationRemoteDataSource,
    private val preferencesManager: PreferencesManager
) : AlbumRepository {
    override fun getRecommendedAlbums(page: Int, pageSize: Int): Flow<List<RecitationAlbum>> =
        flow {
            val dtos = remoteDataSource.fetchRecommendedAlbums(pageSize)
            emit(dtos.mapNotNull { it.toEntity(preferencesManager.isArabic()) })
        }

    override fun getAlbumsByType(type: String, limit: Int): Flow<List<RecitationAlbum>> = flow {
        val dtos = remoteDataSource.fetchAlbumsByType(type, limit)
        emit(dtos.mapNotNull { it.toEntity(preferencesManager.isArabic()) })
    }

    override fun getMurattalAlbums(limit: Int): Flow<List<RecitationAlbum>> =
        getAlbumsByType("مرتل", limit)

    override fun getMujawwadAlbums(limit: Int): Flow<List<RecitationAlbum>> =
        getAlbumsByType("مجود", limit)

    override fun searchAlbums(query: String, page: Int, pageSize: Int): Flow<List<RecitationAlbum>> = flow {
        val dtos = remoteDataSource.searchAlbums(query, page, pageSize)
        emit(dtos.mapNotNull { it.toEntity(preferencesManager.isArabic()) })
    }

    override fun getAlbumsByReciter(reciterId: String, page: Int, pageSize: Int): Flow<List<RecitationAlbum>> = flow {
        val dtos = remoteDataSource.fetchAlbumsByReciter(reciterId, page, pageSize)
        emit(dtos.mapNotNull { it.toEntity(preferencesManager.isArabic()) })
    }

    override fun getAlbumDetails(albumId: String): Flow<RecitationAlbum?> = flow {
        val dto = remoteDataSource.fetchAlbumById(albumId)
        emit(dto?.toEntity(preferencesManager.isArabic()))
    }
}
