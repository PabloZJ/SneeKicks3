package com.example.sneekicks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sneekicks.data.local.model.User
import com.example.sneekicks.data.model.LoginFormState
import com.example.sneekicks.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginFormViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _formState = MutableStateFlow(LoginFormState())
    val formState: StateFlow<LoginFormState> = _formState

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    // --- Manejo del formulario ---
    fun onEmailChange(email: String) {
        val emailError = validateEmail(email)
        val passwordError = validatePassword(_formState.value.password)
        _formState.value = _formState.value.copy(
            email = email,
            emailError = emailError,
            passwordError = passwordError,
            isValid = emailError == null && passwordError == null
        )
    }

    fun onPasswordChange(password: String) {
        val passwordError = validatePassword(password)
        val emailError = validateEmail(_formState.value.email)
        _formState.value = _formState.value.copy(
            password = password,
            emailError = emailError,
            passwordError = passwordError,
            isValid = emailError == null && passwordError == null
        )
    }

    private fun validateEmail(email: String): String? {
        if (email.isBlank()) return "Email requerido"
        if (!email.contains("@")) return "Email debe contener @"
        val parts = email.split("@")
        if (parts.size != 2 || !parts[1].contains(".") || parts[1].substringAfterLast(".").length < 2)
            return "Email inválido"
        return null
    }

    private fun validatePassword(password: String): String? {
        if (password.isBlank()) return "Contraseña requerida"
        if (password.length < 7) return "Debe tener al menos 7 caracteres"
        if (!password.any { it.isUpperCase() }) return "Debe contener al menos una mayúscula"
        if (password.count { it.isDigit() } < 3) return "Debe contener al menos 3 números"
        return null
    }

    // --- Login con credenciales del formulario ---
    fun submitLogin(onSuccess: (() -> Unit)? = null) {
        val current = _formState.value
        if (!current.isValid) return

        _loading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val result = authRepository.login(current.email, current.password)
                if (result.isSuccess) {
                    val user = result.getOrNull()
                    _currentUser.value = user
                    onSuccess?.invoke() // Llamamos al callback para navegar
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Credenciales inválidas"
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Error desconocido"
            } finally {
                _loading.value = false
            }
        }
    }
}
