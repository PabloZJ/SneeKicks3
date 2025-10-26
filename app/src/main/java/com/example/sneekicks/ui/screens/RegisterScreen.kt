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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import com.example.sneekicks.ui.viewmodel.UserViewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sneekicks.data.remote.AppDatabase
import com.example.sneekicks.ui.viewmodel.RegisterFormViewModel
import com.example.sneekicks.ui.viewmodel.RegisterFormViewModelFactory

@Composable
fun RegisterScreen(
    userViewModel: UserViewModel,
    onRegisterSuccess: () -> Unit,
    registerFormViewModel: RegisterFormViewModel = viewModel(
        factory = RegisterFormViewModelFactory(AppDatabase.getDatabase(LocalContext.current).userDao())
    )
) {
    val formState by registerFormViewModel.formState.collectAsState()
    val error by registerFormViewModel.error.collectAsState()
    val isRegistered by registerFormViewModel.isRegistered.collectAsState()

    if (isRegistered) {
        LaunchedEffect(Unit) {
            userViewModel.login(formState.email, formState.password)
            onRegisterSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Registro", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = formState.username,
            onValueChange = {
                registerFormViewModel.onUsernameChange(it)
            },
            label = { Text("Nombre de usuario") },
            isError = formState.usernameError != null,
            modifier = Modifier.fillMaxWidth()
        )
        formState.usernameError?.let { Text(it, color = Color.Red) }

        OutlinedTextField(
            value = formState.email,
            onValueChange = {
                registerFormViewModel.onEmailChange(it)
            },
            label = { Text("Email") },
            isError = formState.emailError != null,
            modifier = Modifier.fillMaxWidth()
        )
        formState.emailError?.let { Text(it, color = Color.Red) }

        OutlinedTextField(
            value = formState.password,
            onValueChange = {
                registerFormViewModel.onPasswordChange(it)
            },
            label = { Text("Contraseña") },
            isError = formState.passwordError != null,
            modifier = Modifier.fillMaxWidth()
        )
        formState.passwordError?.let { Text(it, color = Color.Red) }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { registerFormViewModel.register() },
            enabled = formState.isValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrarse")
        }

        error?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = Color.Red)
        }
    }
}