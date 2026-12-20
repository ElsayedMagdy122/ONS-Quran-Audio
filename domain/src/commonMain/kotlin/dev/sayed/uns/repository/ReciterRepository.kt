package dev.sayed.uns.repository

import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya

import kotlinx.coroutines.flow.Flow

/**
 * Manages Quran reciters and narration styles (Riwayas).
 */
interface ReciterRepository {
    fun getRecommendedReciters(page: Int = 1, pageSize: Int = 20): Flow<List<Reciter>>
    fun getMujawwadReciters(page: Int = 1, pageSize: Int = 20): Flow<List<Reciter>>
    fun searchReciters(query: String, page: Int, pageSize: Int): Flow<List<Reciter>>
    fun getReciterDetails(reciterId: String): Flow<Reciter?>
}
