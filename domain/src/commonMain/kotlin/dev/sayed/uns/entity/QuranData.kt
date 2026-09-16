package dev.sayed.uns.entity

data class Surah(
    val id: Int,
    val verses: List<Verse>
)

data class Verse(
    val aya_no: Int,
    val text: String
)
