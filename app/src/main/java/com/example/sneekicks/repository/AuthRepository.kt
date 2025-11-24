package com.example.sneekicks.repository

import com.example.sneekicks.data.local.dao.UserDao
import com.example.sneekicks.data.local.model.User
import com.example.sneekicks.data.remote.api.UserMapper
import com.example.sneekicks.data.remote.api.UserApiService
import retrofit2.HttpException
import java.io.IOException

class AuthRepository(private val api: UserApiService) {

    // Registrar usuario
    suspend fun register(user: User): Result<User> {
        return try {
            val response = api.register(UserMapper.toRemoteForRegister(user))
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it.toUser()) }
                    ?: Result.failure(Exception("Response body is null"))
            } else {
                Result.failure(Exception("HTTP ${response.code()} ${response.message()}"))
            }
        } catch (e: HttpException) {
            Result.failure(Exception("HTTP ${e.code()} ${e.message()}"))
        } catch (e: IOException) {
            Result.failure(Exception("Error de red: ${e.localizedMessage}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Login
// Login
    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val credentials = mapOf(
                "email" to email.trim(),
                "password" to password.trim()
            )
            println("=== LOGIN REQUEST ===")
            println(credentials)
            val response = api.login(credentials)
            println("=== LOGIN RESPONSE ===")
            println("Code: ${response.code()}")
            println("Body: ${response.body()}")
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it.toUser()) }
                    ?: Result.failure(Exception("Response body is null"))
            } else {
                Result.failure(Exception("HTTP ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }




    // Actualizar imagen de perfil
    suspend fun updateUserProfileImage(userId: Long, imageUrl: String): Result<User> {
        return try {
            val updates = mapOf("profileImage" to imageUrl)
            val response = api.updateUserPartial(userId, updates) // Map<String, String?>
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it.toUser()) }
                    ?: Result.failure(Exception("Response body is null"))
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Error desconocido"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // Obtener usuario por id
    suspend fun getUserById(userId: Long): Result<User> {
        return try {
            val response = api.getUserById(userId)
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it.toUser()) }
                    ?: Result.failure(Exception("Response body is null"))
            } else {
                Result.failure(Exception("HTTP ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
