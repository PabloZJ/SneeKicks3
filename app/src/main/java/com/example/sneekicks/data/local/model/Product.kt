package com.example.sneekicks.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: Long,
    val name: String,
    val price: Double,
    val description: String?,
    val imageUrl: String?
)