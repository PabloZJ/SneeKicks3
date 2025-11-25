package com.example.sneekicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sneekicks.data.local.dao.CartDao
import com.example.sneekicks.data.local.model.Cart
import com.example.sneekicks.data.local.model.CartItemProduct
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CartViewModel(
    private val cartDao: CartDao
) : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItemProduct>>(emptyList())
    val cartItems: StateFlow<List<CartItemProduct>> = _cartItems

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadCartItems()
    }

    fun loadCartItems() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                cartDao.getCartWithProducts().collect { list ->
                    _cartItems.value = list
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addItem(cart: Cart) {
        viewModelScope.launch {
            try {
                val existing = cartDao.getCartItemByProductId(cart.productId)
                if (existing != null) {
                    cartDao.updateCart(existing.copy(quantity = existing.quantity + cart.quantity))
                } else {
                    cartDao.addToCart(cart)
                }
                loadCartItems()
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    fun removeItem(cartId: Long) {
        viewModelScope.launch {
            try {
                cartDao.removeFromCart(cartId)
                loadCartItems()
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            try {
                cartDao.clearCart()
                loadCartItems()
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    fun getItemByProductId(productId: Long, onResult: (CartItemProduct?) -> Unit) {
        viewModelScope.launch {
            val item = _cartItems.value.find { it.product?.id == productId }
            onResult(item)
        }
    }
}
