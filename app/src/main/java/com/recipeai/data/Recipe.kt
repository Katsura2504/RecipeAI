package com.recipeai.data

data class Recipe(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "",
    val description: String = "",
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val imageUrl: String = "",
    val localImagePath: String = "",
    val category: String = "General",
    val servings: Int = 2,
    val prepTimeMinutes: Int = 0,
    val cookTimeMinutes: Int = 0,
    val calories: Int = 0,
    val isFavourite: Boolean = false,
    val isLocalOnly: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val userId: String = ""
) {
    val totalTimeMinutes get() = prepTimeMinutes + cookTimeMinutes
}

data class ChatMessage(
    val id: Long = 0,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

val RECIPE_CATEGORIES = listOf(
    "General", "Breakfast", "Lunch", "Dinner",
    "Snacks", "Desserts", "Vegetarian", "Vegan",
    "Keto", "Gluten-Free", "Quick Meals", "Baking"
)
