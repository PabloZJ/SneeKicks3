package com.example.sneekicks.data.remote.api

import com.example.sneekicks.data.local.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface UserApiService {

    @PATCH("users/{id}")
    suspend fun updateUserPartial(
        @Path("id") id: Long,
        @Body updates: Map<String, String?>
    ): Response<UserRemote>

    @POST("users/login")
    suspend fun login(@Body credentials: Map<String, String>): Response<UserRemote>

    @POST("users")
    suspend fun register(@Body user: UserRemote): Response<UserRemote>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: Long): Response<UserRemote>
}

data class UserRemote(
    val id: Long?,
    val username: String,
    val email: String,
    val password: String? = null, // <- opcional
    val profileImage: String?
){
    fun toUser(): User = User(
        id = id ?: 0L,
        username = username,
        email = email,
        password = password ?: "",
        profileImage = profileImage
    )

}


