package com.example.kazilink.models

data class Job(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val budget: String = "",
    val location: String = "",
    val category: String = "",
    val postedBy: String = "", // User ID or Name
    val contact: String = "",
    val imageUrl: String = "",
    val paymentMethod: String = "Cash after gig",
    val gigDate: Long = 0L,
    val status: String = "OPEN",
    val timestamp: Long = System.currentTimeMillis()
)
