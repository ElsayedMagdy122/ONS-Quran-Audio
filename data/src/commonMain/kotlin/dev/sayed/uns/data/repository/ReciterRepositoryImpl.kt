package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.dao.CatalogCacheDao
import dev.sayed.uns.data.mapper.toReciterCacheEntity
import dev.sayed.uns.data.mapper.toReciter
import dev.sayed.uns.data.datasources.remote.ReciterRemoteDataSource
import dev.sayed.uns.data.utils.offlineFirstCall
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.repository.ReciterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ReciterRepositoryImpl(
    private val remoteDataSource: ReciterRemoteDataSource,
    private val catalogCacheDao: CatalogCacheDao,
    private val preferencesManager: PreferencesManager
) : ReciterRepository {
    override fun getTrendingReciters(page: Int, pageSize: Int): Flow<List<Reciter>> = flow {
        val isArabic = preferencesManager.isArabic()
        val reciters = offlineFirstCall(
            fetchRemote = { remoteDataSource.fetchTrendingReciters(page, pageSize) },
            saveCache = { catalogCacheDao.upsertReciters(it.map { dto -> dto.toReciterCacheEntity(isArabic) }) },
            fetchCache = { catalogCacheDao.getCachedReciters().map { it.toReciter() } },
            mapRemote = { dtos -> dtos.mapNotNull { it.toReciter(isArabic) } }
        )
        emit(reciters)
    }

    override fun searchReciters(query: String, page: Int, pageSize: Int): Flow<List<Reciter>> =
        flow {
            val isArabic = preferencesManager.isArabic()
            val reciters = offlineFirstCall(
                fetchRemote = { remoteDataSource.searchReciters(query, page, pageSize) },
                saveCache = { catalogCacheDao.upsertReciters(it.map { dto -> dto.toReciterCacheEntity(isArabic) }) },
                fetchCache = { catalogCacheDao.getCachedReciters().filter { it.name.contains(query, ignoreCase = true) }.map { it.toReciter() } },
                mapRemote = { dtos -> dtos.mapNotNull { it.toReciter(isArabic) } }
            )
            emit(reciters)
        }

    override fun getReciterDetails(reciterId: String): Flow<Reciter?> = flow {
        val isArabic = preferencesManager.isArabic()
        val reciter = offlineFirstCall(
            fetchRemote = { remoteDataSource.fetchReciterById(reciterId) },
            saveCache = { dto -> dto?.let { catalogCacheDao.upsertReciters(listOf(it.toReciterCacheEntity(isArabic))) } },
            fetchCache = { catalogCacheDao.getCachedReciters().find { it.id == reciterId }?.toReciter() },
            mapRemote = { dto -> dto?.toReciter(isArabic) }
        )
        emit(reciter)
    }

    override suspend fun recordReciterView(reciterId: String) {
        remoteDataSource.recordReciterView(reciterId)
    }
}
