package com.example.findteacher.repositories

import android.net.Uri
import com.example.findteacher.models.Teacher
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class TeacherRepositoryImp(
    private val firebaseDb: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth,
    private val firebaseStorage: FirebaseStorage,
    private val userRepository: UserRepository
): TeacherRepository {


    override suspend fun getAllTeachers(): Resource<List<Teacher>> {
        return try {
            val teachers = firebaseDb.collection("teachers")
                .get()
                .await()
                .toObjects(Teacher::class.java)
            Resource.Success(teachers)
        }
        catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
        }
    }

    override suspend fun getUserTeachers(userId: String): Resource<List<Teacher>> {
        return try {
            val teachers = firebaseDb.collection("teachers")
                .whereEqualTo("userId", userId)
                .get()
                .await()
                .toObjects(Teacher::class.java)
            Resource.Success(teachers)
        }
        catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
        }
    }

    override suspend fun getTeacher(id: String): Resource<Teacher> {
        return try {
            val teacherSnapshot = firebaseDb.collection("teachers")
                .document(id)
                .get()
                .await()
            if (teacherSnapshot.exists()) {
                val teacher = teacherSnapshot.toObject(Teacher::class.java)
                if (teacher != null) {
                    Resource.Success(teacher)
                } else {
                    Resource.Error("Failed to map document to object")
                }
            } else {
                Resource.Error("Teacher document not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
        }
    }


    override suspend fun addTeacher(
        fullName: String,
        description: String,
        subject: String,
        age: Int,
        image: Uri,
        phoneNumber: String,
        location: LatLng
    ): Resource<String> {
        return try {
            val currentUser = firebaseAuth.currentUser
            if(currentUser != null) {
                val geoLocation = GeoPoint(
                    location.latitude,
                    location.longitude
                )
                val storageRef = firebaseStorage.reference
                    .child("teacher_image/${System.currentTimeMillis()}.jpg")
                val uploadTask = storageRef.putFile(image).await()

                val imageUrl = uploadTask.storage.downloadUrl.await().toString()

                val teacher = Teacher(
                    userId = currentUser.uid,
                    fullName = fullName,
                    description = description,
                    subject = subject,
                    age = age,
                    image = imageUrl,
                    phoneNumber = phoneNumber,
                    location = geoLocation
                )
                val result = firebaseDb.collection("teachers")
                    .add(teacher)
                    .await()
                userRepository.addPoints(currentUser.uid, 10)
                Resource.Success(result.id)
            } else {
                Resource.Error("User is not logged in")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
        }
    }
}