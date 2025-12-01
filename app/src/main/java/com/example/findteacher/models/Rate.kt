package com.example.findteacher.models

import com.google.firebase.firestore.DocumentId

data class Rate (
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val teacherId: String = "",
    var value: Int = 0
)