package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sneekicks.data.remote.RetrofitInstance
import com.example.sneekicks.repository.AuthRepository
import com.example.sneekicks.viewmodel.LoginFormViewModel
import com.example.sneekicks.viewmodel.LoginFormViewModelFactory
import com.example.sneekicks.viewmodel.UserViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    userViewModel: UserViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val authRepository = AuthRepository(RetrofitInstance.userApi)
    val loginFormViewModel: LoginFormViewModel = viewModel(
        factory = LoginFormViewModelFactory(authRepository)
    )

    val formState by loginFormViewModel.formState.collectAsState()
    val isLoading by loginFormViewModel.loading.collectAsState()
    val loginError by loginFormViewModel.error.collectAsState()
    val currentUser by loginFormViewModel.currentUser.collectAsState()

    val scope = rememberCoroutineScope()

    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            userViewModel.login(user)
            onLoginSuccess()
        }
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
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email_field")
        )
        formState.emailError?.let { Text(it, color = Color.Red, modifier = Modifier.testTag("email_error")) }

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = formState.password,
            onValueChange = { loginFormViewModel.onPasswordChange(it) },
            label = { Text("Contraseña") },
            isError = formState.passwordError != null,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password_field")
        )
        formState.passwordError?.let { Text(it, color = Color.Red, modifier = Modifier.testTag("password_error")) }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { scope.launch { loginFormViewModel.submitLogin() } },
            enabled = formState.isValid && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier
                        .size(20.dp)
                        .testTag("login_loading"),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Entrar")
            }
        }

        loginError?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color.Red, modifier = Modifier.testTag("login_error"))
        }

        Spacer(Modifier.height(8.dp))

        TextButton(
            onClick = onNavigateToRegister,
            modifier = Modifier.testTag("navigate_register_button")
        ) {
            Text("¿No tienes cuenta? Regístrate")
        }
    }
}
