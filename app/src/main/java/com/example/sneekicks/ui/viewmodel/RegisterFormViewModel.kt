package com.example.sneekicks.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sneekicks.data.model.RegisterFormState
import com.example.sneekicks.data.remote.dao.UserDao
import com.example.sneekicks.data.remote.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegisterFormViewModel(private val userDao: UserDao) : ViewModel() {
    private val _formState = MutableStateFlow(RegisterFormState())
    val formState: StateFlow<RegisterFormState> = _formState
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    private val _isRegistered = MutableStateFlow(false)
    val isRegistered: StateFlow<Boolean> = _isRegistered
    fun onUsernameChange(username: String) {
        val error = if (username.isBlank()) "Nombre requerido"
        else if (username.length < 3) "Debe tener al menos 3 caracteres"
        else null
        updateState(username = username, usernameError = error)
    }
    fun onEmailChange(email: String) {
        val error = if (email.isBlank()) "Email requerido"
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Email inválido"
        else null
        updateState(email = email, emailError = error)
    }
    fun onPasswordChange(password: String) {
        val error = if (password.isBlank()) "Contraseña requerida"
        else if (password.length < 6) "Debe tener al menos 6 caracteres"
        else null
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
        val newUsernameError = usernameError
        val newEmail = email ?: current.email
        val newEmailError = emailError
        val newPassword = password ?: current.password
        val newPasswordError = passwordError
        val isValid = listOf(newUsernameError, newEmailError, newPasswordError).all { it == null } && newUsername.isNotBlank() && newEmail.isNotBlank() && newPassword.isNotBlank()

        _formState.value = RegisterFormState(
            username = newUsername,
            usernameError = newUsernameError,
            email = newEmail,
            emailError = newEmailError,
            password = newPassword,
            passwordError = newPasswordError,
            isValid = isValid
        )
    }
    fun register() {
        val current = _formState.value
        viewModelScope.launch {
            _error.value = null
            val existingUser = userDao.getUserByEmail(current.email)
            if (existingUser != null) {
                _error.value = "El usuario ya existe"
            } else {
                userDao.insertUser(
                    User(username = current.username, email = current.email, password = current.password)
                )
                _isRegistered.value = true
            }
        }
    }
}