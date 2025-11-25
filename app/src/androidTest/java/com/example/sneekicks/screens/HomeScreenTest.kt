package com.example.sneekicks.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.sneekicks.ui.screens.HomeScreen
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_muestraHeroSectionYTextBienvenida() {
        composeTestRule.setContent {
            HomeScreen()
        }

        composeTestRule.onNodeWithTag("hero_section").assertIsDisplayed()
        composeTestRule.onNodeWithText("¡Bienvenido a Sneekicks!").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "Explora nuestra tienda y encuentra tus zapatillas favoritas."
        ).assertIsDisplayed()
    }
}