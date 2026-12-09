package com.example.quizspark.Data.Model

import com.google.gson.annotations.SerializedName

//Get api.php

data class TriviaResponse(
    @SerializedName("response_code") val responseCode: Int,
    @SerializedName("results") val results: List<TriviaQuestion>
)

data class TriviaCategoryResponse(
    @SerializedName("trivia_categories") val triviaCategories: List<TriviaCategory>
)

data class TriviaQuestion(
    @SerializedName("type") val type: String,
    @SerializedName("difficulty") val difficulty: String,
    @SerializedName("category") val category: String,
    @SerializedName("question") val question: String,
    @SerializedName("correct_answer") val correctAnswer: String,
    @SerializedName("incorrect_answers") val incorrectAnswers: List<String>
)

data class TriviaCategory(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String
)
