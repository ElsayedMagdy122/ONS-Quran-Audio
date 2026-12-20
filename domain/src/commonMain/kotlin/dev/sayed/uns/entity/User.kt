package dev.sayed.uns.entity

/**
 * Represents a user account in the system.
 */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val profilePictureUrl: String?,
    val createdAt: Long = 0L,
    val isSubscribed: Boolean = false,
    val subscriptionExpiry: Long? = null,
    val isBanned: Boolean = false
)
