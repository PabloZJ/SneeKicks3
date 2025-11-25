package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.sneekicks.data.local.model.Product
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreenTestable(
    product: Product?,
    isLoading: Boolean,
    onAddToCart: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Producto") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when {
                isLoading -> CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("loading")
                )
                product == null -> Text(
                    text = "Producto no encontrado",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("not_found")
                )
                else -> Column(modifier = Modifier.fillMaxSize()) {
                    Text(product.name, modifier = Modifier.testTag("product_name"))
                    Text(product.price.toString(), modifier = Modifier.testTag("product_price"))
                    Button(
                        onClick = onAddToCart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_to_cart")
                    ) {
                        Text("Agregar al carrito")
                    }
                }
            }
        }
    }
}

class ProductDetailScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val productoPrueba = Product(
        id = 1L,
        name = "Zapatilla Test",
        price = 49990.0,
        description = "",
        imageUrl = ""
    )

    @Test
    fun productDetailScreen_muestraLoading() {
        rule.setContent {
            ProductDetailScreenTestable(
                product = null,
                isLoading = true
            )
        }

        rule.onNodeWithTag("loading").assertIsDisplayed()
    }

    @Test
    fun productDetailScreen_muestraProducto() {
        rule.setContent {
            ProductDetailScreenTestable(
                product = productoPrueba,
                isLoading = false
            )
        }

        rule.onNodeWithTag("product_name").assertIsDisplayed()
        rule.onNodeWithTag("product_price").assertIsDisplayed()
        rule.onNodeWithTag("add_to_cart").assertIsDisplayed()
    }

    @Test
    fun productDetailScreen_muestraNotFound() {
        rule.setContent {
            ProductDetailScreenTestable(
                product = null,
                isLoading = false
            )
        }

        rule.onNodeWithTag("not_found").assertIsDisplayed()
    }
}
