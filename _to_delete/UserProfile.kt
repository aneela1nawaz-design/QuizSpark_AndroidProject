package com.example.quizspark.Data.Model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

// Stored in Firestore at users/{uid}. The password is NOT stored here:
// Firebase Authentication keeps it securely.
data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    @ServerTimestamp val createdAt: Date? = null
)
