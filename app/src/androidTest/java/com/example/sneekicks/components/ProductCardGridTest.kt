package com.example.sneekicks.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
import com.example.sneekicks.data.local.model.Product
import org.junit.Rule
import org.junit.Test

@Composable
fun TestProductCardGrid(
    product: Product,
    onAddToCart: (Product) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card")
    ) {
        Box(modifier = Modifier.size(120.dp).testTag("product_image"))

        Text(product.name, modifier = Modifier.testTag("product_name"))
        Text("$${product.price}", modifier = Modifier.testTag("product_price"))

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { onAddToCart(product) },
            modifier = Modifier.fillMaxWidth().testTag("add_to_cart_button")
        ) {
            Text("Agregar")
        }
    }
}

class ProductCardGridTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleProduct = Product(
        id = 1L,
        name = "Zapatillas Test",
        price = 75000.0,
        description = "",
        imageUrl = null
    )

    @Test
    fun productCardGrid_muestraDatosYBoton() {
        var addedProduct: Product? = null

        composeTestRule.setContent {
            TestProductCardGrid(sampleProduct) { addedProduct = it }
        }

        composeTestRule.onNodeWithTag("product_name").assertIsDisplayed().assertTextEquals("Zapatillas Test")
        composeTestRule.onNodeWithTag("product_price").assertIsDisplayed().assertTextEquals("$75000.0")
        composeTestRule.onNodeWithTag("product_image").assertIsDisplayed()
        composeTestRule.onNodeWithTag("add_to_cart_button").assertIsDisplayed().performClick()

        assert(addedProduct == sampleProduct)
    }
}
