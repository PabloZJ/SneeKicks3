package com.example.sneekicks.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.sneekicks.data.local.model.Cart
import com.example.sneekicks.ui.components.formatPrice
import com.example.sneekicks.viewmodel.CartViewModel
import com.example.sneekicks.viewmodel.StoreViewModel
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.navigation.NavController
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: Long,
    storeViewModel: StoreViewModel,
    cartViewModel: CartViewModel,
    navController: NavController
) {
    val products by storeViewModel.products.collectAsState()
    val product = products.find { it.id == productId }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text("")},
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
        ) {
            when {
                storeViewModel.isLoading.collectAsState().value -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                product == null -> {
                    Text(
                        text = "Producto no encontrado",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    Column(modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(product.imageUrl),
                            contentDescription = product.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(product.name, style = MaterialTheme.typography.headlineMedium)
                        Text(formatPrice(product.price), style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                cartViewModel.addItem(
                                    Cart(productId = product.id ?: 0L, quantity = 1)
                                )
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "${product.name} agregado al carrito",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Agregar al carrito")
                        }
                    }
                }
            }
        }
    }
}
