package com.cse489.landmarkapp

data class Landmark(
    val id: Int,
    val title: String,
    val lat: String?,   // can be number as text or ""
    val lon: String?,   // can be number as text or ""
    val image: String?  // can be null
)
