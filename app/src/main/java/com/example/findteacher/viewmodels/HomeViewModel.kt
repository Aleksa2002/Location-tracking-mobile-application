package com.example.findteacher.viewmodels

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.findteacher.models.FilterState
import com.example.findteacher.models.Teacher
import com.example.findteacher.models.User
import com.example.findteacher.repositories.Resource
import com.example.findteacher.repositories.TeacherRepository
import com.example.findteacher.repositories.UserRepository
import com.example.findteacher.services.location.UserLocation
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.Timestamp
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.internal.wait
import java.util.Date
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class HomeViewModel(
    private val teacherRepository: TeacherRepository,
    private val userRepository: UserRepository
): ViewModel() {

    private val _teachers = MutableStateFlow<Resource<List<Teacher>>>(Resource.Success(emptyList()))

    private val _users = MutableStateFlow<Resource<List<User>>>(Resource.Success(emptyList()))



    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    @OptIn(FlowPreview::class)
    val searchResult = searchText
        .debounce(500L)
        .combine(_teachers) { text, teachersRes ->
            when(teachersRes) {
                is Resource.Success -> {
                    if (text.isBlank())
                        emptyList()
                    else {
                        teachersRes.result.filter {
                            it.doesMatchSearchQuery(text)
                        }
                    }
                }
                else -> emptyList()
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    private val _authorSearchText = MutableStateFlow("")
    val authorSearchText = _authorSearchText.asStateFlow()

    @OptIn(FlowPreview::class)
    val authorSearchResult = authorSearchText
        .debounce(500L)
        .combine(_users) { text, usersRes ->
            when(usersRes) {
                is Resource.Success -> {
                    if (text.isBlank())
                        emptyList()
                    else {
                        usersRes.result.filter {
                            it.doesMatchSearchQuery(text)
                        }
                    }
                }
                else -> emptyList()
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _filtersState = MutableStateFlow(FilterState())
    val filtersState = _filtersState.asStateFlow()

    val teachers = filtersState
        .combine(_teachers){ filters, teachers ->
        when(teachers) {
            is Resource.Success -> {
                teachers.result.filter { teacher ->
                    if (filters.subject.isNotEmpty() && filters.subject != "All")
                        teacher.subject == filters.subject
                    else
                        true
                }.filter {
                    it.age >= filters.minAge && it.age <= filters.maxAge
                }.filter {
                    val userLocation = UserLocation.location.value
                    if(userLocation != null) {
                        val distance = calculateDistance(
                            userLocation.latitude,
                            userLocation.longitude,
                            it.location.latitude,
                            it.location.longitude
                        )
                        Log.d("WTF", distance.toString())
                        distance <= filters.distance
                    } else
                        true
                }.filter {
                    if (filters.startDate != null && filters.endDate != null) {
                        it.date >= Timestamp(Date(filters.startDate!!)) && it.date <= Timestamp(Date(filters.endDate!!))
                    } else
                        true
                }.filter {
                    if(filters.authorId != null) {
                        it.userId == filters.authorId
                    } else
                        true
                }
            }
            else -> emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    fun updateFilterState(newState: FilterState) {
        _filtersState.value = newState
    }

    fun updateSearchText(text: String) {
        _searchText.value = text
    }
    fun updateAuthorSearchText(text: String) {
        _authorSearchText.value = text
    }

    init {
        getAllTeachers()
        getAllUsers()
    }

    private fun getAllUsers() = viewModelScope.launch {
        _users.value = userRepository.getAllUsers()
    }
    private fun getAllTeachers() = viewModelScope.launch {
        _teachers.value = Resource.Loading
        val result = teacherRepository.getAllTeachers()
        _teachers.value = result
    }

     fun addTeacher(
         fullName: String,
         description: String,
         subject: String,
         age: Int,
         image: Uri,
         phoneNumber: String,
         location: LatLng
    ) = viewModelScope.launch {
         teacherRepository.addTeacher(fullName, description, subject, age, image, phoneNumber, location)
         getAllTeachers()
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371000.0

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadius * c
    }
}