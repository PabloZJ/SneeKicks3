package com.example.sneekicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sneekicks.data.model.RegisterFormState
import com.example.sneekicks.data.local.model.User
import com.example.sneekicks.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegisterFormViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _formState = MutableStateFlow(RegisterFormState())
    val formState: StateFlow<RegisterFormState> = _formState

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isRegistered = MutableStateFlow(false)
    val isRegistered: StateFlow<Boolean> = _isRegistered

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    // --- VALIDACIONES ---
    fun onUsernameChange(username: String) {
        val error = when {
            username.isBlank() -> "Nombre requerido"
            username.length < 3 -> "Debe tener al menos 3 caracteres"
            else -> null
        }
        updateState(username = username, usernameError = error)
    }

    fun onEmailChange(email: String) {
        val error = when {
            email.isBlank() -> "Email requerido"
            !email.contains("@") -> "Debe contener @"
            !email.matches(Regex("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) -> "Email inválido"
            else -> null
        }
        updateState(email = email, emailError = error)
    }

    fun onPasswordChange(password: String) {
        val error = when {
            password.isBlank() -> "Contraseña requerida"
            password.length < 7 -> "Debe tener al menos 7 caracteres"
            !password.any { it.isUpperCase() } -> "Debe tener al menos una mayúscula"
            password.count { it.isDigit() } < 3 -> "Debe tener al menos 3 números"
            else -> null
        }
        updateState(password = password, passwordError = error)
    }

    private fun updateState(
        username: String? = null,
        usernameError: String? = null,
        email: String? = null,
        emailError: String? = null,
        password: String? = null,
        passwordError: String? = null
    ) {
        val current = _formState.value
        val newUsername = username ?: current.username
        val newEmail = email ?: current.email
        val newPassword = password ?: current.password

        val isValid = listOf(usernameError, emailError, passwordError).all { it == null } &&
                newUsername.isNotBlank() && newEmail.isNotBlank() && newPassword.isNotBlank()

        _formState.value = RegisterFormState(
            username = newUsername,
            usernameError = usernameError,
            email = newEmail,
            emailError = emailError,
            password = newPassword,
            passwordError = passwordError,
            isValid = isValid
        )
    }

    // --- REGISTRO con callback opcional ---
    fun register(onSuccess: (() -> Unit)? = null) {
        val current = _formState.value
        if (!current.isValid) {
            _error.value = "Formulario inválido"
            return
        }

        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                val user = User(
                    id = 0L, // se genera automáticamente si es Room
                    username = current.username,
                    email = current.email,
                    password = current.password
                )

                val result = authRepository.register(user)
                if (result.isSuccess) {
                    _isRegistered.value = true
                    onSuccess?.invoke() // Aquí se dispara la navegación
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Error desconocido"
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Error desconocido"
            } finally {
                _loading.value = false
            }
        }
    }
}
