package com.example.kazilink.models

data class Application(
    val id: String = "",
    val jobId: String = "",
    val applicantId: String = "",
    val applicantName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING" // PENDING, ACCEPTED, REJECTED
)
