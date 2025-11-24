package com.example.sneekicks.repository

import com.example.sneekicks.data.local.dao.ProductDao
import com.example.sneekicks.data.local.model.Product
import com.example.sneekicks.data.remote.api.ProductApiService

class ProductRepository(
    private val api: ProductApiService,
    private val productDao: ProductDao
) {

    // Traer productos desde la API y guardarlos localmente
    suspend fun fetchAndCacheProducts(): List<Product> {
        val response = api.getProducts()
        val products = response.body()?.map { it.toProduct() } ?: emptyList()
        println("Productos convertidos: $products") // <--- log aquí

        if (products.isNotEmpty()) {
            productDao.insertProducts(products)
            println("Productos guardados en DB")
        }

        return products
    }
    // Obtener productos desde la DB local
    suspend fun getLocalProducts(): List<Product> =
        productDao.getAllProducts()

    // Obtener producto por ID desde DB local
    suspend fun getProductById(id: Long): Product? =
        productDao.getAllProducts().find { it.id == id }
}
