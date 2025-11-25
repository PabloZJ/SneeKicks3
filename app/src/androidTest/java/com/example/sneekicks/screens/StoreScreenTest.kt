package com.example.sneekicks.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.sneekicks.data.local.model.Product
import org.junit.Rule
import org.junit.Test

@Composable
fun StoreScreenTestable(
    products: List<Product> = emptyList(),
    onAddToCart: (Product) -> Unit = {}
) {
    Column {
        products.forEach { product ->
            BasicText(
                text = product.name ?: "",
                modifier = Modifier.testTag("product_${product.id}")
            )
            BasicText(
                text = "Agregar al carrito",
                modifier = Modifier.testTag("btn_add_${product.id}").clickable { onAddToCart(product) }
            )
        }
    }
}

class StoreScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val productosPrueba = listOf(
        Product(id = 1L, name = "Zapatilla A", price = 50000.0, description = "", imageUrl = ""),
        Product(id = 2L, name = "Zapatilla B", price = 60000.0, description = "", imageUrl = "")
    )

    @Test
    fun storeScreen_muestraProductos() {
        composeTestRule.setContent {
            StoreScreenTestable(products = productosPrueba)
        }

        composeTestRule.onNodeWithTag("product_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("product_2").assertIsDisplayed()
    }

    @Test
    fun storeScreen_botonAgregarLlamaAddItem() {
        var clickedProduct: Product? = null

        composeTestRule.setContent {
            StoreScreenTestable(products = productosPrueba) {
                clickedProduct = it
            }
        }

        composeTestRule.onNodeWithTag("btn_add_1").performClick()
        assert(clickedProduct?.id == 1L)

        composeTestRule.onNodeWithTag("btn_add_2").performClick()
        assert(clickedProduct?.id == 2L)
    }
}
