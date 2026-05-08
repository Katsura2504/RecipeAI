package com.recipeai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipeai.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val isLoginMode: Boolean = true,
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, error = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, error = null) }
    fun onDisplayNameChange(v: String) = _uiState.update { it.copy(displayName = v) }
    fun toggleMode() = _uiState.update { it.copy(isLoginMode = !it.isLoginMode, error = null) }

    fun submit() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(error = "Email and password are required") }
            return
        }
        if (!state.isLoginMode && state.displayName.isBlank()) {
            _uiState.update { it.copy(error = "Display name is required") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = if (state.isLoginMode) {
                authRepository.signIn(state.email, state.password)
            } else {
                authRepository.register(state.email, state.password, state.displayName)
            }
            result
                .onSuccess { _uiState.update { it.copy(isAuthenticated = true, isLoading = false) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message ?: "Authentication failed") } }
        }
    }

    fun resetPassword() {
        val email = _uiState.value.email
        if (email.isBlank()) { _uiState.update { it.copy(error = "Enter your email first") }; return }
        viewModelScope.launch {
            authRepository.sendPasswordReset(email)
                .onSuccess { _uiState.update { it.copy(error = "Password reset email sent!") } }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }
}
