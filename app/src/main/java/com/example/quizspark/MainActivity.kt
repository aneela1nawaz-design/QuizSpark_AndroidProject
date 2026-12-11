package com.example.quizspark

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.quizspark.Data.Repository.QuizRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.quizspark.Data.Model.QuizResult
import com.example.quizspark.Data.Repository.ResultRepository

class MainActivity : ComponentActivity() {

    private val quizRepository = QuizRepository()
    private val resultRepository = ResultRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            quizRepository.getCategories()
                .onSuccess { categories ->
                    Log.d(TAG, "Loaded ${categories.size} categories")
                    categories.forEach { Log.d(TAG, "Category ${it.id}:${it.name}") }
                }
                .onFailure { Log.e(TAG, "Categories failed: ${it.message}", it.cause) }
            delay(5_000) // Open Trivia DB allows 1 request every 5 seconds
            quizRepository.getQuestions(amount = 5, categoryId = 9, difficulty = "easy")
                .onSuccess { questions ->
                    Log.d(TAG, "Loaded ${questions.size} questions")
                    questions.forEachIndexed { i, q ->
                        Log.d(TAG, "Q${i + 1} [${q.category}, ${q.difficulty}]: ${q.question}")
                        Log.d(TAG, "Answer: ${q.answers}")
                        Log.d(TAG, "Correct: ${q.correctAnswer}")
                    }
                }
                .onFailure { Log.e(TAG, "Questions failed: ${it.message}", it.cause) }

            val testResult = QuizResult(
                playerName = "Tester",
                category = "General Knowledge",

                totalQuestions = 5
            )
            resultRepository.saveResult(testResult)

            resultRepository.getMyResults().onSuccess { list ->
                Log.d(DB_TAG, "Read ${list.size} result from Firestore")
                list.forEach {
                    Log.d(
                        DB_TAG,
                        "${it.id}: ${it.playerName} scored ${it.score}/${it.totalQuestions} in ${it.category} at ${it.timestamp}"
                    )
                }
            }
            .onFailure { Log.e(DB_TAG, "Read failed: ${it.message}") }
        }
    }

    companion object {
        private const val TAG = "QuizSparkAPI"
        private const val DB_TAG = "QuizSparkDB"
    }
}
