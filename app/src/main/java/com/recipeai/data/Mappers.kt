package com.recipeai.data

import com.recipeai.data.local.entities.ChatMessageEntity
import com.recipeai.data.local.entities.RecipeEntity
import org.json.JSONArray

// ── Recipe mappers ──────────────────────────────────────────────────────────

fun RecipeEntity.toDomain(): Recipe = Recipe(
    id = id,
    title = title,
    description = description,
    ingredients = ingredients.toStringList(),
    steps = steps.toStringList(),
    imageUrl = imageUrl,
    localImagePath = localImagePath,
    category = category,
    servings = servings,
    prepTimeMinutes = prepTimeMinutes,
    cookTimeMinutes = cookTimeMinutes,
    calories = calories,
    isFavourite = isFavourite,
    isLocalOnly = isLocalOnly,
    createdAt = createdAt,
    updatedAt = updatedAt,
    userId = userId
)

fun Recipe.toEntity(): RecipeEntity = RecipeEntity(
    id = id,
    title = title,
    description = description,
    ingredients = ingredients.toJsonString(),
    steps = steps.toJsonString(),
    imageUrl = imageUrl,
    localImagePath = localImagePath,
    category = category,
    servings = servings,
    prepTimeMinutes = prepTimeMinutes,
    cookTimeMinutes = cookTimeMinutes,
    calories = calories,
    isFavourite = isFavourite,
    isLocalOnly = isLocalOnly,
    createdAt = createdAt,
    updatedAt = updatedAt,
    userId = userId
)

fun Recipe.toFirestoreMap(): Map<String, Any> = mapOf(
    "id" to id,
    "title" to title,
    "description" to description,
    "ingredients" to ingredients,
    "steps" to steps,
    "imageUrl" to imageUrl,
    "category" to category,
    "servings" to servings,
    "prepTimeMinutes" to prepTimeMinutes,
    "cookTimeMinutes" to cookTimeMinutes,
    "calories" to calories,
    "isFavourite" to isFavourite,
    "createdAt" to createdAt,
    "updatedAt" to updatedAt,
    "userId" to userId
)

@Suppress("UNCHECKED_CAST")
fun Map<String, Any>.toRecipe(): Recipe = Recipe(
    id = this["id"] as? String ?: "",
    title = this["title"] as? String ?: "",
    description = this["description"] as? String ?: "",
    ingredients = (this["ingredients"] as? List<String>) ?: emptyList(),
    steps = (this["steps"] as? List<String>) ?: emptyList(),
    imageUrl = this["imageUrl"] as? String ?: "",
    category = this["category"] as? String ?: "General",
    servings = (this["servings"] as? Long)?.toInt() ?: 2,
    prepTimeMinutes = (this["prepTimeMinutes"] as? Long)?.toInt() ?: 0,
    cookTimeMinutes = (this["cookTimeMinutes"] as? Long)?.toInt() ?: 0,
    calories = (this["calories"] as? Long)?.toInt() ?: 0,
    isFavourite = this["isFavourite"] as? Boolean ?: false,
    createdAt = this["createdAt"] as? Long ?: System.currentTimeMillis(),
    updatedAt = this["updatedAt"] as? Long ?: System.currentTimeMillis(),
    userId = this["userId"] as? String ?: ""
)

// ── Chat mappers ─────────────────────────────────────────────────────────────

fun ChatMessageEntity.toDomain() = ChatMessage(id, content, isFromUser, timestamp)
fun ChatMessage.toEntity() = ChatMessageEntity(id, content, isFromUser, timestamp)

// ── JSON helpers ─────────────────────────────────────────────────────────────

private fun List<String>.toJsonString(): String {
    val arr = JSONArray()
    forEach { arr.put(it) }
    return arr.toString()
}

private fun String.toStringList(): List<String> {
    return try {
        val arr = JSONArray(this)
        List(arr.length()) { arr.getString(it) }
    } catch (e: Exception) {
        if (this.isNotBlank()) listOf(this) else emptyList()
    }
}
