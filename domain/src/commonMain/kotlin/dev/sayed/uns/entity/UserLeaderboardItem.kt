package dev.sayed.uns.entity

data class UserLeaderboardItem(
    val userId: String,
    val name: String,
    val profilePictureUrl: String?,
    val totalListenMinutes: Int,
    val totalPlayCount: Long,
    val rank: Int
)
