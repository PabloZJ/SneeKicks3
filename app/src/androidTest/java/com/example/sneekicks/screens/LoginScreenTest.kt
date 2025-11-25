package com.example.sneekicks.screens

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.sneekicks.ui.screens.LoginScreen
import com.example.sneekicks.viewmodel.UserViewModel
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockUserViewModel = mockk<UserViewModel>(relaxed = true)

    @Test
    fun loginScreen_muestraCamposYBotones() {
        composeTestRule.setContent {
            LoginScreen(
                userViewModel = mockUserViewModel,
                onLoginSuccess = {},
                onNavigateToRegister = {}
            )
        }

        composeTestRule.onNodeWithTag("email_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("password_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_button").assertExists() // Solo existe
        composeTestRule.onNodeWithTag("navigate_register_button").assertIsDisplayed()
    }

    @Test
    fun botonRegistroSePuedeClickear() {
        var clicked = false

        composeTestRule.setContent {
            LoginScreen(
                userViewModel = mockUserViewModel,
                onLoginSuccess = {},
                onNavigateToRegister = { clicked = true }
            )
        }

        composeTestRule.onNodeWithTag("navigate_register_button").performClick()
        assert(clicked)
    }

    @Test
    fun sePuedeEscribirEnCampos() {
        composeTestRule.setContent {
            LoginScreen(
                userViewModel = mockUserViewModel,
                onLoginSuccess = {},
                onNavigateToRegister = {}
            )
        }

        composeTestRule.onNodeWithTag("email_field")
            .performTextInput("test@example.com")
        composeTestRule.onNodeWithTag("email_field")
            .assert(hasText("test@example.com"))

        composeTestRule.onNodeWithTag("password_field")
            .performTextInput("123456")
        composeTestRule.onNodeWithTag("password_field")
            .assert(hasText("123456"))
    }

    @Test
    fun botonLoginExiste() {
        composeTestRule.setContent {
            LoginScreen(
                userViewModel = mockUserViewModel,
                onLoginSuccess = {},
                onNavigateToRegister = {}
            )
        }

        composeTestRule.onNodeWithTag("login_button").assertExists()
    }
}