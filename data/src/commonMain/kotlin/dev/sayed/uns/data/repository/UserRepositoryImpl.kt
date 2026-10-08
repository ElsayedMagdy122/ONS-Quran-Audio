package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.local.PreferencesManager
import dev.sayed.uns.data.datasources.remote.UserRemoteDataSource
import dev.sayed.uns.data.mapper.toDomain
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
        val remoteUser = remoteDataSource.getCurrentUser()?.toDomain()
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
            val userDto = remoteDataSource.signUp(name, email, password, profilePictureUrl)
            val user = userDto.toDomain()
            preferencesManager.saveCachedUser(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val userDto = remoteDataSource.signIn(email, password)
            val user = userDto.toDomain()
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
            val userDto = remoteDataSource.updateProfile(name, profilePictureUrl)
            val user = userDto.toDomain()
            preferencesManager.saveCachedUser(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }
}
