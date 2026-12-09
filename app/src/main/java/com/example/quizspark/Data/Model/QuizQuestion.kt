package com.example.quizspark.Data.Model

import androidx.core.text.HtmlCompat


data class QuizQuestion(
    val question: String,
    val correctAnswer: String,
    val answers: List<String>,
    val category: String,
    val difficulty: String
)

private fun String.decodeHtml(): String = HtmlCompat.fromHtml(this, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()

fun TriviaQuestion.toQuizQuestion(): QuizQuestion = QuizQuestion(
    question = question.decodeHtml(),
    correctAnswer = correctAnswer.decodeHtml(),
    answers = (incorrectAnswers + correctAnswer).map { it.decodeHtml()}.shuffled(),
    category = category.decodeHtml(),
    difficulty = difficulty
)