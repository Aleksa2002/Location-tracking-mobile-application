package com.example.findteacher.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.findteacher.services.auth.AuthService
import com.example.findteacher.services.auth.AuthState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val authService: AuthService): ViewModel() {

    private val _authState = MutableStateFlow<AuthState?>(null)
    val authState = _authState.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        if (authService.currentUser == null)
            _authState.value = AuthState.UnAuthenticated
        else
            _authState.value = AuthState.Authenticated
    }

    fun logIn(email: String, password: String) = viewModelScope.launch {
        _authState.value = AuthState.Loading
        val result = authService.logIn(email, password)
        _authState.value = result
    }

    fun signUp(
        email: String,
        password: String,
        fullName: String,
        phoneNumber: String,
        profileImage: Uri
    ) = viewModelScope.launch {
        if(!isInputValid(email, password, fullName, phoneNumber, profileImage)) {
            _authState.value = AuthState.Error("Input fields are not filled")
            return@launch
        }
        _authState.value = AuthState.Loading
        val result = authService.signUp(email, password, fullName, phoneNumber, profileImage)
        _authState.value = result
    }

    fun signOut() = viewModelScope.launch {
        authService.signOut()
        _authState.value = AuthState.UnAuthenticated
    }

    private fun isInputValid(
        email: String,
        password: String,
        fullName: String,
        phoneNumber: String,
        profileImage: Uri
    ): Boolean {
        return email.isNotBlank() && password.isNotBlank() && fullName.isNotBlank() && phoneNumber.isNotBlank() && profileImage != Uri.EMPTY
    }
}