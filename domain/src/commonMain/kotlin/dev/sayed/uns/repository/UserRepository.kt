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
    suspend fun verifySignUpOtp(email: String, otp: String): Result<User>
    suspend fun resendSignUpOtp(email: String): Result<Unit>
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signOut()
    suspend fun deleteAccount(): Result<Unit>
    suspend fun updateProfile(
        name: String,
        profileImageBytes: ByteArray? = null,
        removeProfileImage: Boolean = false
    ): Result<User>
    suspend fun sendPasswordResetOtp(email: String): Result<Unit>
    suspend fun verifyPasswordResetOtp(email: String, otp: String): Result<Unit>
    suspend fun updatePassword(newPassword: String): Result<Unit>
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit>
    suspend fun updateUserSubscription(userId: String, isSubscribed: Boolean, expiryMs: Long? = null): Result<Unit>
    suspend fun setUserBanned(userId: String, isBanned: Boolean): Result<Unit>
    suspend fun logPlayEvent(trackId: String, listenedSeconds: Int): Result<Unit>
    suspend fun fetchUserLeaderboard(limit: Int = 20): Result<List<dev.sayed.uns.entity.UserLeaderboardItem>>
}
