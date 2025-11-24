package com.example.sneekicks.data.remote.api

import com.example.sneekicks.data.local.model.User

object UserMapper {
    fun toRemote(user: User): UserRemote = UserRemote(
        id = user.id,
        username = user.username,
        email = user.email,
        password = user.password,
        profileImage = user.profileImage
    )
    fun toRemoteForRegister(user: User): UserRemote = UserRemote(
        id = null, // No enviar id
        username = user.username,
        email = user.email,
        password = user.password,
        profileImage = user.profileImage
    )
}