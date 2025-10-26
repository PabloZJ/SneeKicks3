package com.example.sneekicks.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.sneekicks.data.model.LoginFormState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LoginFormViewModel(private val userViewModel: UserViewModel) : ViewModel() {

    private val _formState = MutableStateFlow(LoginFormState())
    val formState: StateFlow<LoginFormState> = _formState

    fun onEmailChange(email: String) {
        val error = if (email.isBlank()) "Email requerido"
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Email inválido"
        else null

        _formState.value = _formState.value.copy(
            email = email,
            emailError = error,
            isValid = error == null && _formState.value.passwordError == null && _formState.value.password.isNotBlank()
        )
    }

    fun onPasswordChange(password: String) {
        val error = if (password.isBlank()) "Contraseña requerida"
        else if (password.length < 6) "Debe tener al menos 6 caracteres"
        else null

        _formState.value = _formState.value.copy(
            password = password,
            passwordError = error,
            isValid = error == null && _formState.value.emailError == null && _formState.value.email.isNotBlank()
        )
    }

    fun submitLogin() {
        val current = _formState.value
        if (current.isValid) {
            userViewModel.login(current.email, current.password)
        }
    }
}