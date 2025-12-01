package com.example.findteacher

import com.example.findteacher.repositories.RateRepository
import com.example.findteacher.repositories.RateRepositoryImp
import com.example.findteacher.repositories.TeacherRepository
import com.example.findteacher.repositories.TeacherRepositoryImp
import com.example.findteacher.repositories.UserRepository
import com.example.findteacher.repositories.UserRepositoryImp
import com.example.findteacher.services.auth.AuthService
import com.example.findteacher.services.auth.FirebaseAuthService
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

interface AppContainer {
    val authService: AuthService
    val teacherRepository: TeacherRepository
    val userRepository: UserRepository
    val rateRepository: RateRepository
}

class AppDataContainer() : AppContainer {
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val firebaseDb = FirebaseFirestore.getInstance()
    private val firebaseStorage = FirebaseStorage.getInstance()

    override val authService: AuthService by lazy {
        FirebaseAuthService(firebaseAuth, firebaseDb, firebaseStorage)
    }
    override val userRepository: UserRepository by lazy {
        UserRepositoryImp(firebaseDb)
    }
    override val teacherRepository: TeacherRepository by lazy {
        TeacherRepositoryImp(firebaseDb, firebaseAuth, firebaseStorage, userRepository)
    }
    override val rateRepository: RateRepository by lazy {
        RateRepositoryImp(firebaseDb, firebaseAuth, userRepository)
    }
}