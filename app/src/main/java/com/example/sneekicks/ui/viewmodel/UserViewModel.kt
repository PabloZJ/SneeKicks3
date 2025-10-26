package com.example.sneekicks.ui.viewmodel

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.example.sneekicks.data.remote.dao.UserDao
import com.example.sneekicks.data.remote.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel

class UserViewModel(private val userDao: UserDao, application: Application) : AndroidViewModel(application) {
    companion object {
        private const val PREFS_NAME = "user_prefs"
        private const val KEY_USER_ID = "logged_in_user_id"
    }
    private val prefs = application.getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE)
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser
    init {
        val savedUserId = prefs.getInt(KEY_USER_ID, -1)
        if (savedUserId != -1) {
            loadCurrentUser(savedUserId)
        }
    }
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _error.value = null
            val user = userDao.login(email, password)
            if (user != null) {
                _currentUser.value = user
                _isLoggedIn.value = true
                saveUserId(user.id)
            } else {
                _error.value = "Email o contraseña incorrectos"
            }
        }
    }
    fun logout() {
        _currentUser.value = null
        _isLoggedIn.value = false
        clearSavedUserId()
    }
    fun loadCurrentUser(userId: Int) {
        viewModelScope.launch {
            val userFromDb = userDao.getUserById(userId)
            if (userFromDb != null) {
                _currentUser.value = userFromDb
                _isLoggedIn.value = true
            }
        }
    }
    fun updateProfileImage(userId: Int, uri: String) {
        viewModelScope.launch {
            userDao.updateProfileImage(userId, uri)
            loadCurrentUser(userId)
        }
    }
    private fun saveUserId(userId: Int) {
        prefs.edit { putInt(KEY_USER_ID, userId) }
    }
    private fun clearSavedUserId() {
        prefs.edit { remove(KEY_USER_ID) }
    }
}