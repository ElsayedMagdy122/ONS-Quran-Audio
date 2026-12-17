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
    override fun getRecommendedReciters(page: Int, pageSize: Int): Flow<List<Reciter>> = flow {
        println("UNS_DEBUG: ReciterRepositoryImpl - getRecommendedReciters called")
        val isArabic = preferencesManager.isArabic()
        val isSubscribed = preferencesManager.isSubscribedFlow.value
        val reciters = offlineFirstCall(
            fetchRemote = { 
                println("UNS_DEBUG: ReciterRepositoryImpl - fetching remote recommended reciters...")
                remoteDataSource.fetchMujawwadReciters(page, pageSize).also {
                    println("UNS_DEBUG: ReciterRepositoryImpl - remote recommended reciters fetched: ${it.size}")
                }
            },
            saveCache = { dtos ->
                println("UNS_DEBUG: ReciterRepositoryImpl - saving recommended reciters to cache: ${dtos.size}")
                catalogCacheDao.upsertReciters(dtos.map { dto -> dto.toReciterCacheEntity(isArabic) })
            },
            fetchCache = { 
                println("UNS_DEBUG: ReciterRepositoryImpl - fetching recommended reciters from cache...")
                catalogCacheDao.getCachedReciters().map { it.toReciter() }.also {
                    println("UNS_DEBUG: ReciterRepositoryImpl - cached reciters count: ${it.size}")
                }
            },
            mapRemote = { dtos -> dtos.mapNotNull { it.toReciter(isArabic) } },
            isCacheEnabled = isSubscribed
        )
        println("UNS_DEBUG: ReciterRepositoryImpl - emitting recommended reciters count: ${reciters.size}")
        emit(reciters.shuffled())
    }

    override fun getMujawwadReciters(page: Int, pageSize: Int): Flow<List<Reciter>> = flow {
        val isArabic = preferencesManager.isArabic()
        val isSubscribed = preferencesManager.isSubscribedFlow.value
        val reciters = offlineFirstCall(
            fetchRemote = { remoteDataSource.fetchMujawwadReciters(page, pageSize) },
            saveCache = { dtos -> catalogCacheDao.upsertReciters(dtos.map { dto -> dto.toReciterCacheEntity(isArabic) }) },
            fetchCache = { catalogCacheDao.getCachedReciters().map { it.toReciter() } },
            mapRemote = { dtos -> dtos.mapNotNull { it.toReciter(isArabic) } },
            isCacheEnabled = isSubscribed
        )
        emit(reciters)
    }

    override fun searchReciters(query: String, page: Int, pageSize: Int): Flow<List<Reciter>> =
        flow {
            val isArabic = preferencesManager.isArabic()
            val isSubscribed = preferencesManager.isSubscribedFlow.value
            val reciters = offlineFirstCall(
                fetchRemote = { remoteDataSource.searchReciters(query, page, pageSize) },
                saveCache = { catalogCacheDao.upsertReciters(it.map { dto -> dto.toReciterCacheEntity(isArabic) }) },
                fetchCache = { catalogCacheDao.searchCachedReciters(query).map { it.toReciter() } },
                mapRemote = { dtos -> dtos.mapNotNull { it.toReciter(isArabic) } },
                isCacheEnabled = isSubscribed
            )
            emit(reciters)
        }

    override fun getReciterDetails(reciterId: String): Flow<Reciter?> = flow {
        val isArabic = preferencesManager.isArabic()
        val isSubscribed = preferencesManager.isSubscribedFlow.value
        val reciter = offlineFirstCall(
            fetchRemote = { remoteDataSource.fetchReciterById(reciterId) },
            saveCache = { dto -> dto?.let { catalogCacheDao.upsertReciters(listOf(it.toReciterCacheEntity(isArabic))) } },
            fetchCache = { catalogCacheDao.getCachedReciters().find { it.id == reciterId }?.toReciter() },
            mapRemote = { dto -> dto?.toReciter(isArabic) },
            isCacheEnabled = isSubscribed
        )
        emit(reciter)
    }
}
