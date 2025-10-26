package com.example.sneekicks.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.sneekicks.data.remote.model.Cart
import com.example.sneekicks.ui.components.formatPrice
import com.example.sneekicks.ui.viewmodel.CartViewModel
import com.example.sneekicks.ui.viewmodel.StoreViewModel
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(
    productId: Int,
    storeViewModel: StoreViewModel,
    cartViewModel: CartViewModel
) {
    val product = storeViewModel.products.collectAsState().value.find { it.id == productId }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    product?.let {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Image(
                    painter = painterResource(it.imageRes),
                    contentDescription = it.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(it.name, style = MaterialTheme.typography.headlineMedium)
                Text(formatPrice(it.price), style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = {
                    cartViewModel.addItem(Cart(productId = it.id, quantity = 1))
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "${it.name} agregado al carrito",
                            duration = SnackbarDuration.Short
                        )
                    }
                }) {
                    Text("Agregar al carrito")
                }
            }
        }
    }
}