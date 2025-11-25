package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

data class RegisterFormUi(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isValid: Boolean = false,
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null
)

@Composable
fun RegisterScreenTestable(
    formState: RegisterFormUi = RegisterFormUi(),
    loading: Boolean = false,
    error: String? = null,
    onUsernameChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onRegister: () -> Unit = {}
) {
    Column {
        if (loading) {
            Text("Cargando...", modifier = Modifier.testTag("loading"))
        }

        error?.let {
            Text(it, modifier = Modifier.testTag("error"))
        }

        OutlinedTextField(
            value = formState.username,
            onValueChange = onUsernameChange,
            label = { Text("Nombre de usuario") },
            modifier = Modifier.fillMaxWidth().testTag("username_field")
        )
        OutlinedTextField(
            value = formState.email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth().testTag("email_field")
        )
        OutlinedTextField(
            value = formState.password,
            onValueChange = onPasswordChange,
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth().testTag("password_field")
        )

        Button(
            onClick = onRegister,
            enabled = formState.isValid && !loading,
            modifier = Modifier.fillMaxWidth().testTag("register_button")
        ) {
            Text("Registrarse")
        }
    }
}

class RegisterScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun registerScreen_muestraCamposYBoton() {
        composeTestRule.setContent {
            RegisterScreenTestable()
        }

        composeTestRule.onNodeWithTag("username_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("email_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("password_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("register_button").assertExists()
    }

    @Test
    fun botonRegistroSePuedeClickear() {
        var clicked = false

        composeTestRule.setContent {
            RegisterScreenTestable(
                formState = RegisterFormUi(isValid = true),
                onRegister = { clicked = true }
            )
        }

        composeTestRule.onNodeWithTag("register_button").performClick()
        assert(clicked)
    }

    @Test
    fun sePuedeEscribirEnCampos() {
        var username = ""
        var email = ""
        var password = ""

        composeTestRule.setContent {
            RegisterScreenTestable(
                onUsernameChange = { username = it },
                onEmailChange = { email = it },
                onPasswordChange = { password = it }
            )
        }
        composeTestRule.onNodeWithTag("username_field")
            .performTextInput("TestUser")
        assert(username == "TestUser")
        composeTestRule.onNodeWithTag("email_field")
            .performTextInput("test@example.com")
        assert(email == "test@example.com")
        composeTestRule.onNodeWithTag("password_field")
            .performTextInput("123456")
        assert(password == "123456")
    }

    @Test
    fun botonRegistroExiste() {
        composeTestRule.setContent {
            RegisterScreenTestable()
        }

        composeTestRule.onNodeWithTag("register_button").assertExists()
    }
}
