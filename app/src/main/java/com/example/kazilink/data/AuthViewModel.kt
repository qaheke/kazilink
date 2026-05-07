package com.example.kazilink.data

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.database.FirebaseDatabase

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")

    fun login(email: String, pass: String, onResult: (String?) -> Unit) {
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()

        if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
            onResult("Email and password cannot be empty")
            return
        }

        auth.signInWithEmailAndPassword(trimmedEmail, trimmedPass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(null)
                } else {
                    onResult(task.exception?.message ?: "Login failed")
                }
            }
    }

    fun register(
        email: String,
        pass: String,
        firstName: String,
        secondName: String,
        phone: String = "",
        onResult: (String?) -> Unit
    ) {
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()

        if (trimmedEmail.isBlank() || trimmedPass.isBlank()) {
            onResult("Email and password cannot be empty")
            return
        }

        auth.createUserWithEmailAndPassword(trimmedEmail, trimmedPass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    if (userId != null) {
                        val user = mapOf(
                            "firstName" to firstName.trim(),
                            "secondName" to secondName.trim(),
                            "email" to trimmedEmail,
                            "userId" to userId,
                            "phone" to phone.trim()
                        )
                        database.getReference("users").child(userId).setValue(user)
                            .addOnCompleteListener { dbTask ->
                                if (dbTask.isSuccessful) {
                                    onResult(null)
                                } else {
                                    onResult(dbTask.exception?.message ?: "Failed to save user data")
                                }
                            }
                    } else {
                        onResult(null)
                    }
                } else {
                    // Registration failed
                    val errorMessage = when (task.exception) {
                        is FirebaseAuthUserCollisionException -> "The email address is already in use by another account."
                        else -> task.exception?.message ?: "Registration failed"
                    }
                    onResult(errorMessage)
                }
            }
    }

    fun resetPassword(email: String, onResult: (String?) -> Unit) {
        if (email.isBlank()) {
            onResult("Please enter your email")
            return
        }
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(null)
                } else {
                    onResult(task.exception?.message ?: "Failed to send reset email")
                }
            }
    }
}
