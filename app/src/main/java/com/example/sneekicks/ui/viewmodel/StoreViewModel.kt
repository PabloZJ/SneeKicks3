package com.example.sneekicks.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sneekicks.data.FakeData
import com.example.sneekicks.data.remote.dao.ProductDao
import com.example.sneekicks.data.remote.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StoreViewModel(private val productDao: ProductDao) : ViewModel() {
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products
    init {
        viewModelScope.launch {
            val list = productDao.getAllProducts()
            if (list.isEmpty()) {
                productDao.insertProducts(FakeData)
                _products.value = FakeData
            } else {
                _products.value = list
            }
        }
    }
}