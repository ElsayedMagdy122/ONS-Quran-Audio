package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.remote.UserRemoteDataSource
import dev.sayed.uns.data.utils.toAppException
import dev.sayed.uns.entity.User
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UserRepositoryImpl(
    private val remoteDataSource: UserRemoteDataSource,
    private val preferencesManager: PreferencesManager
) : UserRepository {

    override val currentUserFlow: Flow<User?> = flow {
        emit(getCurrentUser())
    }

    override suspend fun getCurrentUser(): User? {
        val remoteUser = try {
            remoteDataSource.getCurrentUser()
        } catch (_: Exception) {
            null
        }

        if (remoteUser != null) {
            preferencesManager.saveCachedUser(remoteUser)
            preferencesManager.setSubscribed(remoteUser.isSubscribed)
            return remoteUser
        }

        val cachedUser = preferencesManager.getCachedUser()
        if (cachedUser != null) {
            preferencesManager.setSubscribed(cachedUser.isSubscribed)
        }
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
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val user = remoteDataSource.signIn(email, password)
            preferencesManager.saveCachedUser(user)
            preferencesManager.setSubscribed(user.isSubscribed)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun signOut() {
        try {
            remoteDataSource.signOut()
        } finally {
            preferencesManager.clearCachedUser()
            preferencesManager.setSubscribed(false)
        }
    }

    override suspend fun updateProfile(name: String, profilePictureUrl: String?): Result<User> {
        return try {
            val user = remoteDataSource.updateProfile(name, profilePictureUrl)
            preferencesManager.saveCachedUser(user)
            preferencesManager.setSubscribed(user.isSubscribed)
            Result.success(user)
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
}
