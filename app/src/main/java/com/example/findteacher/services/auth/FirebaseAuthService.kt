package com.example.findteacher.services.auth

import android.net.Uri
import com.example.findteacher.models.User
import com.example.findteacher.repositories.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class FirebaseAuthService(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseDb: FirebaseFirestore,
    private val firebaseStorage: FirebaseStorage
): AuthService
{
    override val currentUser: User?
        get() = firebaseAuth.currentUser?.let {
            User(
                id = it.uid,
                email = it.email!!
            )
        }

    override suspend fun logIn(email: String, password: String): AuthState {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            AuthState.Authenticated
        }catch(e: Exception){
            AuthState.Error(e.message ?: "Something went wrong")
        }
    }

    override suspend fun signUp(
        email: String,
        password: String,
        fullName: String,
        phoneNumber: String,
        profileImage: Uri
        ): AuthState {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()

            if(result.user != null){
                val userUid = result.user!!.uid

                val storageRef = firebaseStorage.reference
                    .child("profile_image/${userUid}.jpg")
                val uploadTask = storageRef.putFile(profileImage).await()

                val profileImageUrl = uploadTask.storage.downloadUrl.await().toString()
                val user = User(
                    email = email,
                    fullName = fullName,
                    phoneNumber = phoneNumber,
                    profileImage = profileImageUrl
                )
                firebaseDb.collection("users")
                    .document(userUid)
                    .set(user)
                    .await()
            }
            AuthState.Authenticated
        } catch(e: Exception){
            AuthState.Error(e.message ?: "Something went wrong")
        }
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }

    override suspend fun getUser(): Resource<User> {
        return try {
            if (currentUser != null) {
                val id = currentUser!!.id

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
            } else {
                Resource.Error("You are not logged in")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Something went wrong")
        }
    }


}