package com.example.sneekicks.data.remote.api

import com.example.sneekicks.data.local.model.Product
import retrofit2.Response
import retrofit2.http.GET

interface ProductApiService {

    // Solo obtenemos la lista completa de productos desde la API
    @GET("products")
    suspend fun getProducts(): Response<List<ProductRemote>>
}

// Clase interna para mapear JSON de la API
data class ProductRemote(
    val id: Long?,
    val name: String,
    val description: String?,
    val price: Double,
    val imageUrl: String?
) {
    // Función para convertir al modelo local Room
    fun toProduct(): Product = Product(
        id = id ?: 0L,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl
    )
}
