package com.example.findteacher

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.findteacher.ui.screens.ScoreboardScreen
import com.example.findteacher.viewmodels.AuthViewModel
import com.example.findteacher.viewmodels.HomeViewModel
import com.example.findteacher.viewmodels.ProfileViewModel
import com.example.findteacher.viewmodels.ScoreboardViewModel
import com.example.findteacher.viewmodels.TeacherViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(
                findTeacherApplication().container.authService
            )
        }
        initializer {
            HomeViewModel(
                findTeacherApplication().container.teacherRepository,
                findTeacherApplication().container.userRepository
            )
        }
        initializer {
            ScoreboardViewModel(
                findTeacherApplication().container.userRepository
            )
        }
        initializer {
            TeacherViewModel(
                this.createSavedStateHandle(),
                findTeacherApplication().container.teacherRepository,
                findTeacherApplication().container.rateRepository,
                findTeacherApplication().container.authService
            )
        }
        initializer {
            ProfileViewModel(
                this.createSavedStateHandle(),
                findTeacherApplication().container.userRepository,
                findTeacherApplication().container.teacherRepository,
                findTeacherApplication().container.authService
            )
        }
    }
}

fun CreationExtras.findTeacherApplication(): FindTeacherApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as FindTeacherApplication)