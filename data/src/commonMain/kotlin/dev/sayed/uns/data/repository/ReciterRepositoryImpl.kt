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
    override fun getReciters(page: Int, pageSize: Int): Flow<List<Reciter>> = flow {
        val dtos = remoteDataSource.fetchReciters(page, pageSize)
        emit(dtos.mapNotNull { it.toEntity() })
    }

    override fun getReciterById(id: String): Flow<Reciter?> = flow {
        val dtos = remoteDataSource.fetchReciters(1, 100) // Fallback for ID search
        emit(dtos.find { it.id == id }.toEntity())
    }

    override fun getRiwayas(page: Int, pageSize: Int): Flow<List<Riwaya>> = flow {
        val dtos = remoteDataSource.fetchRiwayas(page, pageSize)
        emit(dtos.mapNotNull { it.toEntity() })
    }
}
