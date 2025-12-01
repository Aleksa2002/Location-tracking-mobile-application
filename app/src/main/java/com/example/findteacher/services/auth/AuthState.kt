package com.example.findteacher.services.auth

import androidx.core.app.NotificationCompat.MessagingStyle.Message

sealed class AuthState {
    data object Authenticated: AuthState()
    data object UnAuthenticated: AuthState()
    data object Loading: AuthState()
    data class Error(val message: String): AuthState()
}