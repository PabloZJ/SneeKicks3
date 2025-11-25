package com.example.sneekicks.repository

import com.example.sneekicks.data.local.dao.ProductDao
import com.example.sneekicks.data.local.model.Product
import com.example.sneekicks.data.remote.api.ProductApiService

class ProductRepository(
    private val api: ProductApiService,
    private val productDao: ProductDao
) {

    suspend fun fetchAndCacheProducts(): List<Product> {
        val response = api.getProducts()
        val products = response.body()?.map { it.toProduct() } ?: emptyList()
        println("Productos convertidos: $products")

        if (products.isNotEmpty()) {
            productDao.insertProducts(products)
            println("Productos guardados en DB")
        }

        return products
    }
    suspend fun getLocalProducts(): List<Product> =
        productDao.getAllProducts()

    suspend fun getProductById(id: Long): Product? =
        productDao.getAllProducts().find { it.id == id }
}
