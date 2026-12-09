package com.example.quizspark.Data.Repository

import com.example.quizspark.Data.Model.QuizQuestion
import com.example.quizspark.Data.Model.TriviaCategory
import com.example.quizspark.Data.Model.toQuizQuestion
import com.example.quizspark.Data.Remote.RetrofitInstance
import com.example.quizspark.Data.Remote.TriviaApiService
import retrofit2.HttpException
import java.io.IOException

class QuizRepository (
    private val api: TriviaApiService = RetrofitInstance.api
){
    suspend fun getCategories(): Result<List<TriviaCategory>> = try{
        Result.success(api.getCategories().triviaCategories)
    } catch(e: Exception) {
        Result.failure(Exception(networkMessage(e), e))
    }

    suspend fun  getQuestions(
        amount: Int,
        categoryId: Int?,
        difficulty: String?
    ): Result<List<QuizQuestion>> = try {
        val response = api.getQuestions(amount, categoryId, difficulty)
        when (response.responseCode) {
            0 -> Result.success(response.results.map { it.toQuizQuestion() })
            1-> Result.failure(Exception("Not enough questions for this choice. Try fewer questions or another category."))
            5-> Result.failure(Exception("Too many request. Wait 5 seconds and try again."))
            else -> Result.failure(Exception("The quiz server returned code ${response.responseCode}. "))
         }
    } catch(e: Exception) {
        Result.failure(Exception(networkMessage(e), e))
    }
    private fun networkMessage(e: Exception): String = when (e) {

is IOException-> "No internet connection. Check your network and try again."
    is HttpException -> if(e.code()== 429) "Too many requests. Wait 5 seconds and try again."
        else "Server error (HTTP ${e.code()})."
        else -> "Unexpected error : ${e.localizedMessage}"

    }

}
