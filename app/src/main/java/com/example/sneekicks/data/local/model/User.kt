package com.example.sneekicks.data.local.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class User(
    @PrimaryKey val id: Long,
    val username: String,
    val email: String,
    val password: String,
    val profileImage: String? = null
)