package dev.sayed.uns.data.repository

import dev.sayed.uns.data.mapper.toEntity
import dev.sayed.uns.data.remote.ReciterRemoteDataSource
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import dev.sayed.uns.repository.ReciterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ReciterRepositoryImpl(
    private val remoteDataSource: ReciterRemoteDataSource
) : ReciterRepository {
    override fun getTrendingReciters(page: Int, pageSize: Int): Flow<List<Reciter>> = flow {
        val dtos = remoteDataSource.fetchTrendingReciters(page, pageSize)
        emit(dtos.mapNotNull { it.toEntity() })
    }
}
