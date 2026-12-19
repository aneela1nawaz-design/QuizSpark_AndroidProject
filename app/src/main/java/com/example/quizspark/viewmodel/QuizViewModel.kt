package com.example.quizspark.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizspark.Data.Model.QuizQuestion
import com.example.quizspark.Data.Model.QuizResult
import com.example.quizspark.Data.Model.TriviaCategory
import com.example.quizspark.Data.Repository.QuizRepository
import com.example.quizspark.Data.Repository.ResultRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class QuizUiState(
    // Home screen
    val playerName: String = "",
    val categories: List<TriviaCategory> = emptyList(),
    val categoriesLoading: Boolean = false,
    val categoriesError: String? = null,
    val selectedCategory: TriviaCategory? = null, // null = any
    val difficulty: String = "any",
    val amount: Int = 10,

    // Quiz screen
    val questions: List<QuizQuestion> = emptyList(),
    val isLoadingQuestions: Boolean = false,
    val questionsError: String? = null,
    val currentIndex: Int = 0,
    val selectedAnswer: String? = null,
    val score: Int = 0,
    val isFinished: Boolean = false,

    // Result screen
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val saveMessage: String? = null
)

class QuizViewModel (private val quizRepository: QuizRepository = QuizRepository(),
                     private val resultRepository: ResultRepository = ResultRepository()
) : ViewModel()
{
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init { loadCategories() }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(categoriesLoading = true,
                categoriesError = null) }
            quizRepository.getCategories()
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(categoriesLoading = false, categories = list) } }
                .onFailure { e ->
                    _uiState.update { it.copy(categoriesLoading
                    = false, categoriesError = e.message) } }
        }
    }

    fun onNameChange(name: String) =
        _uiState.update { it.copy(playerName =
    name) }
    fun onCategorySelected(category: TriviaCategory?) =
        _uiState.update {
    it.copy(selectedCategory = category) }
    fun onDifficultySelected(level: String) =
        _uiState.update {
    it.copy(difficulty = level) }
    fun onAmountSelected(amount: Int) =
        _uiState.update { it.copy(amount =
    amount) }

    /** Returns an error message, or null when the name is valid.
     */
    fun validateName(): String? {
        val name = _uiState.value.playerName.trim()
        return when {
            name.isEmpty() -> "Please enter your name"
            name.length > 20 -> "Name must be 20 characters or fewer"
            !name.all { it.isLetterOrDigit() || it == ' ' } -> "Use letters, numbers and spaces only"
            else -> null
        }
    }
    fun startQuiz() {
        val s = _uiState.value

        _uiState.update {
            it.copy(
                isLoadingQuestions = true, questionsError = null, questions =
                    emptyList(),
                currentIndex = 0, selectedAnswer = null, score = 0,
                isFinished = false,
                isSaved = false, saveMessage = null
            )
        }
        viewModelScope.launch {
            quizRepository.getQuestions(
                amount = s.amount,
                categoryId = s.selectedCategory?.id,
                difficulty = s.difficulty.takeIf { it != "any" }
            )
                .onSuccess { qs ->
                    _uiState.update {
                        it.copy(isLoadingQuestions = false, questions = qs)
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoadingQuestions = false, questionsError = e.message)
                    }
                }
        }
    }
    fun selectAnswer(answer: String) {
        val s = _uiState.value

        if (s.selectedAnswer != null) return // one answer per question
        val isCorrect = s.questions[s.currentIndex].correctAnswer == answer
        _uiState.update { it.copy(selectedAnswer = answer, score = if (isCorrect) it.score + 1 else it.score) }
    }
    fun nextQuestion() =
        _uiState.update {
    if (it.currentIndex >= it.questions.lastIndex) it.copy(isFinished = true)
        else it.copy(currentIndex = it.currentIndex + 1, selectedAnswer = null)
}
    fun saveResult() {
        val s = _uiState.value

        if (s.isSaving || s.isSaved) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = QuizResult(
                playerName = s.playerName.trim(),
                category = s.selectedCategory?.name ?: "Any category",
                difficulty = s.difficulty,
                score = s.score,
                totalQuestions = s.questions.size
            )
            resultRepository.saveResult(result)
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false,
                        isSaved = true, saveMessage = "Result saved!") } }
                .onFailure { e ->
                    _uiState.update { it.copy(isSaving = false,
                        saveMessage = e.message) } }
        }
    }
    fun clearSaveMessage() =
        _uiState.update { it.copy(saveMessage = null) }
    fun resetQuiz() = _uiState.update {
    it.copy(questions = emptyList(), currentIndex = 0, selectedAnswer = null, score = 0,
        isFinished = false, isSaved = false, questionsError = null)
}
}