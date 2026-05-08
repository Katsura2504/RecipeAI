package com.recipeai.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.recipeai.data.repository.AuthRepository
import com.recipeai.data.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val displayName: String = "",
    val email: String = "",
    val recipeCount: Int = 0
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val recipeRepository: RecipeRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        val user = auth.currentUser
        _uiState.update {
            it.copy(
                displayName = user?.displayName ?: "Chef",
                email = user?.email ?: ""
            )
        }
        viewModelScope.launch {
            recipeRepository.getAllRecipes().collect { recipes ->
                _uiState.update { it.copy(recipeCount = recipes.size) }
            }
        }
    }

    fun signOut() = authRepository.signOut()
}