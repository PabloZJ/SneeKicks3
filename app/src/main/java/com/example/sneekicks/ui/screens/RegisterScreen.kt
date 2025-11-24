package com.example.sneekicks.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sneekicks.data.local.model.User
import com.example.sneekicks.data.remote.RetrofitInstance
import com.example.sneekicks.repository.AuthRepository
import com.example.sneekicks.viewmodel.RegisterFormViewModel
import com.example.sneekicks.viewmodel.RegisterFormViewModelFactory
import com.example.sneekicks.viewmodel.UserViewModel
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    userViewModel: UserViewModel,
    onRegisterSuccess: () -> Unit
) {
    val authRepository = AuthRepository(RetrofitInstance.userApi)
    val registerFormViewModel: RegisterFormViewModel = viewModel(
        factory = RegisterFormViewModelFactory(authRepository)
    )

    val formState by registerFormViewModel.formState.collectAsState()
    val error by registerFormViewModel.error.collectAsState()
    val isRegistered by registerFormViewModel.isRegistered.collectAsState()
    val isLoading by registerFormViewModel.loading.collectAsState()

    // si ya se registró, logueamos automáticamente
    if (isRegistered) {
        LaunchedEffect(Unit) {
            val newUser = User(
                id = 0L, // si lo necesitas temporal
                username = formState.username,
                email = formState.email,
                password = formState.password
            )
            userViewModel.login(newUser)
            onRegisterSuccess()
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        // Campos de username, email y password como antes
        OutlinedTextField(
            value = formState.username,
            onValueChange = { registerFormViewModel.onUsernameChange(it) },
            label = { Text("Nombre de usuario") },
            isError = formState.usernameError != null,
            modifier = Modifier.fillMaxWidth()
        )
        formState.usernameError?.let { Text(it, color = Color.Red) }

        OutlinedTextField(
            value = formState.email,
            onValueChange = { registerFormViewModel.onEmailChange(it) },
            label = { Text("Email") },
            isError = formState.emailError != null,
            modifier = Modifier.fillMaxWidth()
        )
        formState.emailError?.let { Text(it, color = Color.Red) }

        OutlinedTextField(
            value = formState.password,
            onValueChange = { registerFormViewModel.onPasswordChange(it) },
            label = { Text("Contraseña") },
            isError = formState.passwordError != null,
            modifier = Modifier.fillMaxWidth()
        )
        formState.passwordError?.let { Text(it, color = Color.Red) }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { registerFormViewModel.register() },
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
                Text("Registrarse")
            }
        }

        error?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = Color.Red)
        }
    }
}
