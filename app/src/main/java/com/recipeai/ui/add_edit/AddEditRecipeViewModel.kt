package com.recipeai.ui.add_edit

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipeai.data.Recipe
import com.recipeai.data.RECIPE_CATEGORIES
import com.recipeai.data.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddEditUiState(
    val title: String = "",
    val description: String = "",
    val ingredients: List<String> = listOf(""),
    val steps: List<String> = listOf(""),
    val category: String = "General",
    val servings: Int = 2,
    val prepTimeMinutes: Int = 0,
    val cookTimeMinutes: Int = 0,
    val calories: Int = 0,
    val imageUri: Uri? = null,
    val existingImageUrl: String = "",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val isEditing: Boolean = false
)

@HiltViewModel
class AddEditRecipeViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    private var editingRecipeId: String? = null
    val categories = RECIPE_CATEGORIES

    fun loadRecipe(id: String) {
        editingRecipeId = id
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val recipe = repository.getRecipeById(id)
            recipe?.let { r ->
                _uiState.update {
                    it.copy(
                        title = r.title,
                        description = r.description,
                        ingredients = if (r.ingredients.isEmpty()) listOf("") else r.ingredients,
                        steps = if (r.steps.isEmpty()) listOf("") else r.steps,
                        category = r.category,
                        servings = r.servings,
                        prepTimeMinutes = r.prepTimeMinutes,
                        cookTimeMinutes = r.cookTimeMinutes,
                        calories = r.calories,
                        existingImageUrl = r.imageUrl,
                        isLoading = false,
                        isEditing = true
                    )
                }
            } ?: _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onTitleChange(v: String) = _uiState.update { it.copy(title = v) }
    fun onDescriptionChange(v: String) = _uiState.update { it.copy(description = v) }
    fun onCategoryChange(v: String) = _uiState.update { it.copy(category = v) }
    fun onServingsChange(v: Int) = _uiState.update { it.copy(servings = v.coerceIn(1, 100)) }
    fun onPrepTimeChange(v: Int) = _uiState.update { it.copy(prepTimeMinutes = v.coerceAtLeast(0)) }
    fun onCookTimeChange(v: Int) = _uiState.update { it.copy(cookTimeMinutes = v.coerceAtLeast(0)) }
    fun onCaloriesChange(v: Int) = _uiState.update { it.copy(calories = v.coerceAtLeast(0)) }
    fun onImageSelected(uri: Uri) = _uiState.update { it.copy(imageUri = uri) }

    fun onIngredientChange(index: Int, value: String) = _uiState.update {
        it.copy(ingredients = it.ingredients.toMutableList().also { list -> list[index] = value })
    }
    fun addIngredient() = _uiState.update { it.copy(ingredients = it.ingredients + "") }
    fun removeIngredient(index: Int) = _uiState.update {
        if (it.ingredients.size > 1) it.copy(ingredients = it.ingredients.toMutableList().also { l -> l.removeAt(index) }) else it
    }

    fun onStepChange(index: Int, value: String) = _uiState.update {
        it.copy(steps = it.steps.toMutableList().also { list -> list[index] = value })
    }
    fun addStep() = _uiState.update { it.copy(steps = it.steps + "") }
    fun removeStep(index: Int) = _uiState.update {
        if (it.steps.size > 1) it.copy(steps = it.steps.toMutableList().also { l -> l.removeAt(index) }) else it
    }

    fun saveRecipe() {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(error = "Title is required") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val recipe = Recipe(
                id = editingRecipeId ?: java.util.UUID.randomUUID().toString(),
                title = state.title.trim(),
                description = state.description.trim(),
                ingredients = state.ingredients.filter { it.isNotBlank() },
                steps = state.steps.filter { it.isNotBlank() },
                category = state.category,
                servings = state.servings,
                prepTimeMinutes = state.prepTimeMinutes,
                cookTimeMinutes = state.cookTimeMinutes,
                calories = state.calories,
                imageUrl = state.existingImageUrl
            )
            repository.saveRecipe(recipe, state.imageUri)
                .onSuccess { _uiState.update { it.copy(isSaved = true, isLoading = false) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }
}
