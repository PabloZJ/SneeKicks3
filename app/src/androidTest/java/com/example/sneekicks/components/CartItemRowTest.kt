package com.example.sneekicks.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
import com.example.sneekicks.data.local.model.Cart
import com.example.sneekicks.data.local.model.Product
import com.example.sneekicks.data.local.model.CartItemProduct
import org.junit.Rule
import org.junit.Test

@Composable
fun TestCartItemRow(
    item: CartItemProduct,
    onRemove: (Long) -> Unit
) {
    Card(
        modifier = Modifier.size(width = 400.dp, height = 100.dp)
    ) {
        Row {
            Box(modifier = Modifier.size(80.dp).testTag("image_placeholder"))

            Column {
                Text(item.product?.name ?: "Sin nombre", modifier = Modifier.testTag("product_name"))
                Text("Cantidad: ${item.cart.quantity}", modifier = Modifier.testTag("product_quantity"))
                Text(
                    "Subtotal: ${item.cart.quantity * (item.product?.price ?: 0.0)}",
                    modifier = Modifier.testTag("product_subtotal")
                )
            }

            IconButton(
                onClick = { onRemove(item.cart.id) },
                modifier = Modifier.testTag("remove_button")
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
            }
        }
    }
}

class CartItemRowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleItem = CartItemProduct(
        cart = Cart(id = 1L, productId = 1L, quantity = 2),
        product = Product(id = 1L, name = "Zapatillas Test", price = 50000.0, description = "",imageUrl = null)
    )

    @Test
    fun cartItemRow_muestraDatosYBoton() {
        var removedId: Long? = null

        composeTestRule.setContent {
            TestCartItemRow(sampleItem) { removedId = it }
        }

        composeTestRule.onNodeWithTag("product_name").assertIsDisplayed().assertTextEquals("Zapatillas Test")
        composeTestRule.onNodeWithTag("product_quantity").assertIsDisplayed().assertTextEquals("Cantidad: 2")
        composeTestRule.onNodeWithTag("product_subtotal").assertIsDisplayed().assertTextEquals("Subtotal: 100000.0")
        composeTestRule.onNodeWithTag("remove_button").assertIsDisplayed().performClick()

        assert(removedId == 1L)
    }
}
