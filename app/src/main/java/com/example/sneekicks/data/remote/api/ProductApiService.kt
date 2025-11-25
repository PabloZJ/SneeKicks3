package com.example.sneekicks.data.remote.api

import com.example.sneekicks.data.local.model.Product
import retrofit2.Response
import retrofit2.http.GET

interface ProductApiService {
    @GET("products")
    suspend fun getProducts(): Response<List<ProductRemote>>
}
data class ProductRemote(
    val id: Long?,
    val name: String,
    val description: String?,
    val price: Double,
    val imageUrl: String?
) {
    fun toProduct(): Product = Product(
        id = id ?: 0L,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl
    )
}
