package com.example.sneekicks.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.*
import com.example.sneekicks.data.local.model.Product
import org.junit.Rule
import org.junit.Test

@Composable
fun TestAnimatedProductGrid(
    products: List<Product>,
    onAddToCart: (Product) -> Unit
) {
    Column {
        products.forEach { product ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_${product.id}")
            ) {
                // Imagen simulada
                Text(product.name, modifier = Modifier.testTag("product_name_${product.id}"))
                Text("$${product.price}", modifier = Modifier.testTag("product_price_${product.id}"))

                Button(
                    onClick = { onAddToCart(product) },
                    modifier = Modifier.fillMaxWidth().testTag("add_to_cart_button_${product.id}")
                ) {
                    Text("Agregar")
                }
            }
        }
    }
}
class AnimatedProductGridTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val products = listOf(
        Product(id = 1L, name = "Zapatilla A", price = 50000.0, description = "",imageUrl = null),
        Product(id = 2L, name = "Zapatilla B", price = 75000.0, description = "", imageUrl = null)
    )

    @Test
    fun animatedProductGrid_muestraProductosYBotones() {
        val addedProducts = mutableListOf<Product>()

        composeTestRule.setContent {
            TestAnimatedProductGrid(products) { addedProducts.add(it) }
        }

        products.forEach { product ->
            composeTestRule.onNodeWithTag("product_name_${product.id}")
                .assertIsDisplayed()
                .assertTextEquals(product.name)
            composeTestRule.onNodeWithTag("product_price_${product.id}")
                .assertIsDisplayed()
                .assertTextEquals("$${product.price}")
            composeTestRule.onNodeWithTag("add_to_cart_button_${product.id}")
                .assertIsDisplayed()
                .performClick()
        }

        assert(addedProducts.size == products.size)
        assert(addedProducts.containsAll(products))
    }
}
