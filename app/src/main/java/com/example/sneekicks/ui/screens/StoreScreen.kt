package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.sneekicks.data.local.model.Cart
import com.example.sneekicks.ui.components.AnimatedProductGrid
import com.example.sneekicks.viewmodel.CartViewModel
import com.example.sneekicks.viewmodel.StoreViewModel
import kotlinx.coroutines.launch

@Composable
fun StoreScreen(
    storeViewModel: StoreViewModel,
    cartViewModel: CartViewModel,
    navController: NavHostController
) {
    val products by storeViewModel.products.collectAsState()
    println("Productos en UI: $products")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        AnimatedProductGrid(
            products = products, // aquí pasas la lista al grid
            onAddToCart = { selectedProduct ->
                cartViewModel.addItem(
                    Cart(
                        productId = selectedProduct.id ?: 0L,
                        quantity = 1
                    )
                )
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "${selectedProduct.name} agregado al carrito",
                        duration = SnackbarDuration.Short
                    )
                }
            },
            navController = navController,
            modifier = Modifier.padding(padding)
        )
    }
}
