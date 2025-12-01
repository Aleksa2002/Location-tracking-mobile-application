package com.example.findteacher.repositories

import com.example.findteacher.models.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class UserRepositoryImp(private val firebaseDb: FirebaseFirestore) : UserRepository {

    override suspend fun getAllUsers(): Resource<List<User>> {
        return try {
            val users = firebaseDb.collection("users")
                .orderBy("points", Query.Direction.DESCENDING)
                .get()
                .await()
                .toObjects(User::class.java)
            Resource.Success(users)
        }
        catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
        }
    }

    override suspend fun getUser(id: String): Resource<User> {
        return try {
            val userSnapshot = firebaseDb.collection("users")
                .document(id)
                .get()
                .await()
            if (userSnapshot.exists()) {
                val user = userSnapshot.toObject(User::class.java)
                if (user != null) {
                    Resource.Success(user)
                } else {
                    Resource.Error("Failed to map document to object")
                }
            } else {
                Resource.Error("User document not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
        }
    }

    override suspend fun addPoints(id: String, points: Int): Resource<String> {
        return try {
            val userDocRef = firebaseDb.collection("users").document(id)
            val userSnapshot = userDocRef.get().await()

            if(userSnapshot.exists()){
                val user = userSnapshot.toObject(User::class.java)
                if(user != null){
                    val newPoints = user.points + points
                    userDocRef.update("points", newPoints).await()
                    Resource.Success("Points added successfully")
                } else {
                    Resource.Error("Failed to map document to object")
                }
            } else {
                Resource.Error("User document not found")
            }
        }catch (e: Exception){
            e.printStackTrace()
            Resource.Error(e.message ?: "Something went wrong")
        }
    }
}