package com.example.findteacher.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.findteacher.models.Rate
import com.example.findteacher.models.Teacher
import com.example.findteacher.repositories.RateRepository
import com.example.findteacher.repositories.Resource
import com.example.findteacher.repositories.TeacherRepository
import com.example.findteacher.services.auth.AuthService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TeacherViewModel(
    savedStateHandle: SavedStateHandle,
    private val teacherRepository: TeacherRepository,
    private val rateRepository: RateRepository,
    private val authService: AuthService
    ): ViewModel() {

    private val _teacher = MutableStateFlow<Resource<Teacher>?>(null)
    val teacher = _teacher.asStateFlow()

    private val _rates = MutableStateFlow<Resource<List<Rate>>>(Resource.Success(emptyList()))

    val avgRange = _rates.map { rates ->
        when(rates) {
            is Resource.Success -> {
                val sum = rates.result
                    .map { it.value }
                    .fold(0) {
                            acc, number -> acc + number
                    }
                if (sum == 0)
                    0.0
                else {
                    val res = sum / rates.result.size.toDouble()
                    Math.round(res * 100) / 100.0
                }
            }
            else -> 0.0
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), 0.0)

    val userRate = _rates.map { rates ->
        when(rates) {
            is Resource.Success -> {
                rates.result.find {
                    it.userId == authService.currentUser!!.id && it.teacherId == teacherId
                }
            }
            else -> null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)


    private val teacherId: String = checkNotNull(savedStateHandle["teacherId"])

    init {
        getTeacher(teacherId)
        getTeacherRates(teacherId)
    }

    private fun getTeacher(teacherId: String) = viewModelScope.launch {
        _teacher.value = Resource.Loading
        val result = teacherRepository.getTeacher(teacherId)
        _teacher.value = result
    }

    private fun getTeacherRates(teacherId: String) = viewModelScope.launch {
        _rates.value = Resource.Loading
        val result = rateRepository.getTeacherRates(teacherId)
        _rates.value = result

    }

    fun addRate(rate: Int) = viewModelScope.launch {
        rateRepository.addRate(rate, teacherId)
        getTeacherRates(teacherId)
    }

    fun updateRate(rate: Int, rateId: String) = viewModelScope.launch {
        rateRepository.updateRate(rate, rateId)
        getTeacherRates(teacherId)
    }


}