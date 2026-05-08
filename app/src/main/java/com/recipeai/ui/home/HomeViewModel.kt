package com.recipeai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipeai.data.Recipe
import com.recipeai.data.RECIPE_CATEGORIES
import com.recipeai.data.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val recipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow("All")
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        _searchQuery,
        _selectedCategory,
        _isLoading,
        _error
    ) { query, category, loading, error ->
        Triple(Triple(query, category, loading), error, Unit)
    }.flatMapLatest { (triple, error, _) ->
        val (query, category, loading) = triple
        val recipesFlow = when {
            query.isNotBlank() -> repository.searchRecipes(query)
            category == "All" -> repository.getAllRecipes()
            category == "Favourites" -> repository.getFavouriteRecipes()
            else -> repository.getRecipesByCategory(category)
        }
        recipesFlow.map { recipes ->
            HomeUiState(
                recipes = recipes,
                isLoading = loading,
                searchQuery = query,
                selectedCategory = category,
                error = error
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState(isLoading = true))

    val categories = listOf("All", "Favourites") + RECIPE_CATEGORIES

    init {
        syncFromFirestore()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun toggleFavourite(recipe: Recipe) {
        viewModelScope.launch {
            repository.toggleFavourite(recipe.id, !recipe.isFavourite)
        }
    }

    private fun syncFromFirestore() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.syncFromFirestore()
            _isLoading.value = false
        }
    }
}
