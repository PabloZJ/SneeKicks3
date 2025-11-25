package com.example.sneekicks.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test

class HeroSectionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun heroSection_muestraBoxYTexto() {
        composeTestRule.setContent {
            HeroSection()
        }
        composeTestRule.onNodeWithTag("hero_section").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hero_text").assertIsDisplayed()
    }
}
