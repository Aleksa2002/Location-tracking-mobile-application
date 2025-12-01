package com.example.findteacher.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.GeoPoint
import java.util.Date

data class Teacher(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val description: String = "",
    val age: Int = 0,
    val image: String = "",
    val subject: String = "",
    val phoneNumber: String = "",
    val location: GeoPoint = GeoPoint(0.0, 0.0),
    val date: Timestamp = Timestamp(Date())
) {
    fun doesMatchSearchQuery(query: String): Boolean {
        val regex = query.split(" ").joinToString(".*"){
            Regex.escape(it)
        }.toRegex(RegexOption.IGNORE_CASE)
        return regex.containsMatchIn(fullName)
    }
}
