package com.example.sneekicks.data.remote.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.example.sneekicks.data.remote.model.Cart
import com.example.sneekicks.data.remote.model.CartItemProduct
@Dao
interface CartDao {
    @Transaction
    @Query("SELECT * FROM cart_items")
    suspend fun getCartWithProducts(): List<CartItemProduct>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToCart(cartItem: Cart)

    @Update
    suspend fun updateCart(cartItem: Cart)

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun getCartItemByProductId(productId: Int): Cart?

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun removeFromCart(id: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}