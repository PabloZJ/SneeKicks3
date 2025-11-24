package com.example.sneekicks.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sneekicks.data.local.dao.UserDao
import com.example.sneekicks.data.local.model.User
import com.example.sneekicks.repository.AuthRepository
import com.example.sneekicks.utils.ImgbbService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import androidx.core.content.edit
import java.io.File

class UserViewModel(
    private val userDao: UserDao,
    private val authRepository: AuthRepository,
    application: Application
) : AndroidViewModel(application) {

    companion object {
        private const val PREFS_NAME = "user_prefs"
        private const val KEY_USER_ID = "logged_in_user_id"
    }

    private val prefs = application.getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE)

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    init {
        loadSavedUser()
    }

    // --- LOGIN con credenciales ---
    fun loginWithCredentials(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _error.value = null
            _loading.value = true

            val result = authRepository.login(email, password)
            _loading.value = false

            if (result.isSuccess) {
                val user = result.getOrNull()
                user?.let {
                    _currentUser.value = it
                    _isLoggedIn.value = true
                    saveUserId(it.id)
                    saveUserLocally(it)
                }
                onSuccess()
            } else {
                _error.value = result.exceptionOrNull()?.message
            }
        }
    }

    // --- LOGIN interno ---
    fun login(user: User) {
        _currentUser.value = user
        _isLoggedIn.value = true
        saveUserId(user.id)
        saveUserLocally(user)
    }

    // --- REGISTER ---
    fun register(user: User) {
        viewModelScope.launch {
            _error.value = null
            _loading.value = true
            val result = authRepository.register(user)
            _loading.value = false
            result.getOrNull()?.let { login(it) } ?: run {
                _error.value = result.exceptionOrNull()?.message
            }
        }
    }

    // --- LOGOUT ---
    fun logout() {
        _currentUser.value = null
        _isLoggedIn.value = false
        clearSavedUserId()
    }

    // --- SharedPreferences ---
    private fun saveUserId(userId: Long) {
        prefs.edit { putLong(KEY_USER_ID, userId) }
    }

    private fun getSavedUserId(): Long = prefs.getLong(KEY_USER_ID, -1L)

    private fun clearSavedUserId() {
        prefs.edit { remove(KEY_USER_ID) }
    }

    // --- Guardar usuario local ---
    private fun saveUserLocally(user: User) {
        viewModelScope.launch { userDao.insertUser(user) }
    }

    // --- Cargar usuario guardado ---
    private fun loadSavedUser() {
        val savedId = getSavedUserId()
        if (savedId != -1L) {
            viewModelScope.launch {
                val user = userDao.getUserById(savedId)
                user?.let {
                    _currentUser.value = it
                    _isLoggedIn.value = true
                }
            }
        }
    }

    // --- ACTUALIZAR FOTO DE PERFIL ---
    fun updateProfileImage(file: File) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val imageUrl = ImgbbService.uploadImage(file)
                if (imageUrl == null) {
                    _error.value = "Error subiendo imagen a Imgbb"
                    return@launch
                }

                val userId = _currentUser.value?.id ?: run {
                    _error.value = "Usuario no logueado"
                    return@launch
                }

                val result = authRepository.updateUserProfileImage(userId, imageUrl)
                if (result.isSuccess) {
                    _currentUser.value = _currentUser.value?.copy(profileImage = imageUrl)
                    userDao.updateProfileImage(userId, imageUrl)
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Error actualizando backend"
                }

            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Error desconocido"
            } finally {
                _loading.value = false
            }
        }
    }
}
