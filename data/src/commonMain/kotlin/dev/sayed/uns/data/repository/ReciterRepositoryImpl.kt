package dev.sayed.uns.data.repository


import dev.sayed.uns.data.remote.ReciterRemoteDataSource
import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.repository.ReciterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import dev.sayed.uns.data.mapper.toEntity as toDomainEntity

class ReciterRepositoryImpl(
    private val remoteDataSource: ReciterRemoteDataSource
) : ReciterRepository {
    override fun getTrendingReciters(page: Int, pageSize: Int): Flow<List<Reciter>> = flow {
        val dtos = remoteDataSource.fetchTrendingReciters(page, pageSize)
        emit(dtos.mapNotNull { it.toDomainEntity() })
    }


    override fun searchReciters(query: String, page: Int, pageSize: Int): Flow<List<Reciter>> =
        flow {
            val dtos = remoteDataSource.searchReciters(query, page, pageSize)
            emit(dtos.mapNotNull { it.toDomainEntity() })
        }

    override fun getReciterDetails(reciterId: String): Flow<Reciter?> = flow {
        val dto = remoteDataSource.fetchReciterById(reciterId)
        emit(dto?.toDomainEntity())
    }
}
