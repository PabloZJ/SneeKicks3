package com.example.sneekicks.repository

import com.example.sneekicks.data.local.model.User
import com.example.sneekicks.data.remote.api.UserApiService
import com.example.sneekicks.data.remote.api.UserRemote
import retrofit2.Response

class UserRepository(private val api: UserApiService) {

    // Obtener usuario por ID
    suspend fun getUserById(id: Long): Response<UserRemote> =
        api.getUserById(id)

    // Registrar nuevo usuario
    suspend fun registerUser(user: UserRemote): Response<UserRemote> =
        api.register(user)

    // Login de usuario
    suspend fun loginUser(credentials: Map<String, String>): Response<UserRemote> =
        api.login(credentials)

    // Actualizar campos específicos del usuario (ej: profileImage)
    suspend fun updateUserPartial(id: Long, fields: Map<String, String?>): Response<UserRemote> =
        api.updateUserPartial(id, fields)

}
