package com.example.sneekicks.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.example.sneekicks.data.local.model.Cart
import com.example.sneekicks.data.local.model.CartItemProduct
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {

    // Relación cart + producto desde la DB (emite cuando cambie la tabla cart_items)
    @Transaction
    @Query("SELECT * FROM cart_items")
    fun getCartWithProducts(): Flow<List<CartItemProduct>>

    // Inserta y devuelve id insertado
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToCart(cartItem: Cart): Long

    @Update
    suspend fun updateCart(cartItem: Cart)

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun getCartItemByProductId(productId: Long): Cart?

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun removeFromCart(id: Long)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Si prefieres mapear por tu cuenta
    @Query("SELECT * FROM cart_items")
    fun getAllCartItems(): Flow<List<Cart>>
}
