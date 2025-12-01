package com.example.findteacher.models


data class FilterState(
    var subject: String = "",
    var minAge: Int = 0,
    var maxAge: Int = 100,
    var distance: Int = 10000,
    var startDate: Long? = null,
    var endDate: Long? = null,
    var authorId: String? = null
)