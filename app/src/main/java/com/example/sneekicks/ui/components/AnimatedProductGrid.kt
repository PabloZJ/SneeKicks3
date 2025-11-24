package com.example.sneekicks.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sneekicks.data.local.model.Product

@Composable
fun AnimatedProductGrid(
    modifier: Modifier = Modifier,
    products: List<Product>, // antes era ProductDto
    onAddToCart: (Product) -> Unit, // antes ProductDto
    navController: NavController,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(8.dp),
        modifier = modifier
    ) {
        items(products) { product ->
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = tween(durationMillis = 600)
                ) + fadeIn(animationSpec = tween(800))
            ) {
                ProductCardGrid(
                    product = product, // ahora Product
                    onAddToCart = onAddToCart,
                    navController = navController
                )
            }
        }
    }
}
