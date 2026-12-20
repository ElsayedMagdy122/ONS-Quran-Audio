package dev.sayed.uns.repository

import dev.sayed.uns.entity.Surah

interface QuranRepository {
    suspend fun getSurahById(id: Int): Surah?
}
