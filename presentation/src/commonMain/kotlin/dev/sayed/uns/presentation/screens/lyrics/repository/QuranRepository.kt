package dev.sayed.uns.presentation.screens.lyrics.repository

import dev.sayed.uns.entity.Surah
import dev.sayed.uns.entity.Verse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi
import uns.presentation.generated.resources.Res

@Serializable
internal data class LyricsSurahDto(
    val id: Int,
    val verses: List<LyricsVerseDto>
)

@Serializable
internal data class LyricsVerseDto(
    val aya_no: Int,
    val text: String
)

interface QuranRepository {
    suspend fun getSurahById(id: Int): Surah?
}

class QuranRepositoryImpl : QuranRepository {
    private val json = Json { ignoreUnknownKeys = true }
    private var allSurahs: List<Surah>? = null

    @OptIn(ExperimentalResourceApi::class)
    override suspend fun getSurahById(id: Int): Surah? {
        if (allSurahs == null) {
            loadQuran()
        }
        return allSurahs?.find { it.id == id }
    }

    @OptIn(ExperimentalResourceApi::class)
    private suspend fun loadQuran() {
        try {
            val bytes = withContext(Dispatchers.IO) {
                Res.readBytes("files/quran_structured.json")
            }
            val content = bytes.decodeToString()
            val dtos = withContext(Dispatchers.Default) {
                json.decodeFromString<List<LyricsSurahDto>>(content)
            }
            allSurahs = dtos.map { dto ->
                Surah(
                    id = dto.id,
                    verses = dto.verses.map { v -> Verse(aya_no = v.aya_no, text = v.text) }
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
