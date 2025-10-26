package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.example.sneekicks.ui.viewmodel.UserViewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sneekicks.ui.viewmodel.LoginFormViewModel
import com.example.sneekicks.ui.viewmodel.LoginFormViewModelFactory
@Composable
fun LoginScreen(
    userViewModel: UserViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val loginFormViewModel: LoginFormViewModel = viewModel(
        factory = LoginFormViewModelFactory(userViewModel)
    )

    val formState by loginFormViewModel.formState.collectAsState()
    val isLoggedIn by userViewModel.isLoggedIn.collectAsState()
    val loginError by userViewModel.error.collectAsState()

    if (isLoggedIn) {
        onLoginSuccess()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Iniciar Sesión", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = formState.email,
            onValueChange = { loginFormViewModel.onEmailChange(it) },
            label = { Text("Email") },
            isError = formState.emailError != null,
            modifier = Modifier.fillMaxWidth()
        )
        formState.emailError?.let { Text(it, color = Color.Red) }

        OutlinedTextField(
            value = formState.password,
            onValueChange = { loginFormViewModel.onPasswordChange(it) },
            label = { Text("Contraseña") },
            isError = formState.passwordError != null,
            modifier = Modifier.fillMaxWidth()
        )
        formState.passwordError?.let { Text(it, color = Color.Red) }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { loginFormViewModel.submitLogin() },
            enabled = formState.isValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Entrar")
        }

        loginError?.let {
            Spacer(Modifier.height(8.dp))
            Text("Email o contraseña incorrectos", color = Color.Red)
        }

        Spacer(Modifier.height(8.dp))

        TextButton(onClick = onNavigateToRegister) {
            Text("¿No tienes cuenta? Regístrate")
        }
    }
}