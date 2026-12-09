package com.example.quizspark.Data.Remote

import com.example.quizspark.Data.Model.TriviaCategoryResponse
import com.example.quizspark.Data.Model.TriviaResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TriviaApiService {
    @GET("api.php")
    suspend fun getQuestions(
        @Query("amount") amount: Int,
        @Query("category") category: Int?,
        @Query("difficulty") difficulty: String?,
        @Query("type") type: String = "multiple"
    ): TriviaResponse

    @GET("api_category.php")
    suspend fun getCategories(): TriviaCategoryResponse
}


