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
        val cachedUser = preferencesManager.getCachedUser()
        if (cachedUser != null) {
            return cachedUser
        }
        val remoteUser = remoteDataSource.getCurrentUser()
        if (remoteUser != null) {
            preferencesManager.saveCachedUser(remoteUser)
        }
        return remoteUser
    }

    override suspend fun signUp(
        name: String,
        email: String,
        password: String,
        profilePictureUrl: String?
    ): Result<User> {
        return try {
            val user = remoteDataSource.signUp(name, email, password, profilePictureUrl)
            preferencesManager.saveCachedUser(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val user = remoteDataSource.signIn(email, password)
            preferencesManager.saveCachedUser(user)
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
        }
    }

    override suspend fun updateProfile(name: String, profilePictureUrl: String?): Result<User> {
        return try {
            val user = remoteDataSource.updateProfile(name, profilePictureUrl)
            preferencesManager.saveCachedUser(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }
}
