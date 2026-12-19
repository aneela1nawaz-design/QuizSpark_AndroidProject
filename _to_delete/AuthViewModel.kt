package com.example.quizspark.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizspark.Data.Repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun isSignedIn() = repository.isSignedIn()
    fun currentDisplayName() = repository.currentDisplayName()

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, nameError = null, errorMessage = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, emailError = null, errorMessage = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, passwordError = null, errorMessage = null) }
    fun onConfirmChange(v: String) = _uiState.update { it.copy(confirmPassword = v, confirmError = null, errorMessage = null) }

    /** Clears the form when switching between Sign In and Sign Up. */
    fun clearForm() = _uiState.update { AuthUiState() }

    private fun emailError(email: String): String? = when {
        email.isBlank() -> "Please enter your email"
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Enter a valid email address"
        else -> null
    }

    fun signIn(onSuccess: (String) -> Unit) {
        val s = _uiState.value
        val email = s.email.trim()
        val eErr = emailError(email)
        val pErr = if (s.password.isEmpty()) "Please enter your password" else null
        if (eErr != null || pErr != null) {
            _uiState.update { it.copy(emailError = eErr, passwordError = pErr) }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.signIn(email, s.password)
                .onSuccess { name ->
                    _uiState.update { AuthUiState() }
                    onSuccess(name)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    fun signUp(onSuccess: (String) -> Unit) {
        val s = _uiState.value
        val name = s.name.trim()
        val email = s.email.trim()
        val nErr = when {
            name.isEmpty() -> "Please enter your name"
            name.length > 20 -> "Name must be 20 characters or fewer"
            !name.all { it.isLetterOrDigit() || it == ' ' } -> "Use letters, numbers and spaces only"
            else -> null
        }
        val eErr = emailError(email)
        val pErr = if (s.password.length < 6) "Password must be at least 6 characters" else null
        val cErr = if (s.confirmPassword != s.password) "Passwords do not match" else null
        if (nErr != null || eErr != null || pErr != null || cErr != null) {
            _uiState.update { it.copy(nameError = nErr, emailError = eErr, passwordError = pErr, confirmError = cErr) }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.signUp(name, email, s.password)
                .onSuccess { savedName ->
                    _uiState.update { AuthUiState() }
                    onSuccess(savedName)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    fun signOut() {
        repository.signOut()
        _uiState.update { AuthUiState() }
    }
}
