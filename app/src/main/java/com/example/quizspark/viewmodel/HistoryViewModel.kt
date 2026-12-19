package com.example.quizspark.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizspark.Data.Model.QuizResult
import com.example.quizspark.Data.Repository.ResultRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val isLoading: Boolean = false,
    val results: List<QuizResult> = emptyList(),
    val error: String? = null,
    val message: String? = null
)

class HistoryViewModel (
    private val repository: ResultRepository = ResultRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()
    init { loadHistory() }

    fun loadHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getMyResults()
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading =
                        false, results = list) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading =
                    false, error = e.message) } }
        }
    }

    fun deleteResult(id: String) {
        viewModelScope.launch {
            repository.deleteResult(id)
                .onSuccess {
                    _uiState.update { s -> s.copy(results =
                        s.results.filterNot { it.id == id }, message = "Result deleted") }
                }
                .onFailure { e -> _uiState.update { it.copy(message = e.message) } }
        }
    }
    fun clearMessage() = _uiState.update { it.copy(message = null) }
}