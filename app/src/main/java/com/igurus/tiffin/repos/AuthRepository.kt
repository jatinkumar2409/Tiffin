package com.igurus.tiffin.repos

import android.database.sqlite.SQLiteConstraintException
import com.igurus.tiffin.core.room.entities.User
import com.igurus.tiffin.core.room.daos.UserDao
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Authentication contract backed by local Room user storage.
 */
interface AuthRepository {
    suspend fun createUser(name: String, username: String, password: String): Result<User>
    suspend fun signIn(username: String, password: String): Result<User>
    suspend fun isUsernameTaken(username: String): Boolean
}

/**
 * Local [AuthRepository] implementation enforcing unique usernames via [UserDao]
 * and encapsulating outcomes in [Result].
 */
class LocalAuthRepository(
    private val userDao: UserDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AuthRepository {

    override suspend fun createUser(
        name: String,
        username: String,
        password: String
    ): Result<User> = withContext(ioDispatcher) {
        val trimmedName = name.trim()
        val normalizedUsername = normalizeUsername(username)

        if (trimmedName.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Please enter your name."))
        }
        if (normalizedUsername.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Please enter a username."))
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return@withContext Result.failure(
                IllegalArgumentException("Password must be at least $MIN_PASSWORD_LENGTH characters.")
            )
        }

        try {
            if (userDao.isUsernameTaken(normalizedUsername)) {
                return@withContext Result.failure(
                    IllegalStateException("Username \"$normalizedUsername\" is already taken.")
                )
            }

            val newUser = User(
                name = trimmedName,
                username = normalizedUsername,
                password = password
            )
            val generatedUid = userDao.insertUser(newUser)
            Result.success(newUser.copy(uid = generatedUid))
        } catch (e: CancellationException) {
            throw e
        } catch (_: SQLiteConstraintException) {
            Result.failure(
                IllegalStateException("Username \"$normalizedUsername\" is already taken.")
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signIn(
        username: String,
        password: String
    ): Result<User> = withContext(ioDispatcher) {
        val normalizedUsername = normalizeUsername(username)

        if (normalizedUsername.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Please enter your username."))
        }
        if (password.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Please enter your password."))
        }

        try {
            val user = userDao.getUserByCredentials(
                username = normalizedUsername,
                password = password
            )
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(IllegalArgumentException("Invalid username or password."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun isUsernameTaken(username: String): Boolean = withContext(ioDispatcher) {
        val normalizedUsername = normalizeUsername(username)
        if (normalizedUsername.isEmpty()) return@withContext false
        userDao.isUsernameTaken(normalizedUsername)
    }

    private fun normalizeUsername(username: String): String = username.trim().lowercase()

    private companion object {
        const val MIN_PASSWORD_LENGTH = 4
    }
}
