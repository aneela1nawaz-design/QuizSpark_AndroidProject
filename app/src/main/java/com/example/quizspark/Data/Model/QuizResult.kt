package com.example.quizspark.Data.Model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class QuizResult (
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val category: String = "",
    val difficulty: String = "",
    val score: Int = 0,
    val totalQuestions: Int = 0,
    @ServerTimestamp val timestamp: Date? = null
)
