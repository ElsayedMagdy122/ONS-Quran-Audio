package dev.sayed.uns.data.repository

import dev.sayed.uns.data.datasources.remote.UserRemoteDataSource
import dev.sayed.uns.data.mapper.toDomain
import dev.sayed.uns.data.utils.toAppException
import dev.sayed.uns.entity.User
import dev.sayed.uns.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UserRepositoryImpl(
    private val remoteDataSource: UserRemoteDataSource
) : UserRepository {

    override val currentUserFlow: Flow<User?> = flow {
        emit(getCurrentUser())
    }

    override suspend fun getCurrentUser(): User? {
        return remoteDataSource.getCurrentUser()?.toDomain()
    }

    override suspend fun signUp(
        name: String,
        email: String,
        password: String,
        profilePictureUrl: String?
    ): Result<User> {
        return try {
            val userDto = remoteDataSource.signUp(name, email, password, profilePictureUrl)
            Result.success(userDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val userDto = remoteDataSource.signIn(email, password)
            Result.success(userDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }

    override suspend fun signOut() {
        remoteDataSource.signOut()
    }

    override suspend fun updateProfile(name: String, profilePictureUrl: String?): Result<User> {
        return try {
            val userDto = remoteDataSource.updateProfile(name, profilePictureUrl)
            Result.success(userDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e.toAppException())
        }
    }
}
