package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test

data class UserUi(
    val username: String,
    val email: String
)

@Composable
fun ProfileScreenTestable(
    isLoggedIn: Boolean = false,
    user: UserUi? = null,
    loading: Boolean = false,
    error: String? = null,
    onLogin: () -> Unit = {},
    onRegister: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    if (loading) {
        Text("Cargando...", modifier = Modifier.testTag("loading"))
        return
    }

    error?.let {
        Text(it, modifier = Modifier.testTag("error"))
    }

    if (isLoggedIn && user != null) {
        Text("Hola, ${user.username}!", modifier = Modifier.testTag("greeting"))
        Text("Email: ${user.email}", modifier = Modifier.testTag("email"))
        Button(onClick = onLogout, modifier = Modifier.testTag("btn_logout").fillMaxWidth()) {
            Text("Cerrar sesión")
        }
    } else {
        Text("No has iniciado sesión", modifier = Modifier.testTag("not_logged_in"))
        Button(modifier = Modifier.testTag("btn_login").fillMaxWidth(), onClick = onLogin) {
            Text("Iniciar sesión")
        }
        Button(modifier = Modifier.testTag("btn_register").fillMaxWidth(), onClick = onRegister) {
            Text("Registrarse")
        }
    }
}

class ProfileScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val userTest = UserUi(username = "TestUser", email = "test@user.com")

    @Test
    fun profileScreen_muestraLoading() {
        rule.setContent {
            ProfileScreenTestable(loading = true)
        }

        rule.onNodeWithTag("loading").assertIsDisplayed()
    }

    @Test
    fun profileScreen_muestraError() {
        val mensajeError = "Error al cargar datos"
        rule.setContent {
            ProfileScreenTestable(error = mensajeError)
        }

        rule.onNodeWithTag("error")
            .assertIsDisplayed()
            .assertTextContains(mensajeError)
    }

    @Test
    fun profileScreen_muestraUsuarioLogueado() {
        var logoutClicked = false

        rule.setContent {
            ProfileScreenTestable(
                isLoggedIn = true,
                user = userTest,
                onLogout = { logoutClicked = true }
            )
        }

        rule.onNodeWithTag("greeting")
            .assertIsDisplayed()
            .assertTextEquals("Hola, TestUser!")

        rule.onNodeWithTag("email")
            .assertIsDisplayed()
            .assertTextEquals("Email: test@user.com")

        rule.onNodeWithTag("btn_logout")
            .assertIsDisplayed()
            .performClick()
        assert(logoutClicked)
    }



    @Test
    fun profileScreen_muestraOpcionesNoLogueado() {
        rule.setContent {
            ProfileScreenTestable(isLoggedIn = false)
        }

        rule.onNodeWithTag("not_logged_in").assertIsDisplayed()
        rule.onNodeWithTag("btn_login").assertIsDisplayed().performClick()
        rule.onNodeWithTag("btn_register").assertIsDisplayed().performClick()
    }
}
