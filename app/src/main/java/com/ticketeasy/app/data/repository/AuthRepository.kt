package com.ticketeasy.app.data.repository

import android.content.Context
import com.ticketeasy.app.data.local.PreferenceManager
import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import com.ticketeasy.app.data.model.User
import com.ticketeasy.app.util.PasswordUtils
import com.ticketeasy.app.util.Validator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Repository for authentication and user profile management. */
class AuthRepository(context: Context) {
    private val dbHelper = TicketEasyDatabaseHelper(context)
    private val preferenceManager = PreferenceManager(context)

    suspend fun register(
        fullName: String,
        age: Int,
        email: String,
        mobileNumber: String,
        password: String
    ): Result<User> = withContext(Dispatchers.IO) {
        try {
            val normalizedEmail = Validator.normalizeEmail(email)
            if (dbHelper.findUserByEmail(normalizedEmail) != null) {
                return@withContext Result.failure(Exception("Email already exists."))
            }

            val salt = PasswordUtils.generateSalt()
            val hash = PasswordUtils.hashPassword(password, salt)
            
            val userId = dbHelper.insertUser(
                fullName = fullName,
                age = age,
                email = normalizedEmail,
                mobileNumber = mobileNumber,
                passwordHash = hash,
                passwordSalt = salt
            )

            if (userId != -1L) {
                val user = dbHelper.findUserById(userId)
                if (user != null) {
                    preferenceManager.saveSession(userId)
                    Result.success(user)
                } else {
                    Result.failure(Exception("Failed to retrieve user after registration."))
                }
            } else {
                Result.failure(Exception("Registration failed."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val normalizedEmail = Validator.normalizeEmail(email)
            val authInfo = dbHelper.getUserAuthInfo(normalizedEmail)
            
            if (authInfo != null) {
                val (hash, salt) = authInfo
                if (PasswordUtils.verifyPassword(password, salt, hash)) {
                    val user = dbHelper.findUserByEmail(normalizedEmail)
                    if (user != null) {
                        preferenceManager.saveSession(user.id)
                        return@withContext Result.success(user)
                    }
                }
            }
            Result.failure(Exception("Invalid email or password."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getActiveUser(): User? = withContext(Dispatchers.IO) {
        if (!preferenceManager.isLoggedIn) return@withContext null
        
        val userId = preferenceManager.currentUserId
        if (userId != -1L) {
            val user = dbHelper.findUserById(userId)
            if (user == null) {
                logout()
            }
            user
        } else {
            logout()
            null
        }
    }

    fun isLoggedIn(): Boolean {
        return preferenceManager.isLoggedIn
    }

    fun isDarkMode(): Boolean {
        return preferenceManager.isDarkMode
    }

    fun setDarkMode(enabled: Boolean) {
        preferenceManager.isDarkMode = enabled // Persists dark mode.
    }

    suspend fun updateProfile(
        id: Long,
        fullName: String,
        age: Int,
        email: String,
        mobileNumber: String
    ): Result<User> = withContext(Dispatchers.IO) {
        try {
            val normalizedEmail = Validator.normalizeEmail(email)
            val existingUser = dbHelper.findUserByEmail(normalizedEmail)
            if (existingUser != null && existingUser.id != id) {
                return@withContext Result.failure(Exception("Email already taken by another account."))
            }

            val success = dbHelper.updateUser(id, fullName, age, normalizedEmail, mobileNumber)
            if (success) {
                val updatedUser = dbHelper.findUserById(id)
                if (updatedUser != null) {
                    Result.success(updatedUser)
                } else {
                    Result.failure(Exception("Failed to retrieve updated profile."))
                }
            } else {
                Result.failure(Exception("Profile update failed."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        preferenceManager.clearSession() // Clears saved session.
    }
}
