package com.example.findteacher.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.findteacher.models.User
import com.example.findteacher.repositories.Resource
import com.example.findteacher.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScoreboardViewModel(private val userRepository: UserRepository): ViewModel() {

    private val _users = MutableStateFlow<Resource<List<User>>>(Resource.Success(emptyList()))
    val users = _users.asStateFlow()

    init {
        getAllUsers()
    }

    private fun getAllUsers() = viewModelScope.launch {
        _users.value = userRepository.getAllUsers()
    }
}