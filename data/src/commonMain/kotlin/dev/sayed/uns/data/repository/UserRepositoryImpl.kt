package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.local.UnsDatabase
import dev.sayed.uns.data.datasources.remote.UserRemoteDataSource
import dev.sayed.uns.data.mapper.AVATARS_BUCKET
import dev.sayed.uns.data.utils.formatStorageUrl
import dev.sayed.uns.data.utils.toAppException
import dev.sayed.uns.entity.User
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserRepositoryImpl(
    private val remoteDataSource: UserRemoteDataSource,
    private val preferencesManager: PreferencesManager,
    private val database: UnsDatabase
) : UserRepository {

    private val _currentUserFlow = MutableStateFlow<User?>(null)
    override val currentUserFlow: Flow<User?> = _currentUserFlow.asStateFlow()

    override suspend fun getCurrentUser(): User? {
        val remoteUser = try {
            remoteDataSource.getCurrentUser()
        } catch (_: Exception) {
            null
        }

        if (remoteUser != null) {
            preferencesManager.saveCachedUser(remoteUser)
            preferencesManager.setSubscribed(remoteUser.isSubscribed)
            _currentUserFlow.value = remoteUser
            return remoteUser
        }

        val cachedUser = preferencesManager.getCachedUser()
        _currentUserFlow.value = cachedUser
        return cachedUser
    }

    override suspend fun signUp(
        name: String,
        email: String,
        password: String,
        profilePictureUrl: String?,
        profileImageBytes: ByteArray?
    ): Result<User> {
        return try {
            val user = remoteDataSource.signUp(name, email, password, profilePictureUrl, profileImageBytes)
            preferencesManager.saveCachedUser(user)
            preferencesManager.setSubscribed(user.isSubscribed)
            _currentUserFlow.value = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun verifySignUpOtp(email: String, otp: String): Result<User> {
        return try {
            val user = remoteDataSource.verifySignUpOtp(email, otp)
            preferencesManager.saveCachedUser(user)
            preferencesManager.setSubscribed(user.isSubscribed)
            _currentUserFlow.value = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun resendSignUpOtp(email: String): Result<Unit> {
        return try {
            remoteDataSource.resendSignUpOtp(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val user = remoteDataSource.signIn(email, password)
            preferencesManager.saveCachedUser(user)
            preferencesManager.setSubscribed(user.isSubscribed)
            _currentUserFlow.value = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun signOut() {
        try {
            remoteDataSource.signOut()
        } finally {
            clearUserData()
        }
    }

    override suspend fun deleteAccount(): Result<Unit> {
        return try {
            remoteDataSource.deleteAccount()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        } finally {
            clearUserData()
        }
    }

    private suspend fun clearUserData() {
        try {
            database.favoriteTrackDao().clearFavorites()
            database.historyDao().clearHistory()
            database.customPlaylistDao().clearPlaylists()
            database.searchHistoryDao().clearSearchHistory()
            database.notificationDao().clearAll()
        } catch (e: Exception) {
            println("UNS_DEBUG: clearUserData exception: ${e.message}")
        }
        preferencesManager.clearCachedUser()
        preferencesManager.setSubscribed(false)
        _currentUserFlow.value = null
    }

    override suspend fun updateProfile(
        name: String,
        profileImageBytes: ByteArray?,
        removeProfileImage: Boolean
    ): Result<User> {
        return try {
            val user = remoteDataSource.updateProfile(
                name = name,
                profileImageBytes = profileImageBytes,
                removeProfileImage = removeProfileImage
            )
            preferencesManager.saveCachedUser(user)
            preferencesManager.setSubscribed(user.isSubscribed)
            _currentUserFlow.value = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun sendPasswordResetOtp(email: String): Result<Unit> {
        return try {
            remoteDataSource.sendPasswordResetOtp(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun verifyPasswordResetOtp(email: String, otp: String): Result<Unit> {
        return try {
            remoteDataSource.verifyPasswordResetOtp(email, otp)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun updatePassword(newPassword: String): Result<Unit> {
        return try {
            remoteDataSource.updatePassword(newPassword)
            getCurrentUser()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return try {
            remoteDataSource.changePassword(currentPassword, newPassword)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun updateUserSubscription(
        userId: String,
        isSubscribed: Boolean,
        expiryMs: Long?
    ): Result<Unit> {
        return try {
            remoteDataSource.updateSubscriptionStatus(userId, isSubscribed, expiryMs)
            preferencesManager.setSubscribed(isSubscribed)
            _currentUserFlow.value?.let { current ->
                if (current.id == userId) {
                    val updated = current.copy(isSubscribed = isSubscribed, subscriptionExpiry = expiryMs ?: current.subscriptionExpiry)
                    preferencesManager.saveCachedUser(updated)
                    _currentUserFlow.value = updated
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun setUserBanned(userId: String, isBanned: Boolean): Result<Unit> {
        return try {
            remoteDataSource.setUserBanned(userId, isBanned)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun logPlayEvent(trackId: String, listenedSeconds: Int): Result<Unit> {
        return try {
            remoteDataSource.logPlayEvent(trackId, listenedSeconds)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun fetchUserLeaderboard(limit: Int): Result<List<dev.sayed.uns.entity.UserLeaderboardItem>> {
        return try {
            val dtos = remoteDataSource.fetchUserLeaderboard(limit)
            val items = dtos.mapIndexed { index, dto ->
                dev.sayed.uns.entity.UserLeaderboardItem(
                    userId = dto.userId,
                    name = dto.userName.ifBlank { "مستمع" },
                    profilePictureUrl = formatStorageUrl(dto.profilePictureUrl, AVATARS_BUCKET).ifBlank { null },
                    totalListenMinutes = (dto.totalListenSeconds / 60).toInt(),
                    totalPlayCount = dto.totalPlayCount,
                    rank = index + 1
                )
            }
            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }
}
