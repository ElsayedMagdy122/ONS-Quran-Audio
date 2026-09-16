package dev.sayed.uns.repository

import dev.sayed.uns.entity.Reciter
import dev.sayed.uns.entity.Riwaya
import kotlinx.coroutines.flow.Flow

/**
 * Manages Quran reciters and narration styles (Riwayas).
 */
interface ReciterRepository {
    fun getReciters(page: Int = 1, pageSize: Int = 20): Flow<List<Reciter>>
    fun getReciterById(id: String): Flow<Reciter?>
    fun getRiwayas(page: Int = 1, pageSize: Int = 20): Flow<List<Riwaya>>
}
