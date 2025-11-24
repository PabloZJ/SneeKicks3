package com.example.sneekicks.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.sneekicks.data.local.dao.UserDao
import com.example.sneekicks.repository.AuthRepository

class UserViewModelFactory(
    private val userDao: UserDao,
    private val authRepository: AuthRepository,
    private val application: Application
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserViewModel(userDao, authRepository, application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
