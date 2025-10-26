package com.example.sneekicks.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sneekicks.data.remote.dao.CartDao
import com.example.sneekicks.data.remote.model.Cart
import com.example.sneekicks.data.remote.model.CartItemProduct
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CartViewModel(private val cartDao: CartDao) : ViewModel() {
    private val _cartItems = MutableStateFlow<List<CartItemProduct>>(emptyList())
    val cartItems: StateFlow<List<CartItemProduct>> = _cartItems

    init {
        loadCart()
    }
    private fun loadCart() {
        viewModelScope.launch {
            _cartItems.value = cartDao.getCartWithProducts()
        }
    }
    fun addItem(cart: Cart) {
        viewModelScope.launch {
            val existingItem = cartDao.getCartItemByProductId(cart.productId)
            if (existingItem != null) {
                val updatedItem = existingItem.copy(quantity = existingItem.quantity + cart.quantity)
                cartDao.updateCart(updatedItem)
            } else {
                cartDao.addToCart(cart)
            }
            loadCart()
        }
    }
    fun removeItem(cartId: Int) {
        viewModelScope.launch {
            cartDao.removeFromCart(cartId)
            loadCart()
        }
    }
    fun clearCart() {
        viewModelScope.launch {
            cartDao.clearCart()
            loadCart()
        }
    }
}