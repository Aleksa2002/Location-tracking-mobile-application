package com.example.findteacher.repositories

import android.net.Uri
import com.example.findteacher.models.Teacher
import com.google.android.gms.maps.model.LatLng

interface TeacherRepository {
    suspend fun getAllTeachers(): Resource<List<Teacher>>
    suspend fun getUserTeachers(userId: String): Resource<List<Teacher>>
    suspend fun getTeacher(id: String): Resource<Teacher>
    suspend fun addTeacher(
        fullName: String,
        description: String,
        subject: String,
        age: Int,
        image: Uri,
        phoneNumber: String,
        location: LatLng
    ): Resource<String>
}