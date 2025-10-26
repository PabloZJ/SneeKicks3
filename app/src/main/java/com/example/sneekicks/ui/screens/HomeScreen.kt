package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sneekicks.ui.components.HeroSection

@Composable
fun HomeScreen() {
    Box(modifier = Modifier.fillMaxSize()) {
        HeroSection()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 280.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "¡Bienvenido a Sneekicks!",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Explora nuestra tienda y encuentra tus zapatillas favoritas.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}