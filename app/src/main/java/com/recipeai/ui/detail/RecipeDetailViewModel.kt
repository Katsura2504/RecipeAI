package com.recipeai.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipeai.data.Recipe
import com.recipeai.data.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailUiState(
    val recipe: Recipe? = null,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadRecipe(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val recipe = repository.getRecipeById(id)
            _uiState.update { it.copy(recipe = recipe, isLoading = false) }
        }
    }

    fun toggleFavourite() {
        val recipe = _uiState.value.recipe ?: return
        viewModelScope.launch {
            repository.toggleFavourite(recipe.id, !recipe.isFavourite)
            _uiState.update { it.copy(recipe = recipe.copy(isFavourite = !recipe.isFavourite)) }
        }
    }

    fun deleteRecipe() {
        val recipe = _uiState.value.recipe ?: return
        viewModelScope.launch {
            repository.deleteRecipe(recipe)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }
}
