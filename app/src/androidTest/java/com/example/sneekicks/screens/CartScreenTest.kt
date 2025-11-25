package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.example.sneekicks.data.local.model.Cart
import com.example.sneekicks.data.local.model.Product
import org.junit.Rule
import org.junit.Test

data class CartItemUi(
    val cart: Cart,
    val product: Product?
)
@Composable
fun CartItemRowTest(item: CartItemUi, modifier: Modifier = Modifier) {
    Text("${item.product?.name} x${item.cart.quantity}", modifier = modifier)
}

@Composable
fun CartScreenTestable(
    cartItems: List<CartItemUi> = emptyList(),
    isUserLoggedIn: Boolean = false,
    onLoginRequired: () -> Unit = {},
    onClearCart: () -> Unit = {},
    onPay: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val total = cartItems.sumOf { (it.product?.price ?: 0.0) * it.cart.quantity }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            if (cartItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tu carrito está vacío", modifier = Modifier.testTag("cart_empty"))
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f).testTag("cart_list")) {
                    items(cartItems) { item ->
                        CartItemRowTest(
                            item = item,
                            modifier = Modifier.testTag("cart_item_${item.product?.id}")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Text(
                    text = "Total: $${total}",
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("cart_total")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { onClearCart() },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .testTag("btn_clear_cart")
                    ) { Text("Vaciar carrito") }

                    Button(
                        onClick = { onPay() },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                            .testTag("btn_pay")
                    ) { Text("Pagar") }
                }
            }
        }
    }
}

class CartScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val productoPrueba = Product(
        id = 1L,
        name = "Zapatilla Test",
        price = 50000.0,
        description = "",
        imageUrl = ""
    )

    private val cartItemPrueba = CartItemUi(
        cart = Cart(productId = 1L, quantity = 2),
        product = productoPrueba
    )

    @Test
    fun cartScreen_muestraCarritoVacio() {
        rule.setContent {
            CartScreenTestable(cartItems = emptyList())
        }

        rule.onNodeWithTag("cart_empty").assertIsDisplayed()
    }

    @Test
    fun cartScreen_muestraProductosYTotal() {
        rule.setContent {
            CartScreenTestable(cartItems = listOf(cartItemPrueba))
        }

        rule.onNodeWithTag("cart_list").assertIsDisplayed()
        rule.onNodeWithTag("cart_item_1").assertIsDisplayed()
        rule.onNodeWithTag("cart_total").assertIsDisplayed()
    }

    @Test
    fun cartScreen_botonVaciarCarritoFunciona() {
        var clicked = false
        rule.setContent {
            CartScreenTestable(
                cartItems = listOf(cartItemPrueba),
                onClearCart = { clicked = true }
            )
        }

        rule.onNodeWithTag("btn_clear_cart").performClick()
        assert(clicked)
    }

    @Test
    fun cartScreen_botonPagarFunciona() {
        var clicked = false
        rule.setContent {
            CartScreenTestable(
                cartItems = listOf(cartItemPrueba),
                isUserLoggedIn = true,
                onPay = { clicked = true }
            )
        }

        rule.onNodeWithTag("btn_pay").performClick()
        assert(clicked)
    }
}
