package dev.sayed.uns.data.mapper

import dev.sayed.uns.data.datasources.remote.dto.quran_text.SurahDto
import dev.sayed.uns.data.datasources.remote.dto.quran_text.VerseDto
import dev.sayed.uns.entity.Surah
import dev.sayed.uns.entity.Verse

fun SurahDto.toEntity(): Surah {
    return Surah(
        id = id,
        verses = verses.map { it.toEntity() }
    )
}

fun VerseDto.toEntity(): Verse {
    return Verse(
        aya_no = aya_no,
        text = text
    )
}
