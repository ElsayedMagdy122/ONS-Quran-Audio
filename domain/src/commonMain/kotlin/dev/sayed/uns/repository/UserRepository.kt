package dev.sayed.uns.repository

import dev.sayed.uns.entity.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    val currentUserFlow: Flow<User?>

    suspend fun getCurrentUser(): User?
    suspend fun signUp(
        name: String,
        email: String,
        password: String,
        profilePictureUrl: String?,
        profileImageBytes: ByteArray? = null
    ): Result<User>
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signOut()
    suspend fun updateProfile(name: String, profilePictureUrl: String?): Result<User>
    suspend fun updateUserSubscription(userId: String, isSubscribed: Boolean, expiryMs: Long? = null): Result<Unit>
    suspend fun setUserBanned(userId: String, isBanned: Boolean): Result<Unit>
    suspend fun logPlayEvent(trackId: String, listenedSeconds: Int): Result<Unit>
    suspend fun fetchUserLeaderboard(limit: Int = 20): Result<List<dev.sayed.uns.entity.UserLeaderboardItem>>
}
