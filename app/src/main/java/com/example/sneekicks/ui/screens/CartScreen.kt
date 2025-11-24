package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sneekicks.ui.components.CartItemRow
import com.example.sneekicks.ui.components.formatPrice
import com.example.sneekicks.data.local.model.CartItemProduct
import com.example.sneekicks.viewmodel.CartViewModel
import kotlinx.coroutines.launch

@Composable
fun CartScreen(
    cartViewModel: CartViewModel,
    isUserLoggedIn: Boolean,
    onLoginRequired: () -> Unit = {}
) {
    val cartItems by cartViewModel.cartItems.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val total = cartItems.sumOf { (it.product?.price ?: 0.0) * it.cart.quantity }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (cartItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tu carrito está vacío", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(cartItems) { item ->
                        CartItemRow(
                            item = item,
                            onRemove = { cartViewModel.removeItem(it) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Total: ${formatPrice(total)}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.End)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            cartViewModel.clearCart()
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Carrito vaciado",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Text("Vaciar carrito")
                    }

                    Button(
                        onClick = {
                            if (isUserLoggedIn) {
                                cartViewModel.clearCart()
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "Compra realizada con éxito",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "Debes iniciar sesión para pagar",
                                        duration = SnackbarDuration.Short
                                    )
                                }
                                onLoginRequired()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                    ) {
                        Text("Pagar")
                    }
                }
            }
        }
    }
}