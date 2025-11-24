package com.example.sneekicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sneekicks.data.local.model.Product
import com.example.sneekicks.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StoreViewModel(private val repository: ProductRepository) : ViewModel() {

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        // Primero carga desde la DB local
        loadLocalProducts()
        // Luego intenta actualizar desde la API
        refreshProductsFromApi()
    }

    private fun loadLocalProducts() {
        viewModelScope.launch {
            try {
                _products.value = repository.getLocalProducts()
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    private fun refreshProductsFromApi() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val productsFromApi = repository.fetchAndCacheProducts()
                println("Productos desde API: $productsFromApi") // <--- log aquí
                if (productsFromApi.isNotEmpty()) {
                    _products.value = productsFromApi
                    println("Productos en StateFlow: ${_products.value}") // <--- log aquí
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage
                println("Error API: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun getProductById(id: Long, onResult: (Product?) -> Unit) {
        viewModelScope.launch {
            val product = _products.value.find { it.id == id }
            onResult(product)
        }
    }
}
