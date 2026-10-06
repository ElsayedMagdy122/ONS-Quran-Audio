package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.UnsDatabase
import dev.sayed.uns.data.datasources.local.entity.SearchHistoryEntity
import dev.sayed.uns.data.utils.getCurrentTimeMillis
import dev.sayed.uns.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class SearchHistoryRepositoryImpl(
    private val database: UnsDatabase
) : SearchHistoryRepository {

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun getSearchHistory(): Flow<List<String>> {
        return flow {
            val oneDayInMs = 24 * 60 * 60 * 1000L
            val threshold = getCurrentTimeMillis() - oneDayInMs
            try {
                database.searchHistoryDao().deleteExpiredSearchQueries(threshold)
            } catch (_: Exception) {
            }
            emit(Unit)
        }.flatMapLatest {
            database.searchHistoryDao().getSearchHistory().map { list ->
                list.map { it.query }
            }
        }
    }

    override suspend fun addToSearchHistory(query: String) {
        if (query.isNotBlank()) {
            database.searchHistoryDao().upsertSearchQuery(
                SearchHistoryEntity(query = query, timestamp = getCurrentTimeMillis())
            )
        }
    }

    override suspend fun deleteSearchQuery(query: String) {
        database.searchHistoryDao().deleteSearchQuery(query)
    }

    override suspend fun clearSearchHistory() {
        database.searchHistoryDao().clearSearchHistory()
    }
}
