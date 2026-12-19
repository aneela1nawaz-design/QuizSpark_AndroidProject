package com.example.quizspark.Data.Repository

import com.example.quizspark.Data.Model.QuizResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ResultRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
){
    private val results = db.collection("quiz_results")

    // Signs in anonymously the first time, then reuses the same user
     private suspend fun currentUserId(): String = auth.currentUser?.uid
        ?: auth.signInAnonymously().await().user?.uid
        ?: throw IllegalArgumentException("Could not Sign In")

    //Create

    suspend fun saveResult(result: QuizResult): Result<String> = try {
        val uid = currentUserId()
        val docRef = results.add(result.copy(userId = uid)).await()
        Result.success(docRef.id)
    }
    catch(e: Exception) {
        Result.failure(Exception("Could not save the result: ${e.localizedMessage}"))
    }

    // READ - only this User's results, newest first
    suspend fun getMyResults(): Result<List<QuizResult>> = try {
        val uid = currentUserId()
        val snapshot = results.whereEqualTo("userId", uid).get().await()
        val list = snapshot.toObjects(QuizResult::class.java).sortedByDescending { it.timestamp }
        Result.success(list)}
    catch(e: Exception){
        Result.failure(Exception("Could not load results: ${e.localizedMessage}"))
    }

    //Delete

    suspend fun deleteResult(id: String): Result<Unit> = try {
        results.document(id).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(Exception("Could not delete result: ${e.localizedMessage}"))
    }
}