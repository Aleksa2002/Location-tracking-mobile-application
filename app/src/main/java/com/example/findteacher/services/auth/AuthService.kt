package com.example.findteacher.services.auth

import android.net.Uri
import com.example.findteacher.models.User
import com.example.findteacher.repositories.Resource

interface AuthService {
    val currentUser: User?
    suspend fun logIn(email: String, password: String): AuthState
    suspend fun signUp(email: String, password: String, fullName: String, phoneNumber: String, profileImage: Uri): AuthState
    suspend fun signOut()
    suspend fun getUser(): Resource<User>
}