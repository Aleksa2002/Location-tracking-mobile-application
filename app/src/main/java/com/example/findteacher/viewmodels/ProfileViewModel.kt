package com.example.findteacher.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.findteacher.models.Teacher
import com.example.findteacher.models.User
import com.example.findteacher.repositories.Resource
import com.example.findteacher.repositories.TeacherRepository
import com.example.findteacher.repositories.UserRepository
import com.example.findteacher.services.auth.AuthService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepository,
    private val teacherRepository: TeacherRepository,
    private val authService: AuthService
): ViewModel() {

    private val _user = MutableStateFlow<Resource<User>?>(null)
    val user = _user.asStateFlow()

    private val _teachers = MutableStateFlow<Resource<List<Teacher>>>(Resource.Success(emptyList()))
    val teachers = _teachers.asStateFlow()

    private val userId: String = checkNotNull(savedStateHandle["userId"])

    init {
        getUser(userId)
        getUserTeachers(userId)
    }

    private fun getUser(userId: String) = viewModelScope.launch {
        _user.value = Resource.Loading
        val result = userRepository.getUser(userId)
        _user.value = result
    }

    private fun getUserTeachers(userId: String) = viewModelScope.launch {
        _teachers.value = Resource.Loading
        val result = teacherRepository.getUserTeachers(userId)
        _teachers.value = result
    }

    fun isMyProfile(): Boolean {
        if (authService.currentUser != null)
            return userId == authService.currentUser!!.id
        return false
    }
}












