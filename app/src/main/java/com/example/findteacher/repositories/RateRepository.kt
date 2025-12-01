package com.example.findteacher.repositories

import com.example.findteacher.models.Rate

interface RateRepository {
    suspend fun getTeacherRates(teacherId: String): Resource<List<Rate>>
    suspend fun addRate(rate: Int, teacherId: String): Resource<String>
    suspend fun updateRate(value: Int, rateId: String): Resource<String>
}