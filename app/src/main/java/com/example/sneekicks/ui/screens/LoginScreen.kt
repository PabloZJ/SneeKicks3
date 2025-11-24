package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

    // Si ya hay usuario logueado en LoginFormViewModel, notificar a UserViewModel y navegar
    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            // Guardamos usuario en UserViewModel para persistencia local y prefs
            userViewModel.login(user) // <-- usar la versión que acepta User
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
            modifier = Modifier.fillMaxWidth()
        )
        formState.emailError?.let { Text(it, color = Color.Red) }

        Spacer(Modifier.height(8.dp))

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
            onClick = { scope.launch { loginFormViewModel.submitLogin() } },
            enabled = formState.isValid && !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Entrar")
            }
        }

        loginError?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color.Red)
        }

        Spacer(Modifier.height(8.dp))

        TextButton(onClick = onNavigateToRegister) {
            Text("¿No tienes cuenta? Regístrate")
        }
    }
}
