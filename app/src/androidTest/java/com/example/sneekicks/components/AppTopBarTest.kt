package com.example.sneekicks.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class AppTopBarTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appTopBar_muestraTituloCorrecto() {
        composeTestRule.setContent {
            AppTopBar()
        }
        composeTestRule.onNodeWithText("SNEEKICKS").assertIsDisplayed()
    }
}
