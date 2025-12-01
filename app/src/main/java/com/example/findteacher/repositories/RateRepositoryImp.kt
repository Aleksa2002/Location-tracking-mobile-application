package com.example.findteacher.repositories

import com.example.findteacher.models.Rate
import com.example.findteacher.models.Teacher
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class RateRepositoryImp(
    private val firebaseDb: FirebaseFirestore,
    private val firebaseAuth : FirebaseAuth,
    private val userRepository: UserRepository
): RateRepository {


    override suspend fun getTeacherRates(teacherId: String): Resource<List<Rate>> {
        return try {
            val rates = firebaseDb.collection("rates")
                .whereEqualTo("teacherId", teacherId)
                .get()
                .await()
                .toObjects(Rate::class.java)
            Resource.Success(rates)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
        }
    }

    override suspend fun addRate(rate: Int, teacherId: String): Resource<String> {
        return  try {
            val teacherSnapshot = firebaseDb.collection("teachers")
                .document(teacherId)
                .get()
                .await()
            val user = firebaseAuth.currentUser
            if(teacherSnapshot.exists() && user != null) {
                val teacher = teacherSnapshot.toObject(Teacher::class.java)
                if(teacher != null) {
                    val myRate = Rate(
                        userId = user.uid,
                        teacherId = teacherId,
                        value = rate
                    )
                    val result = firebaseDb.collection("rates")
                        .add(myRate)
                        .await()
                    userRepository.addPoints(teacher.userId, 2*rate )
                    userRepository.addPoints(user.uid, 3)
                    Resource.Success(result.id)
                } else {
                    Resource.Error("Failed to map teacher to user")
                }
            } else {
                Resource.Error("Teacher not found or user is not logged in")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
        }
    }

    override suspend fun updateRate(value: Int, rateId: String): Resource<String> {
        return try {
            firebaseDb.collection("rates")
                .document(rateId)
                .update("value", value)
                .await()
            Resource.Success("Rate updated successfully")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
        }
    }

//    override suspend fun getUserRate(teacherId: String): Resource<Rate?> {
//        return try {
//            val user = firebaseAuth.currentUser
//            if (user != null) {
//                val rateSnapshot = firebaseDb.collection("rates")
//                    .whereEqualTo("teacherId", teacherId)
//                    .whereEqualTo("userId", user.uid)
//                    .get()
//                    .await()
//                if(!rateSnapshot.isEmpty) {
//                    val value = rateSnapshot.documents[0].toObject(Rate::class.java)
//                    if (value != null) {
//                        Resource.Success(value)
//                    } else {
//                        Resource.Error("Failed to map document to object")
//                    }
//                } else {
//                    Resource.Success(null)
//                }
//            } else {
//                Resource.Error("User is not logged in")
//            }
//
//        } catch (e: Exception) {
//            Resource.Error(e.message ?: "Something went wrong")
//        }
//    }
}