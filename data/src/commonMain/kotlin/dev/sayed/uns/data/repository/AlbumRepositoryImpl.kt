package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.dao.CatalogCacheDao
import dev.sayed.uns.data.mapper.toAlbumCacheEntity
import dev.sayed.uns.data.mapper.toRecitationAlbum
import dev.sayed.uns.data.datasources.remote.RecitationRemoteDataSource
import dev.sayed.uns.data.utils.offlineFirstCall
import dev.sayed.uns.entity.RecitationAlbum
import dev.sayed.uns.repository.AlbumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AlbumRepositoryImpl(
    private val remoteDataSource: RecitationRemoteDataSource,
    private val catalogCacheDao: CatalogCacheDao,
    private val preferencesManager: PreferencesManager
) : AlbumRepository {
    override fun getRecommendedAlbums(page: Int, pageSize: Int): Flow<List<RecitationAlbum>> =
        flow {
            val isArabic = preferencesManager.isArabic()
            val isSubscribed = preferencesManager.isSubscribedFlow.value
            val albums = offlineFirstCall(
                fetchRemote = { remoteDataSource.fetchRecommendedAlbums(pageSize) },
                saveCache = { catalogCacheDao.upsertAlbums(it.map { dto -> dto.toAlbumCacheEntity(isArabic) }) },
                fetchCache = { catalogCacheDao.getCachedAlbums().map { it.toRecitationAlbum() } },
                mapRemote = { dtos -> dtos.mapNotNull { it.toRecitationAlbum(isArabic) } },
                isCacheEnabled = isSubscribed
            )
            emit(albums)
        }

    override fun getAlbumsByType(type: String, limit: Int): Flow<List<RecitationAlbum>> = flow {
        val isArabic = preferencesManager.isArabic()
        val isSubscribed = preferencesManager.isSubscribedFlow.value
        val albums = offlineFirstCall(
            fetchRemote = { remoteDataSource.fetchAlbumsByType(type, limit) },
            saveCache = { catalogCacheDao.upsertAlbums(it.map { dto -> dto.toAlbumCacheEntity(isArabic) }) },
            fetchCache = { catalogCacheDao.getCachedAlbumsByType(type).map { it.toRecitationAlbum() } },
            mapRemote = { dtos -> dtos.mapNotNull { it.toRecitationAlbum(isArabic) } },
            isCacheEnabled = isSubscribed
        )
        emit(albums)
    }

    override fun getMurattalAlbums(limit: Int): Flow<List<RecitationAlbum>> =
        getAlbumsByType("مرتل", limit)

    override fun getMujawwadAlbums(limit: Int): Flow<List<RecitationAlbum>> =
        getAlbumsByType("مجود", limit)

    override fun searchAlbums(query: String, page: Int, pageSize: Int): Flow<List<RecitationAlbum>> = flow {
        val isArabic = preferencesManager.isArabic()
        val isSubscribed = preferencesManager.isSubscribedFlow.value
        val albums = offlineFirstCall(
            fetchRemote = { remoteDataSource.searchAlbums(query, page, pageSize) },
            saveCache = { catalogCacheDao.upsertAlbums(it.map { dto -> dto.toAlbumCacheEntity(isArabic) }) },
            fetchCache = { catalogCacheDao.searchCachedAlbums(query).map { it.toRecitationAlbum() } },
            mapRemote = { dtos -> dtos.mapNotNull { it.toRecitationAlbum(isArabic) } },
            isCacheEnabled = isSubscribed
        )
        emit(albums)
    }

    override fun getAlbumsByReciter(reciterId: String, page: Int, pageSize: Int): Flow<List<RecitationAlbum>> = flow {
        val isArabic = preferencesManager.isArabic()
        val isSubscribed = preferencesManager.isSubscribedFlow.value
        val albums = offlineFirstCall(
            fetchRemote = { remoteDataSource.fetchAlbumsByReciter(reciterId, page, pageSize) },
            saveCache = { catalogCacheDao.upsertAlbums(it.map { dto -> dto.toAlbumCacheEntity(isArabic) }) },
            fetchCache = { catalogCacheDao.getCachedAlbumsByReciter(reciterId).map { it.toRecitationAlbum() } },
            mapRemote = { dtos -> dtos.mapNotNull { it.toRecitationAlbum(isArabic) } },
            isCacheEnabled = isSubscribed
        )
        emit(albums)
    }

    override fun getAlbumDetails(albumId: String): Flow<RecitationAlbum?> = flow {
        val isArabic = preferencesManager.isArabic()
        val isSubscribed = preferencesManager.isSubscribedFlow.value
        val album = offlineFirstCall(
            fetchRemote = { remoteDataSource.fetchAlbumById(albumId) },
            saveCache = { dto -> dto?.let { catalogCacheDao.upsertAlbums(listOf(it.toAlbumCacheEntity(isArabic))) } },
            fetchCache = { catalogCacheDao.getCachedAlbums().find { it.id == albumId }?.toRecitationAlbum() },
            mapRemote = { dto -> dto?.toRecitationAlbum(isArabic) },
            isCacheEnabled = isSubscribed
        )
        emit(album)
    }
}
