package dev.sayed.uns.repository

import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    fun getSearchHistory(): Flow<List<String>>
    suspend fun addToSearchHistory(query: String)
    suspend fun deleteSearchQuery(query: String)
    suspend fun clearSearchHistory()
}
