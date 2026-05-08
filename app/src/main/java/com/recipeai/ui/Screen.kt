package com.recipeai.ui

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun createRoute(recipeId: String) = "recipe_detail/$recipeId"
    }
    object AddEditRecipe : Screen("add_edit_recipe?recipeId={recipeId}") {
        fun createRoute(recipeId: String? = null) =
            if (recipeId != null) "add_edit_recipe?recipeId=$recipeId" else "add_edit_recipe"
    }
    object AiChat : Screen("ai_chat")
    object Auth : Screen("auth")
    object Profile : Screen("profile")
}
