package com.example.sneekicks.data.remote.model

import androidx.room.Embedded
import androidx.room.Relation

data class CartItemProduct(
    @Embedded val cart: Cart,
    @Relation(
        parentColumn = "productId",
        entityColumn = "id"
    )
    val product: Product
)
