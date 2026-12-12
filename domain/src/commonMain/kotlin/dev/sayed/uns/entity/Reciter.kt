package dev.sayed.uns.entity

data class Reciter(
    val id: String,
    val name: String,
    val photoUrl: String,
    val bio: String?,
    val country: String?,
    val createdAt: Long = 0L
)
